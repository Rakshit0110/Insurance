package com.blac.lipas.action;

import com.blac.lipas.dao.CustomerDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.dao.ProposalDAO;
import com.blac.lipas.dao.SystemDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.ProposalForm;
import com.blac.lipas.model.Customer;
import com.blac.lipas.model.Proposal;
import com.blac.lipas.model.ProposalDocument;
import com.blac.lipas.model.ProposalHealth;
import com.blac.lipas.model.ProposalLifeAssured;
import com.blac.lipas.model.ProposalNominee;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.service.ProposalAndUnderwritingService;
import com.blac.lipas.util.DateUtil;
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

public class ProposalAction extends BaseAction {
    private static final int PAGE_SIZE = 10;
    private final ProposalAndUnderwritingService propService = new ProposalAndUnderwritingService();
    private final ProposalDAO proposalDao = new ProposalDAO();
    private final CustomerDAO customerDao = new CustomerDAO();
    private final ProductDAO productDao = new ProductDAO();
    private final SystemDAO systemDao = new SystemDAO();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        String op = mapping.getParameter();
        ProposalForm pf = (ProposalForm) form;

        if ("search".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.UNDERWRITER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            int page = Math.max(1, parseIntParam(request, "page", pf.getPage()));
            request.setAttribute("resultPage",
                    propService.searchProposals(pf.getProposalNo(), pf.getCustomerName(), pf.getStatus(), user, page, PAGE_SIZE));
            return mapping.findForward("search");
        }

