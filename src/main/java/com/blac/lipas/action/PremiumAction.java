package com.blac.lipas.action;

import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.dao.PremiumDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.PremiumForm;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.PremiumQuoteResult;
import com.blac.lipas.model.PremiumReceipt;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.service.PremiumCalculationService;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class PremiumAction extends BaseAction {
    private final PremiumCalculationService premiumService = new PremiumCalculationService();
    private final ProductDAO productDao = new ProductDAO();
    private final PolicyDAO policyDao = new PolicyDAO();
    private final PremiumDAO premiumDao = new PremiumDAO();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        String op = mapping.getParameter();
        PremiumForm pf = (PremiumForm) form;

        if ("quote".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.UNDERWRITER, RoleCode.CASHIER, RoleCode.SERVICING_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("products", productDao.listActiveProducts());
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                return mapping.findForward("quote");
            }
            try {
                Integer age = ValidationUtil.parsePositiveInt(pf.getEntryAge());
                BigDecimal sa = ValidationUtil.parsePositiveAmount(pf.getSumAssured());
                Integer term = ValidationUtil.parsePositiveInt(pf.getPolicyTermYears());
                Integer ppt = ValidationUtil.parsePositiveInt(pf.getPptYears());
                BigDecimal loading = ValidationUtil.isBlank(pf.getLoadingPct())
                        ? MoneyUtil.ZERO : MoneyUtil.parseAmount(pf.getLoadingPct());
                if (age == null || sa == null || term == null || ppt == null) {
                    throw new BusinessRuleException("Entry Age, Sum Assured, Policy Term, and PPT must be positive values.");
                }
                PremiumQuoteResult quote = premiumService.calculateQuoteFromMaster(
                        pf.getProductId(), age.intValue(), sa, term.intValue(), ppt.intValue(),
                        pf.getPremiumFrequency(), loading, user.getBusinessDate());
                request.setAttribute("quoteResult", quote);
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
            }
            return mapping.findForward("quote");
        }

        if ("dueSearch".equals(op)) {
            authorize(request, RoleCode.CASHIER, RoleCode.SERVICING_OFFICER,
                    RoleCode.BRANCH_CLERK, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("dueInstallments",
                    premiumDao.listDueInstallments(pf.getPolicyNo(), pf.getStatusFilter()));
            return mapping.findForward("dueSearch");
        }

        if ("collect".equals(op)) {
            UserSession user = authorize(request, RoleCode.CASHIER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            String policyNo = ValidationUtil.trimToNull(pf.getPolicyNo());
            if (policyNo == null) policyNo = ValidationUtil.trimToNull(request.getParameter("policyNo"));
            if (policyNo != null) {
                pf.setPolicyNo(policyNo);
                Policy p = policyDao.findByPolicyNo(policyNo);
                if (p != null) {
                    request.setAttribute("policy", p);
                    request.setAttribute("schedule", premiumDao.listScheduleByPolicy(p.getPolicyId()));
                } else {
                    addError(request, "Policy not found: " + policyNo);
                }
            }

            if ("GET".equalsIgnoreCase(request.getMethod()) || "lookup".equals(request.getParameter("cmd"))) {
                saveToken(request);
                pf.setIdempotencyKey(UUID.randomUUID().toString());
                pf.setCollectionDate(DateUtil.formatDisplay(user.getBusinessDate()));
                return mapping.findForward("collect");
            }

            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired form submission detected. Check Premium History before retrying.");
                return mapping.findForward("collect");
            }
            saveToken(request);

            try {
                LocalDate collDate = ValidationUtil.parseValidDate(pf.getCollectionDate());
                BigDecimal amount = ValidationUtil.parsePositiveAmount(pf.getAmountReceived());
                LocalDate instDate = ValidationUtil.parseValidDate(pf.getInstrumentDate());
                String idemp = ValidationUtil.isBlank(pf.getIdempotencyKey())
                        ? UUID.randomUUID().toString() : pf.getIdempotencyKey();

                PremiumReceipt receipt = premiumService.collectPremium(pf.getPolicyNo(), collDate,
                        pf.getPaymentMode(), pf.getInstrumentNo(), instDate, pf.getBankName(),
                        amount, idemp, user);
                request.setAttribute("receipt", receipt);
                request.setAttribute("policy", policyDao.findById(receipt.getPolicyId()));
                addSuccess(request, "Premium collected successfully. Receipt No: " + receipt.getReceiptNo());
                return mapping.findForward("receipt");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                pf.setIdempotencyKey(UUID.randomUUID().toString());
                return mapping.findForward("collect");
            }
        }

        if ("receipt".equals(op)) {
            authorize(request, RoleCode.CASHIER, RoleCode.BRANCH_CLERK, RoleCode.SERVICING_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long receiptId = parseLongParam(request, "receiptId", pf.getReceiptId());
            PremiumReceipt receipt = premiumDao.findReceiptById(receiptId);
            if (receipt == null) throw new BusinessRuleException("Receipt not found.");
            request.setAttribute("receipt", receipt);
            request.setAttribute("policy", policyDao.findById(receipt.getPolicyId()));
            return mapping.findForward("receipt");
        }

        if ("history".equals(op)) {
            authorize(request, RoleCode.CASHIER, RoleCode.BRANCH_CLERK, RoleCode.SERVICING_OFFICER,
                    RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            String policyNo = ValidationUtil.trimToNull(pf.getPolicyNo());
            if (policyNo == null) policyNo = ValidationUtil.trimToNull(request.getParameter("policyNo"));
            if (policyNo != null) {
                pf.setPolicyNo(policyNo);
                Policy p = policyDao.findByPolicyNo(policyNo);
                if (p != null) {
                    request.setAttribute("policy", p);
                    request.setAttribute("schedule", premiumDao.listScheduleByPolicy(p.getPolicyId()));
                    request.setAttribute("receipts", premiumDao.listReceiptsByPolicy(p.getPolicyId()));
                } else {
                    addError(request, "Policy not found: " + policyNo);
                }
            }
            return mapping.findForward("history");
        }

        if ("reverse".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long receiptId = parseLongParam(request, "receiptId", pf.getReceiptId());
            if (receiptId > 0) {
                request.setAttribute("receipt", premiumDao.findReceiptById(receiptId));
                pf.setReceiptId(receiptId);
            }
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                return mapping.findForward("reverse");
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired reversal submission.");
                return mapping.findForward("reverse");
            }
            saveToken(request);
            try {
                String revTxn = premiumService.reverseReceipt(receiptId, pf.getReversalReason(), user);
                addSuccess(request, "Receipt reversed with audit trail. Reversal Txn Ref: " + revTxn);
                request.setAttribute("receipt", premiumDao.findReceiptById(receiptId));
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
            }
            return mapping.findForward("reverse");
        }

        return mapping.findForward("quote");
    }
}
