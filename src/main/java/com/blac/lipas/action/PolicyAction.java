package com.blac.lipas.action;

import com.blac.lipas.dao.BenefitsDAO;
import com.blac.lipas.dao.CustomerDAO;
import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.dao.PremiumDAO;
import com.blac.lipas.dao.ProposalDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.PolicyForm;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.Proposal;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.service.PolicyIssuanceService;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.time.LocalDate;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class PolicyAction extends BaseAction {
    private static final int PAGE_SIZE = 10;
    private final PolicyIssuanceService policyService = new PolicyIssuanceService();
    private final PolicyDAO policyDao = new PolicyDAO();
    private final ProposalDAO proposalDao = new ProposalDAO();
    private final CustomerDAO customerDao = new CustomerDAO();
    private final PremiumDAO premiumDao = new PremiumDAO();
    private final BenefitsDAO benefitsDao = new BenefitsDAO();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        String op = mapping.getParameter();
        PolicyForm pf = (PolicyForm) form;

        if ("issue".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.UNDERWRITER,
                    RoleCode.SERVICING_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("readyProposals",
                    proposalDao.search(null, null, "READY_FOR_ISSUE", null, 1, 50).getItems());
            long propId = parseLongParam(request, "proposalId", pf.getProposalId());
            if (propId > 0) {
                Proposal prop = proposalDao.findById(propId);
                request.setAttribute("selectedProposal", prop);
                pf.setProposalId(propId);
                if (ValidationUtil.isBlank(pf.getCommencementDate())) {
                    pf.setCommencementDate(DateUtil.formatDisplay(user.getBusinessDate()));
                }
            }
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                return mapping.findForward("issue");
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired policy issuance submission.");
                return mapping.findForward("issue");
            }
            saveToken(request);
            try {
                LocalDate commDate = ValidationUtil.parseValidDate(pf.getCommencementDate());
                if (commDate == null) commDate = user.getBusinessDate();
                Policy issued = policyService.issuePolicy(propId, commDate, user);
                addSuccess(request, "Policy issued successfully! Policy Number: " + issued.getPolicyNo());
                loadPolicyDetails(request, issued.getPolicyId());
                return mapping.findForward("details");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("issue");
            }
        }

        if ("search".equals(op)) {
            authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK, RoleCode.UNDERWRITER,
                    RoleCode.CASHIER, RoleCode.SERVICING_OFFICER, RoleCode.CLAIMS_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            int page = Math.max(1, parseIntParam(request, "page", pf.getPage()));
            Long brId = pf.getBranchId() > 0 ? Long.valueOf(pf.getBranchId()) : null;
            request.setAttribute("resultPage",
                    policyService.searchPolicies(pf.getPolicyNo(), pf.getCustomerName(), pf.getStatus(), brId, page, PAGE_SIZE));
            return mapping.findForward("search");
        }

        if ("details".equals(op) || "schedule".equals(op) || "statusHistory".equals(op) || "printDoc".equals(op)) {
            authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK, RoleCode.UNDERWRITER,
                    RoleCode.CASHIER, RoleCode.SERVICING_OFFICER, RoleCode.CLAIMS_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long policyId = parseLongParam(request, "policyId", pf.getPolicyId());
            if (policyId <= 0 && !ValidationUtil.isBlank(pf.getPolicyNo())) {
                Policy byNo = policyService.getPolicyByNo(pf.getPolicyNo());
                policyId = byNo.getPolicyId();
            }
            if (policyId <= 0) {
                return mapping.findForward("search");
            }
            loadPolicyDetails(request, policyId);
            return mapping.findForward(op);
        }

        return mapping.findForward("search");
    }

    private void loadPolicyDetails(HttpServletRequest request, long policyId) {
        Policy policy = policyService.getPolicyById(policyId);
        request.setAttribute("policy", policy);
        request.setAttribute("customer", customerDao.findById(policy.getCustomerId()));
        request.setAttribute("addresses", customerDao.listAddresses(policy.getCustomerId()));
        request.setAttribute("nominees", policyDao.listNominees(policyId));
        request.setAttribute("schedule", premiumDao.listScheduleByPolicy(policyId));
        request.setAttribute("receipts", premiumDao.listReceiptsByPolicy(policyId));
        request.setAttribute("statusHistory", policyDao.listStatusHistory(policyId));
        request.setAttribute("bonuses", benefitsDao.listPolicyBonuses(policyId));
        request.setAttribute("vestedBonusTotal", benefitsDao.sumVestedBonus(policyId));
    }
}