        if ("entry".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            loadDropdowns(request);
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                long custId = parseLongParam(request, "customerId", pf.getProposerCustomerId());
                if (custId > 0) {
                    Customer cust = customerDao.findById(custId);
                    if (cust != null) {
                        pf.setProposerCustomerId(cust.getCustomerId());
                        pf.setCustomerNo(cust.getCustomerNo());
                        pf.setCustomerName(cust.getFullName());
                        pf.setOccupationDecl(cust.getOccupation());
                        pf.setDeclaredIncome(cust.getAnnualIncome() == null ? "0" : cust.getAnnualIncome().toPlainString());
                    }
                }
                return mapping.findForward("entry");
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired proposal submission.");
                return mapping.findForward("entry");
            }
            saveToken(request);
            try {
                BigDecimal sa = ValidationUtil.parsePositiveAmount(pf.getSumAssured());
                Integer term = ValidationUtil.parsePositiveInt(pf.getPolicyTermYears());
                Integer ppt = ValidationUtil.parsePositiveInt(pf.getPptYears());
                if (pf.getProposerCustomerId() <= 0 && !ValidationUtil.isBlank(pf.getCustomerNo())) {
                    Customer c = customerDao.findByCustomerNo(pf.getCustomerNo());
                    if (c != null) pf.setProposerCustomerId(c.getCustomerId());
                }
                if (sa == null || term == null || ppt == null) {
                    throw new BusinessRuleException("Sum Assured, Policy Term, and PPT must be positive values.");
                }
                BigDecimal decInc = ValidationUtil.parsePositiveAmount(pf.getDeclaredIncome());
                Long agentId = pf.getAgentId() > 0 ? Long.valueOf(pf.getAgentId()) : null;
                Proposal created = propService.createDraftProposal(pf.getProposerCustomerId(), pf.getProductId(),
                        agentId, sa, term.intValue(), ppt.intValue(), pf.getPremiumFrequency(),
                        pf.getOccupationDecl(), decInc, pf.getExistingInsurance(), user);
                addSuccess(request, "Proposal created in DRAFT: " + created.getProposalNo());
                return loadSummaryView(request, created.getProposalId(), mapping);
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("entry");
            }
        }

        if ("personal".equals(op) || "plan".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            loadDropdowns(request);
            long propId = parseLongParam(request, "proposalId", pf.getProposalId());
            Proposal p = propService.getProposal(propId);
            request.setAttribute("proposal", p);
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                populatePlanForm(pf, p);
                return mapping.findForward(op);
            }
            try {
                BigDecimal sa = ValidationUtil.parsePositiveAmount(pf.getSumAssured());
                Integer term = ValidationUtil.parsePositiveInt(pf.getPolicyTermYears());
                Integer ppt = ValidationUtil.parsePositiveInt(pf.getPptYears());
                if (sa == null || term == null || ppt == null) {
                    throw new BusinessRuleException("Sum Assured, Policy Term, and PPT must be valid positive numbers.");
                }
                BigDecimal inc = ValidationUtil.parsePositiveAmount(pf.getDeclaredIncome());
                Long agentId = pf.getAgentId() > 0 ? Long.valueOf(pf.getAgentId()) : null;
                propService.updatePlanDetails(propId, agentId, pf.getProductId(), sa, term.intValue(), ppt.intValue(),
                        pf.getPremiumFrequency(), pf.getOccupationDecl(), inc, pf.getExistingInsurance(), user);
                addSuccess(request, "Proposal plan and personal declarations saved.");
                return loadSummaryView(request, propId, mapping);
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward(op);
            }
        }

        if ("lifeAssured".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long propId = parseLongParam(request, "proposalId", pf.getProposalId());
            Proposal p = propService.getProposal(propId);
            request.setAttribute("proposal", p);
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                ProposalLifeAssured la = proposalDao.loadLifeAssured(propId);
                if (la != null) {
                    pf.setProposalId(propId);
                    pf.setLaFullName(la.getFullName());
                    pf.setLaDateOfBirth(la.getFormattedDob());
                    pf.setLaGender(la.getGender());
                    pf.setLaRelationProposer(la.getRelationProposer());
                    pf.setLaOccupation(la.getOccupation());
                    pf.setLaSmoker(la.isSmoker());
                    pf.setLaHeightCm(la.getHeightCm() == null ? "" : la.getHeightCm().toPlainString());
                    pf.setLaWeightKg(la.getWeightKg() == null ? "" : la.getWeightKg().toPlainString());
                } else {
                    Customer cust = customerDao.findById(p.getProposerCustomerId());
                    pf.setProposalId(propId);
                    if (cust != null) {
                        pf.setLaFullName(cust.getFullName());
                        pf.setLaDateOfBirth(cust.getFormattedDob());
                        pf.setLaGender(cust.getGender());
                        pf.setLaOccupation(cust.getOccupation());
                    }
                }
                return mapping.findForward("lifeAssured");
            }
            try {
                ProposalLifeAssured la = new ProposalLifeAssured();
                la.setProposalId(propId);
                la.setFullName(pf.getLaFullName());
                LocalDate dob = ValidationUtil.parseValidDate(pf.getLaDateOfBirth());
                if (dob == null) throw new BusinessRuleException("Life Assured Date of Birth (dd-MMM-yyyy) is required.");
                la.setDateOfBirth(dob);
                la.setGender(pf.getLaGender());
                la.setRelationProposer(pf.getLaRelationProposer());
                la.setOccupation(pf.getLaOccupation());
                la.setSmoker(pf.isLaSmoker());
                la.setHeightCm(ValidationUtil.parsePositiveAmount(pf.getLaHeightCm()));
                la.setWeightKg(ValidationUtil.parsePositiveAmount(pf.getLaWeightKg()));
                propService.saveLifeAssured(la, user);
                addSuccess(request, "Life Assured details saved.");
                return loadSummaryView(request, propId, mapping);
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("lifeAssured");
            }
        }

        if ("health".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long propId = parseLongParam(request, "proposalId", pf.getProposalId());
            Proposal p = propService.getProposal(propId);
            request.setAttribute("proposal", p);
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                ProposalHealth h = proposalDao.loadHealth(propId);
                pf.setProposalId(propId);
                if (h != null) {
                    pf.setGoodHealth(h.isGoodHealth());
                    pf.setHospitalized5y(h.isHospitalized5y());
                    pf.setChronicAilment(h.isChronicAilment());
                    pf.setFamilyHistoryNote(h.getFamilyHistoryNote());
                    pf.setHealthRemarks(h.getHealthRemarks());
                }
                return mapping.findForward("health");
            }
            ProposalHealth h = new ProposalHealth();
            h.setProposalId(propId);
            h.setGoodHealth(pf.isGoodHealth());
            h.setHospitalized5y(pf.isHospitalized5y());
            h.setChronicAilment(pf.isChronicAilment());
            h.setFamilyHistoryNote(pf.getFamilyHistoryNote());
            h.setHealthRemarks(pf.getHealthRemarks());
            propService.saveHealth(h, user);
            addSuccess(request, "Health declaration saved.");
            return loadSummaryView(request, propId, mapping);
        }

        if ("nominee".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long propId = parseLongParam(request, "proposalId", pf.getProposalId());
            Proposal p = propService.getProposal(propId);
            request.setAttribute("proposal", p);
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                ProposalNominee n = proposalDao.loadNominee(propId);
                pf.setProposalId(propId);
                if (n != null) {
                    pf.setNomineeName(n.getNomineeName());
                    pf.setRelationship(n.getRelationship());
                    pf.setNomineeDob(n.getFormattedNomineeDob());
                    pf.setSharePct(n.getSharePct() == null ? "100" : n.getSharePct().toPlainString());
                    pf.setAppointeeName(n.getAppointeeName());
                    pf.setAppointeeRel(n.getAppointeeRel());
                }
                return mapping.findForward("nominee");
            }
            try {
                ProposalNominee n = new ProposalNominee();
                n.setProposalId(propId);
                n.setNomineeName(pf.getNomineeName());
                n.setRelationship(pf.getRelationship());
                n.setNomineeDob(ValidationUtil.parseValidDate(pf.getNomineeDob()));
                BigDecimal share = ValidationUtil.parsePositiveAmount(pf.getSharePct());
                n.setSharePct(share == null ? new BigDecimal("100") : share);
                n.setAppointeeName(pf.getAppointeeName());
                n.setAppointeeRel(pf.getAppointeeRel());
                propService.saveNominee(n, user);
                addSuccess(request, "Nominee & Appointee details saved.");
                return loadSummaryView(request, propId, mapping);
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("nominee");
            }
        }

        if ("documents".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.UNDERWRITER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long propId = parseLongParam(request, "proposalId", pf.getProposalId());
            Proposal p = propService.getProposal(propId);
            request.setAttribute("proposal", p);
            List<ProposalDocument> docs = proposalDao.listDocuments(propId);
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                for (ProposalDocument doc : docs) {
                    boolean recd = "on".equalsIgnoreCase(request.getParameter("rec_" + doc.getPropDocId()))
                            || "true".equalsIgnoreCase(request.getParameter("rec_" + doc.getPropDocId()));
                    String refNo = request.getParameter("ref_" + doc.getPropDocId());
                    String rem = request.getParameter("rem_" + doc.getPropDocId());
                    proposalDao.updateDocumentChecklist(doc.getPropDocId(), recd, refNo, rem, user.getUsername());
                }
                addSuccess(request, "Document checklist updated.");
                docs = proposalDao.listDocuments(propId);
            }
            request.setAttribute("documents", docs);
            return mapping.findForward("documents");
        }

        if ("summary".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.UNDERWRITER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long propId = parseLongParam(request, "proposalId", pf.getProposalId());
            if ("POST".equalsIgnoreCase(request.getMethod()) && "submit".equals(request.getParameter("cmd"))) {
                try {
                    propService.submitProposal(propId, user);
                    addSuccess(request, "Proposal submitted successfully for Underwriting review.");
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return loadSummaryView(request, propId, mapping);
        }

        if ("uwQueue".equals(op)) {
            authorize(request, RoleCode.UNDERWRITER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            request.setAttribute("pendingQueue",
                    proposalDao.search(null, null, "SUBMITTED", null, 1, 50).getItems());
            request.setAttribute("underReviewQueue",
                    proposalDao.search(null, null, "UNDER_REVIEW", null, 1, 50).getItems());
            request.setAttribute("infoReqQueue",
                    proposalDao.search(null, null, "ADDITIONAL_INFO_REQUIRED", null, 1, 50).getItems());
            return mapping.findForward("uwQueue");
        }

        if ("uwReview".equals(op)) {
            authorize(request, RoleCode.UNDERWRITER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long propId = parseLongParam(request, "proposalId", pf.getProposalId());
            loadProposalFullDetails(request, propId);
            return mapping.findForward("uwReview");
        }

        if ("uwDecision".equals(op)) {
            UserSession user = authorize(request, RoleCode.UNDERWRITER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long propId = parseLongParam(request, "proposalId", pf.getProposalId());
            loadProposalFullDetails(request, propId);
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                pf.setProposalId(propId);
                return mapping.findForward("uwDecision");
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired underwriting decision submission.");
                return mapping.findForward("uwDecision");
            }
            saveToken(request);
            try {
                BigDecimal loading = MoneyUtil.ZERO;
                if (!ValidationUtil.isBlank(pf.getLoadingPct())) {
                    loading = MoneyUtil.parseAmount(pf.getLoadingPct());
                }
                propService.decideProposal(propId, pf.getDecisionType(), loading, pf.getDecisionReason(), user);
                addSuccess(request, "Underwriting decision recorded.");
                loadProposalFullDetails(request, propId);
                return mapping.findForward("uwReview");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("uwDecision");
            }
        }

        return mapping.findForward("search");
    }

    private ActionForward loadSummaryView(HttpServletRequest request, long proposalId, ActionMapping mapping) {
        loadProposalFullDetails(request, proposalId);
        return mapping.findForward("summary");
    }

    private void loadProposalFullDetails(HttpServletRequest request, long proposalId) {
        Proposal p = propService.getProposal(proposalId);
        request.setAttribute("proposal", p);
        request.setAttribute("customer", customerDao.findById(p.getProposerCustomerId()));
        request.setAttribute("lifeAssured", proposalDao.loadLifeAssured(proposalId));
        request.setAttribute("health", proposalDao.loadHealth(proposalId));
        request.setAttribute("nominee", proposalDao.loadNominee(proposalId));
        request.setAttribute("documents", proposalDao.listDocuments(proposalId));
        request.setAttribute("decisions", proposalDao.listDecisions(proposalId));
        request.setAttribute("history", proposalDao.listHistory(proposalId));
    }

    private void loadDropdowns(HttpServletRequest request) {
        request.setAttribute("products", productDao.listActiveProducts());
        request.setAttribute("agents", systemDao.listActiveAgents());
        request.setAttribute("customers", customerDao.search(null, null, null, 1, 50).getItems());
    }

    private void populatePlanForm(ProposalForm pf, Proposal p) {
        pf.setProposalId(p.getProposalId());
        pf.setProposalNo(p.getProposalNo());
        pf.setAgentId(p.getAgentId() == null ? 0L : p.getAgentId().longValue());
        pf.setProductId(p.getProductId());
        pf.setSumAssured(p.getSumAssured().toPlainString());
        pf.setPolicyTermYears(String.valueOf(p.getPolicyTermYears()));
        pf.setPptYears(String.valueOf(p.getPptYears()));
        pf.setPremiumFrequency(p.getPremiumFrequency());
        pf.setOccupationDecl(p.getOccupationDecl());
        pf.setDeclaredIncome(p.getDeclaredIncome() == null ? "0" : p.getDeclaredIncome().toPlainString());
        pf.setExistingInsurance(p.getExistingInsurance());
    }
}
