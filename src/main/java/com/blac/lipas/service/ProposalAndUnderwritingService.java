package com.blac.lipas.service;

import com.blac.lipas.dao.CustomerDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.dao.ProposalDAO;
import com.blac.lipas.exception.AuthorizationException;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.model.Customer;
import com.blac.lipas.model.PremiumQuoteResult;
import com.blac.lipas.model.Product;
import com.blac.lipas.model.Proposal;
import com.blac.lipas.model.ProposalDocument;
import com.blac.lipas.model.ProposalHealth;
import com.blac.lipas.model.ProposalLifeAssured;
import com.blac.lipas.model.ProposalNominee;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.util.PaginatedResult;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.util.List;

public class ProposalAndUnderwritingService {
    private final ProposalDAO proposalDao = new ProposalDAO();
    private final CustomerDAO customerDao = new CustomerDAO();
    private final ProductDAO productDao = new ProductDAO();
    private final PremiumCalculationService premiumService = new PremiumCalculationService();

    public PaginatedResult<Proposal> searchProposals(String proposalNo, String customerName, String status, UserSession user, int page, int pageSize) {
        String enteredByOnly = user.getRoleCode() == RoleCode.AGENT_DESK ? user.getUsername() : null;
        return proposalDao.search(proposalNo, customerName, status, enteredByOnly, page, pageSize);
    }

    public Proposal getProposal(long proposalId) {
        Proposal p = proposalDao.findById(proposalId);
        if (p == null) {
            throw new BusinessRuleException("Proposal not found.");
        }
        return p;
    }

    public Proposal createDraftProposal(long proposerCustomerId, long productId, Long agentId,
            BigDecimal sumAssured, int termYears, int pptYears, String frequency,
            String occupationDecl, BigDecimal declaredIncome, String existingInsurance, UserSession user) {

        Customer customer = customerDao.findById(proposerCustomerId);
        if (customer == null) {
            throw new BusinessRuleException("Proposer customer not found.");
        }
        int entryAge = DateUtil.calculateAge(customer.getDateOfBirth(), user.getBusinessDate());
        PremiumQuoteResult quote = premiumService.calculateQuoteFromMaster(
                productId, entryAge, sumAssured, termYears, pptYears, frequency, MoneyUtil.ZERO, user.getBusinessDate());

        Proposal p = new Proposal();
        p.setBranchId(user.getBranchId());
        p.setAgentId(agentId);
        p.setProposerCustomerId(proposerCustomerId);
        p.setProductId(productId);
        p.setSumAssured(sumAssured);
        p.setPolicyTermYears(termYears);
        p.setPptYears(pptYears);
        p.setPremiumFrequency(frequency);
        p.setEntryAge(entryAge);
        p.setBaseAnnualPremium(quote.getAnnualBasePremium());
        p.setModalPremium(quote.getTotalModalPremium());
        p.setOccupationDecl(ValidationUtil.isBlank(occupationDecl) ? customer.getOccupation() : occupationDecl.trim());
        p.setDeclaredIncome(declaredIncome != null ? declaredIncome : customer.getAnnualIncome());
        p.setExistingInsurance(existingInsurance);
        p.setProposalDate(user.getBusinessDate());

        return proposalDao.createProposal(p, user.getUsername());
    }

    public void updatePlanDetails(long proposalId, Long agentId, long productId, BigDecimal sumAssured,
            int termYears, int pptYears, String frequency, String occupationDecl, BigDecimal declaredIncome,
            String existingInsurance, UserSession user) {
        Proposal existing = getProposal(proposalId);
        ensureEditable(existing);
        Customer customer = customerDao.findById(existing.getProposerCustomerId());
        int entryAge = DateUtil.calculateAge(customer.getDateOfBirth(), existing.getProposalDate());
        PremiumQuoteResult quote = premiumService.calculateQuoteFromMaster(
                productId, entryAge, sumAssured, termYears, pptYears, frequency, existing.getLoadingPct(), existing.getProposalDate());

        existing.setAgentId(agentId);
        existing.setProductId(productId);
        existing.setSumAssured(sumAssured);
        existing.setPolicyTermYears(termYears);
        existing.setPptYears(pptYears);
        existing.setPremiumFrequency(frequency);
        existing.setEntryAge(entryAge);
        existing.setBaseAnnualPremium(quote.getAnnualBasePremium());
        existing.setModalPremium(quote.getTotalModalPremium());
        existing.setOccupationDecl(occupationDecl);
        existing.setDeclaredIncome(declaredIncome);
        existing.setExistingInsurance(existingInsurance);
        proposalDao.updatePlanAndPersonal(existing, user.getUsername());
    }

    public void saveLifeAssured(ProposalLifeAssured la, UserSession user) {
        Proposal existing = getProposal(la.getProposalId());
        ensureEditable(existing);
        if (ValidationUtil.isBlank(la.getFullName()) || la.getDateOfBirth() == null || ValidationUtil.isBlank(la.getOccupation())) {
            throw new BusinessRuleException("Life Assured full name, date of birth, and occupation are required.");
        }
        if (la.getDateOfBirth().isAfter(user.getBusinessDate())) {
            throw new BusinessRuleException("Life Assured date of birth cannot be in the future.");
        }
        proposalDao.saveLifeAssured(la, user.getUsername());
    }

