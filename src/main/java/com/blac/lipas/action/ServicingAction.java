package com.blac.lipas.action;

import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.dao.PremiumDAO;
import com.blac.lipas.dao.ServicingDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.PolicyForm;
import com.blac.lipas.form.ServicingForm;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.PolicyNominee;
import com.blac.lipas.model.PremiumReceipt;
import com.blac.lipas.model.RevivalRequest;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.service.ServicingAndRevivalService;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class ServicingAction extends BaseAction {
    private final ServicingAndRevivalService servicingService = new ServicingAndRevivalService();
    private final ServicingDAO servicingDao = new ServicingDAO();
    private final PolicyDAO policyDao = new PolicyDAO();
    private final PremiumDAO premiumDao = new PremiumDAO();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        String op = mapping.getParameter();

        if ("addressNomineeChange".equals(op)) {
            UserSession user = authorize(request, RoleCode.SERVICING_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            PolicyForm pf = (PolicyForm) form;
            String policyNo = ValidationUtil.trimToNull(pf.getPolicyNo());
            if (policyNo == null) policyNo = ValidationUtil.trimToNull(request.getParameter("policyNo"));
            if (policyNo != null) {
                pf.setPolicyNo(policyNo);
                Policy p = policyDao.findByPolicyNo(policyNo);
                if (p != null) {
                    request.setAttribute("policy", p);
                    request.setAttribute("nominees", policyDao.listNominees(p.getPolicyId()));
                } else {
                    addError(request, "Policy not found: " + policyNo);
                }
            }
            if ("POST".equalsIgnoreCase(request.getMethod()) && "saveNominee".equals(request.getParameter("cmd"))) {
                try {
                    PolicyNominee nom = new PolicyNominee();
                    nom.setNomineeName(pf.getNomineeName());
                    nom.setRelationship(pf.getRelationship());
                    nom.setNomineeDob(ValidationUtil.parseValidDate(pf.getNomineeDob()));
                    BigDecimal share = ValidationUtil.parsePositiveAmount(pf.getSharePct());
                    nom.setSharePct(share == null ? new BigDecimal("100") : share);
                    nom.setAppointeeName(pf.getAppointeeName());
                    nom.setAppointeeRel(pf.getAppointeeRel());
                    servicingService.changePolicyNominee(pf.getPolicyNo(), nom, pf.getServicingReason(), user);
                    addSuccess(request, "Policy nominee updated and audited.");
                    Policy p = policyDao.findByPolicyNo(pf.getPolicyNo());
                    request.setAttribute("policy", p);
                    request.setAttribute("nominees", policyDao.listNominees(p.getPolicyId()));
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward("addressNomineeChange");
        }

        ServicingForm sf = (ServicingForm) form;

        if ("lapseWorklist".equals(op)) {
            authorize(request, RoleCode.SERVICING_OFFICER, RoleCode.CASHIER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("policies", servicingDao.listLapsedOrGracePolicies(sf.getStatusFilter()));
            return mapping.findForward("lapseWorklist");
        }

        if ("lapseDetails".equals(op)) {
            authorize(request, RoleCode.SERVICING_OFFICER, RoleCode.CASHIER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long policyId = parseLongParam(request, "policyId", 0);
            Policy p = policyDao.findById(policyId);
            if (p == null) throw new BusinessRuleException("Policy not found.");
            request.setAttribute("policy", p);
            request.setAttribute("schedule", premiumDao.listScheduleByPolicy(policyId));
            request.setAttribute("statusHistory", policyDao.listStatusHistory(policyId));
            return mapping.findForward("lapseDetails");
        }

        if ("revivalApp".equals(op) || "revivalCalc".equals(op)) {
            UserSession user = authorize(request, RoleCode.SERVICING_OFFICER, RoleCode.CASHIER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("revivals", servicingDao.listRevivals(null));
            String policyNo = ValidationUtil.trimToNull(sf.getPolicyNo());
            if (policyNo == null) policyNo = ValidationUtil.trimToNull(request.getParameter("policyNo"));
            if (policyNo != null) {
                sf.setPolicyNo(policyNo);
                try {
                    RevivalRequest quote = servicingService.prepareRevivalQuote(policyNo, user.getBusinessDate());
                    request.setAttribute("revivalQuote", quote);
                    request.setAttribute("policy", policyDao.findByPolicyNo(policyNo));
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            if ("POST".equalsIgnoreCase(request.getMethod()) && "apply".equals(request.getParameter("cmd"))) {
                try {
                    RevivalRequest created = servicingService.submitRevivalApplication(
                            sf.getPolicyNo(), sf.isHealthDeclReceived(), user);
                    addSuccess(request, "Revival application registered: " + created.getRevivalRefNo() + " (Pending Approval)");
                    request.setAttribute("revivals", servicingDao.listRevivals(null));
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward(op);
        }

        if ("revivalApproval".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_MANAGER, RoleCode.UNDERWRITER, RoleCode.SYS_ADMIN);
            request.setAttribute("pendingRevivals", servicingDao.listRevivals("PENDING_APPROVAL"));
            request.setAttribute("approvedRevivals", servicingDao.listRevivals("APPROVED"));
            long revId = parseLongParam(request, "revivalId", sf.getRevivalId());
            if (revId > 0) {
                request.setAttribute("selectedRevival", servicingDao.findRevivalById(revId));
                sf.setRevivalId(revId);
            }
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                try {
                    boolean approve = "APPROVE".equalsIgnoreCase(sf.getDecision());
                    servicingService.decideRevival(revId, approve, sf.getRemarks(), user);
                    addSuccess(request, "Revival decision recorded (" + (approve ? "APPROVED" : "REJECTED") + ").");
                    request.setAttribute("pendingRevivals", servicingDao.listRevivals("PENDING_APPROVAL"));
                    request.setAttribute("approvedRevivals", servicingDao.listRevivals("APPROVED"));
                    request.setAttribute("selectedRevival", servicingDao.findRevivalById(revId));
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward("revivalApproval");
        }

        if ("revivalReceipt".equals(op)) {
            UserSession user = authorize(request, RoleCode.CASHIER, RoleCode.SERVICING_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long revId = parseLongParam(request, "revivalId", sf.getRevivalId());
            if (revId > 0) {
                request.setAttribute("revival", servicingDao.findRevivalById(revId));
                sf.setRevivalId(revId);
            }
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                sf.setIdempotencyKey(UUID.randomUUID().toString());
                return mapping.findForward("revivalReceipt");
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired revival payment submission.");
                return mapping.findForward("revivalReceipt");
            }
            saveToken(request);
            try {
                String idemp = ValidationUtil.isBlank(sf.getIdempotencyKey())
                        ? UUID.randomUUID().toString() : sf.getIdempotencyKey();
                PremiumReceipt receipt = servicingService.collectRevivalPayment(revId, sf.getPaymentMode(),
                        sf.getInstrumentNo(), sf.getBankName(), idemp, user);
                request.setAttribute("receipt", receipt);
                request.setAttribute("revival", servicingDao.findRevivalById(revId));
                addSuccess(request, "Policy revived! Receipt No: " + receipt.getReceiptNo());
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                sf.setIdempotencyKey(UUID.randomUUID().toString());
            }
            return mapping.findForward("revivalReceipt");
        }

        return mapping.findForward("lapseWorklist");
    }
}
