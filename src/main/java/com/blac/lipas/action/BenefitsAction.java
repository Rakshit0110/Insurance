package com.blac.lipas.action;

import com.blac.lipas.batch.BatchJobService;
import com.blac.lipas.dao.BatchAndReportDAO;
import com.blac.lipas.dao.BenefitsDAO;
import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.BenefitsForm;
import com.blac.lipas.model.BatchRun;
import com.blac.lipas.model.BonusDeclaration;
import com.blac.lipas.model.BonusRate;
import com.blac.lipas.model.MaturityCase;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.SurrenderRequest;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.service.BenefitCalculationService;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class BenefitsAction extends BaseAction {
    private final BenefitsDAO benefitsDao = new BenefitsDAO();
    private final ProductDAO productDao = new ProductDAO();
    private final PolicyDAO policyDao = new PolicyDAO();
    private final BatchAndReportDAO batchDao = new BatchAndReportDAO();
    private final BenefitCalculationService benefitService = new BenefitCalculationService();
    private final BatchJobService batchJobService = new BatchJobService();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        String op = mapping.getParameter();
        BenefitsForm bf = (BenefitsForm) form;

        // ---- BONUS ----
        if ("bonusRate".equals(op)) {
            UserSession user = authorize(request, RoleCode.SYS_ADMIN, RoleCode.BRANCH_MANAGER);
            request.setAttribute("products", productDao.listActiveProducts());
            request.setAttribute("bonusRates", benefitsDao.listBonusRates());
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                try {
                    BigDecimal rate = ValidationUtil.parsePositiveAmount(bf.getRatePerThousand());
                    LocalDate eff = ValidationUtil.parseValidDate(bf.getEffectiveFrom());
                    if (ValidationUtil.isBlank(bf.getFinancialYear()) || rate == null || eff == null) {
                        throw new BusinessRuleException("Financial Year, Rate per 1,000 SA, and Effective From date are required.");
                    }
                    BonusRate br = new BonusRate();
                    br.setProductId(bf.getProductId());
                    br.setFinancialYear(bf.getFinancialYear());
                    br.setRatePerThousand(rate);
                    br.setTerminalBonusPct(ValidationUtil.isBlank(bf.getTerminalBonusPct())
                            ? MoneyUtil.ZERO : MoneyUtil.parseAmount(bf.getTerminalBonusPct()));
                    br.setEffectiveFrom(eff);
                    benefitsDao.createBonusRate(br, user.getUsername());
                    addSuccess(request, "Bonus rate saved for FY " + br.getFinancialYear());
                    request.setAttribute("bonusRates", benefitsDao.listBonusRates());
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward("bonusRate");
        }

        if ("bonusDeclaration".equals(op)) {
            UserSession user = authorize(request, RoleCode.SYS_ADMIN, RoleCode.BRANCH_MANAGER);
            request.setAttribute("bonusRates", benefitsDao.listBonusRates());
            request.setAttribute("declarations", benefitsDao.listBonusDeclarations());
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                try {
                    BonusDeclaration bd = benefitsDao.declareBonus(bf.getBonusRateId(), user.getBusinessDate(), user.getUsername());
                    addSuccess(request, "Bonus declaration created: " + bd.getDeclarationRef() + ". Run Bonus Allocation Batch to allocate to eligible policies.");
                    request.setAttribute("declarations", benefitsDao.listBonusDeclarations());
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward("bonusDeclaration");
        }

        if ("bonusBatch".equals(op)) {
            UserSession user = authorize(request, RoleCode.SYS_ADMIN, RoleCode.BRANCH_MANAGER);
            request.setAttribute("declarations", benefitsDao.listBonusDeclarations());
            request.setAttribute("batchRuns", batchDao.listRecentBatchRuns());
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                BatchRun run = batchJobService.runJob(BatchJobService.JOB_BONUS_ALLOCATION, user.getBusinessDate(), user.getUsername());
                addSuccess(request, "Bonus Allocation Batch completed (" + run.getStatus() + "): " + run.getSummaryMessage());
                request.setAttribute("declarations", benefitsDao.listBonusDeclarations());
                request.setAttribute("batchRuns", batchDao.listRecentBatchRuns());
            }
            return mapping.findForward("bonusBatch");
        }

        if ("bonusStatement".equals(op)) {
            authorize(request, RoleCode.BRANCH_CLERK, RoleCode.SERVICING_OFFICER, RoleCode.CLAIMS_OFFICER,
                    RoleCode.CASHIER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            String policyNo = ValidationUtil.trimToNull(bf.getPolicyNo());
            if (policyNo == null) policyNo = ValidationUtil.trimToNull(request.getParameter("policyNo"));
            if (policyNo != null) {
                bf.setPolicyNo(policyNo);
                Policy p = policyDao.findByPolicyNo(policyNo);
                if (p != null) {
                    request.setAttribute("policy", p);
                    request.setAttribute("bonuses", benefitsDao.listPolicyBonuses(p.getPolicyId()));
                    request.setAttribute("vestedTotal", benefitsDao.sumVestedBonus(p.getPolicyId()));
                } else {
                    addError(request, "Policy not found: " + policyNo);
                }
            }
            return mapping.findForward("bonusStatement");
        }

        // ---- SURRENDER ----
        if ("surrenderRequest".equals(op) || "surrenderEligibility".equals(op) || "surrenderQuotation".equals(op)) {
            UserSession user = authorize(request, RoleCode.SERVICING_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("surrenders", benefitsDao.listSurrenders(null));
            long surrId = parseLongParam(request, "surrenderId", bf.getSurrenderId());
            if (surrId > 0) {
                SurrenderRequest sr = benefitsDao.findSurrenderById(surrId);
                request.setAttribute("surrender", sr);
                if (sr != null) request.setAttribute("policy", policyDao.findById(sr.getPolicyId()));
            }
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                try {
                    SurrenderRequest sr = benefitService.createSurrenderQuote(bf.getPolicyNo(), bf.getSurrenderReason(), user);
                    request.setAttribute("surrender", sr);
                    request.setAttribute("policy", policyDao.findById(sr.getPolicyId()));
                    request.setAttribute("surrenders", benefitsDao.listSurrenders(null));
                    if (sr.isEligible()) {
                        addSuccess(request, "Surrender quotation generated: " + sr.getSurrenderRefNo());
                        return mapping.findForward("surrenderQuotation");
                    } else {
                        addError(request, "Policy ineligible for surrender: " + sr.getIneligibleReason());
                        return mapping.findForward("surrenderEligibility");
                    }
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward(op);
        }

        if ("surrenderApproval".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("pendingSurrenders", benefitsDao.listSurrenders("PENDING_APPROVAL"));
            request.setAttribute("approvedSurrenders", benefitsDao.listSurrenders("APPROVED"));
            long surrId = parseLongParam(request, "surrenderId", bf.getSurrenderId());
            if (surrId > 0) {
                request.setAttribute("surrender", benefitsDao.findSurrenderById(surrId));
                bf.setSurrenderId(surrId);
            }
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                try {
                    boolean approve = "APPROVE".equalsIgnoreCase(request.getParameter("decision"));
                    benefitService.decideSurrender(surrId, approve, user);
                    addSuccess(request, "Surrender request " + (approve ? "APPROVED" : "REJECTED") + ".");
                    request.setAttribute("pendingSurrenders", benefitsDao.listSurrenders("PENDING_APPROVAL"));
                    request.setAttribute("approvedSurrenders", benefitsDao.listSurrenders("APPROVED"));
                    request.setAttribute("surrender", benefitsDao.findSurrenderById(surrId));
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward("surrenderApproval");
        }

        if ("surrenderSettlement".equals(op) || "surrenderReceipt".equals(op)) {
            UserSession user = authorize(request, RoleCode.SERVICING_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("approvedSurrenders", benefitsDao.listSurrenders("APPROVED"));
            long surrId = parseLongParam(request, "surrenderId", bf.getSurrenderId());
            if (surrId > 0) {
                SurrenderRequest sr = benefitsDao.findSurrenderById(surrId);
                request.setAttribute("surrender", sr);
                if (sr != null) request.setAttribute("policy", policyDao.findById(sr.getPolicyId()));
                bf.setSurrenderId(surrId);
            }
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                return mapping.findForward(op);
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired surrender settlement submission.");
                return mapping.findForward("surrenderSettlement");
            }
            saveToken(request);
            try {
                String txnNo = benefitService.settleSurrender(surrId, user);
                addSuccess(request, "Surrender settled! Transaction Reference: " + txnNo);
                SurrenderRequest sr = benefitsDao.findSurrenderById(surrId);
                request.setAttribute("surrender", sr);
                if (sr != null) request.setAttribute("policy", policyDao.findById(sr.getPolicyId()));
                return mapping.findForward("surrenderReceipt");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("surrenderSettlement");
            }
        }

        // ---- MATURITY ----
        if ("maturityList".equals(op)) {
            authorize(request, RoleCode.CLAIMS_OFFICER, RoleCode.SERVICING_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("maturityCases", benefitsDao.listMaturityCases());
            return mapping.findForward("maturityList");
        }

        if ("maturityCalc".equals(op)) {
            UserSession user = authorize(request, RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long matId = parseLongParam(request, "maturityId", bf.getMaturityId());
            long policyId = parseLongParam(request, "policyId", bf.getPolicyId());
            if (matId > 0) {
                MaturityCase mc = benefitsDao.findMaturityById(matId);
                request.setAttribute("maturityCase", mc);
                if (mc != null) {
                    policyId = mc.getPolicyId();
                    bf.setMaturityId(matId);
                    bf.setPolicyId(policyId);
                    bf.setDischargeDocReceived(mc.isDischargeDocReceived());
                    bf.setIdentityVerified(mc.isIdentityVerified());
                }
            }
            if (policyId > 0) {
                request.setAttribute("policy", policyDao.findById(policyId));
            }
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                try {
                    BigDecimal extraDed = ValidationUtil.isBlank(bf.getExtraDeductions())
                            ? MoneyUtil.ZERO : MoneyUtil.parseAmount(bf.getExtraDeductions());
                    MaturityCase updated = benefitService.calculateAndSaveMaturity(policyId,
                            bf.isDischargeDocReceived(), bf.isIdentityVerified(), extraDed, user);
                    request.setAttribute("maturityCase", updated);
                    request.setAttribute("policy", policyDao.findById(updated.getPolicyId()));
                    addSuccess(request, "Maturity benefit calculated for " + updated.getMaturityRefNo());
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward("maturityCalc");
        }

        if ("maturityApproval".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long matId = parseLongParam(request, "maturityId", bf.getMaturityId());
            request.setAttribute("maturityCases", benefitsDao.listMaturityCases());
            if (matId > 0) {
                MaturityCase mc = benefitsDao.findMaturityById(matId);
                request.setAttribute("maturityCase", mc);
                if (mc != null) request.setAttribute("policy", policyDao.findById(mc.getPolicyId()));
                bf.setMaturityId(matId);
            }
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                try {
                    benefitService.approveMaturity(matId, user);
                    addSuccess(request, "Maturity benefit approved for settlement.");
                    request.setAttribute("maturityCase", benefitsDao.findMaturityById(matId));
                    request.setAttribute("maturityCases", benefitsDao.listMaturityCases());
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward("maturityApproval");
        }

        if ("maturitySettlement".equals(op) || "maturityDischarge".equals(op)) {
            UserSession user = authorize(request, RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long matId = parseLongParam(request, "maturityId", bf.getMaturityId());
            if (matId > 0) {
                MaturityCase mc = benefitsDao.findMaturityById(matId);
                request.setAttribute("maturityCase", mc);
                if (mc != null) request.setAttribute("policy", policyDao.findById(mc.getPolicyId()));
                bf.setMaturityId(matId);
            }
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                return mapping.findForward(op);
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired maturity settlement submission.");
                return mapping.findForward("maturitySettlement");
            }
            saveToken(request);
            try {
                String txnNo = benefitService.settleMaturity(matId, user);
                addSuccess(request, "Maturity settled! Transaction Reference: " + txnNo);
                MaturityCase mc = benefitsDao.findMaturityById(matId);
                request.setAttribute("maturityCase", mc);
                if (mc != null) request.setAttribute("policy", policyDao.findById(mc.getPolicyId()));
                return mapping.findForward("maturityDischarge");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("maturitySettlement");
            }
        }

        return mapping.findForward("bonusStatement");
    }
}