    public void saveHealth(ProposalHealth health, UserSession user) {
        Proposal existing = getProposal(health.getProposalId());
        ensureEditable(existing);
        proposalDao.saveHealth(health, user.getUsername());
    }

    public void saveNominee(ProposalNominee nominee, UserSession user) {
        Proposal existing = getProposal(nominee.getProposalId());
        ensureEditable(existing);
        if (ValidationUtil.isBlank(nominee.getNomineeName()) || ValidationUtil.isBlank(nominee.getRelationship())) {
            throw new BusinessRuleException("Nominee name and relationship are required.");
        }
        if (nominee.getSharePct() == null || nominee.getSharePct().compareTo(MoneyUtil.ZERO) <= 0
                || nominee.getSharePct().compareTo(MoneyUtil.ONE_HUNDRED) > 0) {
            throw new BusinessRuleException("Nominee share percentage must be between 1 and 100.");
        }
        if (nominee.getNomineeDob() != null) {
            int age = DateUtil.calculateAge(nominee.getNomineeDob(), user.getBusinessDate());
            if (age < 18 && ValidationUtil.isBlank(nominee.getAppointeeName())) {
                throw new BusinessRuleException("Appointee name is mandatory when the nominee is a minor (under 18).");
            }
        }
        proposalDao.saveNominee(nominee, user.getUsername());
    }

    public void submitProposal(long proposalId, UserSession user) {
        Proposal p = getProposal(proposalId);
        if (!("DRAFT".equals(p.getStatus()) || "ADDITIONAL_INFO_REQUIRED".equals(p.getStatus()))) {
            throw new BusinessRuleException("Only DRAFT or ADDITIONAL_INFO_REQUIRED proposals can be submitted.");
        }
        if (proposalDao.loadLifeAssured(proposalId) == null) {
            throw new BusinessRuleException("Complete Life Assured details before submitting the proposal.");
        }
        if (proposalDao.loadHealth(proposalId) == null) {
            throw new BusinessRuleException("Complete Health Declaration before submitting the proposal.");
        }
        if (proposalDao.loadNominee(proposalId) == null) {
            throw new BusinessRuleException("Complete Nominee details before submitting the proposal.");
        }
        List<ProposalDocument> docs = proposalDao.listDocuments(proposalId);
        for (ProposalDocument doc : docs) {
            if (doc.isMandatory() && !doc.isReceived()) {
                throw new BusinessRuleException("Mandatory document '" + doc.getDocName() + "' must be marked received before submission.");
            }
        }
        proposalDao.submitProposal(proposalId, p.getProposalNo(), p.getStatus(), user.getUsername(), user.getBranchId());
    }

    public void decideProposal(long proposalId, String decisionType, BigDecimal loadingPct, String reason, UserSession user) {
        if (!user.hasAnyRole(RoleCode.UNDERWRITER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Only an Underwriter or Branch Manager can record underwriting decisions.");
        }
        Proposal p = getProposal(proposalId);
        if ("ISSUED".equals(p.getStatus()) || "DECLINED".equals(p.getStatus())) {
            throw new BusinessRuleException("Proposal " + p.getProposalNo() + " is finalized (" + p.getStatus() + ") and cannot be modified.");
        }
        if (ValidationUtil.isBlank(reason)) {
            throw new BusinessRuleException("Decision reason / underwriting remarks are mandatory.");
        }

        BigDecimal effectiveLoading = MoneyUtil.ZERO;
        String newStatus;
        if ("UNDER_REVIEW".equals(decisionType)) {
            newStatus = "UNDER_REVIEW";
        } else if ("ADDITIONAL_INFO_REQUIRED".equals(decisionType)) {
            newStatus = "ADDITIONAL_INFO_REQUIRED";
        } else if ("ACCEPTED_STANDARD".equals(decisionType)) {
            newStatus = "READY_FOR_ISSUE";
        } else if ("ACCEPTED_LOADED".equals(decisionType)) {
            if (loadingPct == null || loadingPct.compareTo(MoneyUtil.ZERO) <= 0) {
                throw new BusinessRuleException("Loading percentage (> 0%) is required when accepting with loading.");
            }
            effectiveLoading = MoneyUtil.scale(loadingPct);
            newStatus = "READY_FOR_ISSUE";
        } else if ("DECLINED".equals(decisionType)) {
            newStatus = "DECLINED";
        } else {
            throw new BusinessRuleException("Unsupported underwriting decision: " + decisionType);
        }

        Product prod = productDao.findById(p.getProductId());
        PremiumQuoteResult quote = premiumService.calculateQuoteFromMaster(
                prod.getProductId(), p.getEntryAge(), p.getSumAssured(), p.getPolicyTermYears(),
                p.getPptYears(), p.getPremiumFrequency(), effectiveLoading, p.getProposalDate());

        proposalDao.recordUnderwritingDecision(proposalId, p.getProposalNo(), p.getStatus(),
                newStatus, decisionType, effectiveLoading, quote.getTotalModalPremium(),
                reason.trim(), user.getUsername(), user.getBranchId());
    }

    private void ensureEditable(Proposal p) {
        if (!("DRAFT".equals(p.getStatus()) || "ADDITIONAL_INFO_REQUIRED".equals(p.getStatus()))) {
            throw new BusinessRuleException("Proposal " + p.getProposalNo() + " in status " + p.getStatus() + " cannot be edited.");
        }
    }
}
