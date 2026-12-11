package com.blac.lipas.action;

import com.blac.lipas.dao.BenefitsDAO;
import com.blac.lipas.dao.ClaimsDAO;
import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.ClaimForm;
import com.blac.lipas.model.ClaimDocument;
import com.blac.lipas.model.ClaimSettlement;
import com.blac.lipas.model.DeathClaim;
import com.blac.lipas.model.Policy;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.service.BenefitCalculationService;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class ClaimAction extends BaseAction {
    private final ClaimsDAO claimsDao = new ClaimsDAO();
    private final PolicyDAO policyDao = new PolicyDAO();
    private final BenefitsDAO benefitsDao = new BenefitsDAO();
    private final BenefitCalculationService benefitService = new BenefitCalculationService();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        String op = mapping.getParameter();
        ClaimForm cf = (ClaimForm) form;

        if ("intimation".equals(op)) {
            UserSession user = authorize(request, RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_CLERK,
                    RoleCode.SERVICING_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            String policyNo = ValidationUtil.trimToNull(cf.getPolicyNo());
            if (policyNo == null) policyNo = ValidationUtil.trimToNull(request.getParameter("policyNo"));
            if (policyNo != null) {
                cf.setPolicyNo(policyNo);
                Policy p = policyDao.findByPolicyNo(policyNo);
                if (p != null) {
                    request.setAttribute("policy", p);
                    request.setAttribute("nominees", policyDao.listNominees(p.getPolicyId()));
                }
            }
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                return mapping.findForward("intimation");
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired death claim intimation submission.");
                return mapping.findForward("intimation");
            }
            saveToken(request);
            try {
                LocalDate dod = ValidationUtil.parseValidDate(cf.getDateOfDeath());
                if (dod == null) throw new BusinessRuleException("Date of death must be in dd-MMM-yyyy format.");
                DeathClaim created = benefitService.intimateDeathClaim(cf.getPolicyNo(), dod, cf.getCauseOfDeath(),
                        cf.getClaimantName(), cf.getClaimantRelation(), cf.getClaimantContact(), user);
                addSuccess(request, "Death claim registered: " + created.getClaimNo());
                loadClaimContext(request, created.getClaimId());
                return mapping.findForward("documents");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("intimation");
            }
        }

        if ("search".equals(op)) {
            authorize(request, RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN, RoleCode.SERVICING_OFFICER);
            request.setAttribute("claims", claimsDao.searchClaims(cf.getClaimNo(), cf.getPolicyNo(), cf.getStatusFilter()));
            return mapping.findForward("search");
        }

        if ("documents".equals(op)) {
            UserSession user = authorize(request, RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long claimId = parseLongParam(request, "claimId", cf.getClaimId());
            List<ClaimDocument> docs = claimsDao.listDocuments(claimId);
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                for (ClaimDocument doc : docs) {
                    boolean recd = "on".equalsIgnoreCase(request.getParameter("rec_" + doc.getClaimDocId()))
                            || "true".equalsIgnoreCase(request.getParameter("rec_" + doc.getClaimDocId()));
                    String refNo = request.getParameter("ref_" + doc.getClaimDocId());
                    claimsDao.updateClaimDocument(doc.getClaimDocId(), recd, refNo, user.getUsername());
                }
                addSuccess(request, "Claim document checklist updated.");
            }
            loadClaimContext(request, claimId);
            return mapping.findForward("documents");
        }

        if ("assessment".equals(op)) {
            UserSession user = authorize(request, RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long claimId = parseLongParam(request, "claimId", cf.getClaimId());
            DeathClaim claim = claimsDao.findById(claimId);
            if (claim == null) throw new BusinessRuleException("Claim not found.");
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                cf.setClaimId(claimId);
                cf.setProvisionalBenefit(claim.getProvisionalBenefit().toPlainString());
                cf.setDeductions(claim.getDeductions().toPlainString());
                cf.setContestabilityFlag(claim.isContestabilityFlag());
                cf.setExclusionFlag(claim.isExclusionFlag());
            } else {
                try {
                    BigDecimal prov = ValidationUtil.parsePositiveAmount(cf.getProvisionalBenefit());
                    if (prov == null) throw new BusinessRuleException("Provisional benefit must be positive.");
                    BigDecimal ded = ValidationUtil.isBlank(cf.getDeductions())
                            ? MoneyUtil.ZERO : MoneyUtil.parseAmount(cf.getDeductions());
                    benefitService.assessClaim(claimId, prov, ded, cf.isContestabilityFlag(),
                            cf.isExclusionFlag(), cf.getReason(), user);
                    addSuccess(request, "Claim assessment saved and forwarded for approval.");
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            loadClaimContext(request, claimId);
            return mapping.findForward("assessment");
        }

        if ("approval".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long claimId = parseLongParam(request, "claimId", cf.getClaimId());
            DeathClaim claim = claimsDao.findById(claimId);
            if (claim == null) throw new BusinessRuleException("Claim not found.");
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                cf.setClaimId(claimId);
                BigDecimal netProv = MoneyUtil.max(MoneyUtil.ZERO, MoneyUtil.subtract(claim.getProvisionalBenefit(), claim.getDeductions()));
                cf.setApprovedBenefit(netProv.toPlainString());
            } else {
                if (!isTokenValid(request, true)) {
                    saveToken(request);
                    addError(request, "Duplicate or expired approval submission.");
                    loadClaimContext(request, claimId);
                    return mapping.findForward("approval");
                }
                saveToken(request);
                try {
                    BigDecimal amt = ValidationUtil.isBlank(cf.getApprovedBenefit())
                            ? MoneyUtil.ZERO : MoneyUtil.parseAmount(cf.getApprovedBenefit());
                    benefitService.decideClaim(claimId, cf.getDecisionType(), amt, cf.getReason(), user);
                    addSuccess(request, "Claim decision recorded: " + cf.getDecisionType());
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            loadClaimContext(request, claimId);
            return mapping.findForward("approval");
        }

        if ("settlement".equals(op)) {
            UserSession user = authorize(request, RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long claimId = parseLongParam(request, "claimId", cf.getClaimId());
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                cf.setClaimId(claimId);
                loadClaimContext(request, claimId);
                return mapping.findForward("settlement");
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired claim settlement submission.");
                loadClaimContext(request, claimId);
                return mapping.findForward("settlement");
            }
            saveToken(request);
            try {
                ClaimSettlement cs = benefitService.settleClaim(claimId, cf.getPaymentMode(), cf.getInstrumentRef(), user);
                addSuccess(request, "Death claim settled! Settlement Txn Ref: " + cs.getSettlementTxnNo());
                loadClaimContext(request, claimId);
                return mapping.findForward("history");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                loadClaimContext(request, claimId);
                return mapping.findForward("settlement");
            }
        }

        if ("history".equals(op)) {
            authorize(request, RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN, RoleCode.SERVICING_OFFICER);
            long claimId = parseLongParam(request, "claimId", cf.getClaimId());
            loadClaimContext(request, claimId);
            return mapping.findForward("history");
        }

        return mapping.findForward("search");
    }

    private void loadClaimContext(HttpServletRequest request, long claimId) {
        DeathClaim claim = claimsDao.findById(claimId);
        if (claim == null) throw new BusinessRuleException("Death claim not found.");
        Policy policy = policyDao.findById(claim.getPolicyId());
        request.setAttribute("claim", claim);
        request.setAttribute("policy", policy);
        request.setAttribute("nominees", policyDao.listNominees(claim.getPolicyId()));
        request.setAttribute("vestedBonus", benefitsDao.sumVestedBonus(claim.getPolicyId()));
        request.setAttribute("documents", claimsDao.listDocuments(claimId));
        request.setAttribute("decisions", claimsDao.listDecisions(claimId));
        request.setAttribute("settlement", claimsDao.findSettlementByClaimId(claimId));
    }
}
