package com.blac.lipas.service;

import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.dao.ProposalDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.PremiumQuoteResult;
import com.blac.lipas.model.PremiumSchedule;
import com.blac.lipas.model.Product;
import com.blac.lipas.model.ProductRate;
import com.blac.lipas.model.Proposal;
import com.blac.lipas.model.ProposalNominee;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.util.PaginatedResult;
import java.time.LocalDate;
import java.util.List;

public class PolicyIssuanceService {
    private final ProposalDAO proposalDao = new ProposalDAO();
    private final PolicyDAO policyDao = new PolicyDAO();
    private final ProductDAO productDao = new ProductDAO();
    private final PremiumCalculationService premiumService = new PremiumCalculationService();

    public PaginatedResult<Policy> searchPolicies(String policyNo, String customerName, String status, Long branchId, int page, int pageSize) {
        return policyDao.search(policyNo, customerName, status, branchId, page, pageSize);
    }

    public Policy getPolicyById(long policyId) {
        Policy p = policyDao.findById(policyId);
        if (p == null) throw new BusinessRuleException("Policy record not found.");
        return p;
    }

    public Policy getPolicyByNo(String policyNo) {
        Policy p = policyDao.findByPolicyNo(policyNo);
        if (p == null) throw new BusinessRuleException("Policy not found: " + policyNo);
        return p;
    }

    public Policy issuePolicy(long proposalId, LocalDate commencementDate, UserSession user) {
        Proposal prop = proposalDao.findById(proposalId);
        if (prop == null) {
            throw new BusinessRuleException("Proposal not found.");
        }
        if ("DECLINED".equals(prop.getStatus())) {
            throw new BusinessRuleException("A declined proposal (" + prop.getProposalNo() + ") cannot be issued as a policy.");
        }
        if (!"READY_FOR_ISSUE".equals(prop.getStatus())) {
            throw new BusinessRuleException("Proposal " + prop.getProposalNo() + " must be READY_FOR_ISSUE before issuance. Current status: " + prop.getStatus());
        }
        if (commencementDate == null) {
            commencementDate = user.getBusinessDate();
        }

        Product product = productDao.findById(prop.getProductId());
        ProductRate rate = productDao.findApplicableRate(prop.getProductId(), prop.getEntryAge(),
                prop.getPolicyTermYears(), prop.getSumAssured(), prop.getProposalDate());
        if (rate == null) {
            throw new BusinessRuleException("Applicable rate band not found for proposal " + prop.getProposalNo());
        }

        PremiumQuoteResult quote = premiumService.calculateQuote(product, rate, prop.getEntryAge(),
                prop.getSumAssured(), prop.getPolicyTermYears(), prop.getPptYears(),
                prop.getPremiumFrequency(), prop.getLoadingPct(), commencementDate);

        List<PremiumSchedule> schedule = premiumService.generatePremiumSchedule(
                quote.getModalBasePremium(), quote.getLoadingAmount(), quote.getTaxAmount(),
                quote.getTotalModalPremium(), prop.getPptYears(), prop.getPremiumFrequency(), commencementDate);

        ProposalNominee propNominee = proposalDao.loadNominee(proposalId);

        Policy policy = new Policy();
        policy.setProposalId(prop.getProposalId());
        policy.setCustomerId(prop.getProposerCustomerId());
        policy.setBranchId(prop.getBranchId());
        policy.setAgentId(prop.getAgentId());
        policy.setProductId(prop.getProductId());
        policy.setSumAssured(prop.getSumAssured());
        policy.setPolicyTermYears(prop.getPolicyTermYears());
        policy.setPptYears(prop.getPptYears());
        policy.setPremiumFrequency(prop.getPremiumFrequency());
        policy.setEntryAge(prop.getEntryAge());
        policy.setRateVersion(quote.getRateVersion());
        policy.setRatePerThousand(quote.getRatePerThousand());
        policy.setBasePremium(quote.getModalBasePremium());
        policy.setLoadingAmount(quote.getLoadingAmount());
        policy.setTaxAmount(quote.getTaxAmount());
        policy.setModalPremium(quote.getTotalModalPremium());
        policy.setCommencementDate(commencementDate);
        policy.setMaturityDate(commencementDate.plusYears(prop.getPolicyTermYears()));
        policy.setNextDueDate(schedule.isEmpty() ? null : schedule.get(0).getDueDate());

        return policyDao.issuePolicy(policy, schedule, propNominee, user.getUsername());
    }
}
