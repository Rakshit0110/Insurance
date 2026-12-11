package com.blac.lipas.service;

import com.blac.lipas.dao.BenefitsDAO;
import com.blac.lipas.dao.ClaimsDAO;
import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.dao.PremiumDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.exception.AuthorizationException;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.model.ClaimDocument;
import com.blac.lipas.model.ClaimSettlement;
import com.blac.lipas.model.DeathClaim;
import com.blac.lipas.model.MaturityCase;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.SurrenderCalculation;
import com.blac.lipas.model.SurrenderRequest;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Implements illustrative Bonus, Surrender, Maturity and Death Claim formulas
 * using BigDecimal with transparent component breakdowns.
 */
public class BenefitCalculationService {
    private final PolicyDAO policyDao = new PolicyDAO();
    private final ProductDAO productDao = new ProductDAO();
    private final PremiumDAO premiumDao = new PremiumDAO();
    private final BenefitsDAO benefitsDao = new BenefitsDAO();
    private final ClaimsDAO claimsDao = new ClaimsDAO();

    /**
     * Pure bonus calculation: (SumAssured / 1000) * RatePerThousand.
     */
    public BigDecimal calculateAnnualBonus(BigDecimal sumAssured, BigDecimal ratePerThousand) {
        if (sumAssured == null || ratePerThousand == null) {
            return MoneyUtil.ZERO;
        }
        BigDecimal units = MoneyUtil.scale(sumAssured).divide(MoneyUtil.ONE_THOUSAND, 6, MoneyUtil.ROUNDING_MODE);
        return MoneyUtil.scale(units.multiply(ratePerThousand));
    }

    /**
     * Pure surrender value calculation showing GSV, BSV, Deductions, and Net Surrender Value.
     */
    public SurrenderCalculation calculateSurrenderValues(long policyId, int elapsedYears, BigDecimal eligiblePremiumsPaid,
            BigDecimal gsvFactor, BigDecimal vestedBonus, BigDecimal bsvFactor, BigDecimal deductions, LocalDate calcDate, String calculatedBy) {
        BigDecimal gsv = MoneyUtil.scale(MoneyUtil.scale(eligiblePremiumsPaid).multiply(gsvFactor));
        BigDecimal bsv = MoneyUtil.scale(MoneyUtil.scale(vestedBonus).multiply(bsvFactor));
        BigDecimal gross = MoneyUtil.add(gsv, bsv);
        BigDecimal ded = MoneyUtil.scale(deductions);
        BigDecimal net = MoneyUtil.max(MoneyUtil.ZERO, MoneyUtil.subtract(gross, ded));

        SurrenderCalculation calc = new SurrenderCalculation();
        calc.setPolicyId(policyId);
        calc.setCalcDate(calcDate);
        calc.setElapsedYears(elapsedYears);
        calc.setEligiblePremPaid(MoneyUtil.scale(eligiblePremiumsPaid));
        calc.setGsvFactor(MoneyUtil.scaleRate(gsvFactor));
        calc.setGuaranteedSurrVal(gsv);
        calc.setVestedBonus(MoneyUtil.scale(vestedBonus));
        calc.setBsvFactor(MoneyUtil.scaleRate(bsvFactor));
        calc.setBonusSurrVal(bsv);
        calc.setDeductions(ded);
        calc.setNetSurrenderValue(net);
        calc.setFormulaVersion("SURR_SAMPLE_V1");
        calc.setCalculatedBy(calculatedBy);
        return calc;
    }

    /**
     * Pure maturity calculation: SumAssured + VestedBonus + TerminalBonus - Deductions.
     */
    public MaturityCase calculateMaturityBenefit(Policy policy, BigDecimal vestedBonus, BigDecimal terminalBonus,
            BigDecimal deductions, boolean dischargeRecd, boolean identityVerified) {
        BigDecimal sa = MoneyUtil.scale(policy.getSumAssured());
        BigDecimal vb = MoneyUtil.scale(vestedBonus);
        BigDecimal tb = MoneyUtil.scale(terminalBonus);
        BigDecimal gross = MoneyUtil.add(MoneyUtil.add(sa, vb), tb);
        BigDecimal ded = MoneyUtil.scale(deductions);
        BigDecimal net = MoneyUtil.max(MoneyUtil.ZERO, MoneyUtil.subtract(gross, ded));

        MaturityCase mc = new MaturityCase();
        mc.setPolicyId(policy.getPolicyId());
        mc.setPolicyNo(policy.getPolicyNo());
        mc.setCustomerName(policy.getCustomerName());
        mc.setMaturityDate(policy.getMaturityDate());
        mc.setDischargeDocReceived(dischargeRecd);
        mc.setIdentityVerified(identityVerified);
        mc.setSumAssured(sa);
        mc.setVestedBonus(vb);
        mc.setTerminalBonus(tb);
        mc.setGrossBenefit(gross);
        mc.setDeductions(ded);
        mc.setNetBenefit(net);
        mc.setBranchId(policy.getBranchId());
        return mc;
    }

    /**
     * Pure death benefit calculation: max(SumAssured, multiple * annualizedPremium) + VestedBonus - Deductions.
     */
    public BigDecimal calculateProvisionalDeathBenefit(BigDecimal sumAssured, BigDecimal annualizedPremium,
            BigDecimal premiumMultiple, BigDecimal vestedBonus, BigDecimal deductions) {
        BigDecimal minCover = MoneyUtil.scale(MoneyUtil.scale(annualizedPremium).multiply(premiumMultiple));
        BigDecimal baseCover = MoneyUtil.max(MoneyUtil.scale(sumAssured), minCover);
        BigDecimal gross = MoneyUtil.add(baseCover, MoneyUtil.scale(vestedBonus));
        return MoneyUtil.max(MoneyUtil.ZERO, MoneyUtil.subtract(gross, MoneyUtil.scale(deductions)));
    }

    // ---- WORKFLOW ORCHESTRATION ----
    public SurrenderRequest createSurrenderQuote(String policyNo, String reason, UserSession user) {
        Policy policy = policyDao.findByPolicyNo(policyNo);
        if (policy == null) throw new BusinessRuleException("Policy not found: " + policyNo);
        if (ValidationUtil.isBlank(reason)) throw new BusinessRuleException("Surrender reason is required.");

        Map<String, String> rules = productDao.getRuleMap(policy.getProductId());
        int minYears = Integer.parseInt(rules.getOrDefault("SURRENDER_MIN_YEARS", "3"));
        int elapsedYears = DateUtil.completedYearsBetween(policy.getCommencementDate(), user.getBusinessDate());

        SurrenderRequest req = new SurrenderRequest();
        req.setPolicyId(policy.getPolicyId());
        req.setPolicyNo(policy.getPolicyNo());
        req.setCustomerName(policy.getCustomerName());
        req.setRequestDate(user.getBusinessDate());
        req.setReason(reason.trim());
        req.setBranchId(user.getBranchId());

        if (!("IN_FORCE".equals(policy.getStatus()) || "PAID_UP".equals(policy.getStatus()))) {
            req.setEligible(false);
            req.setIneligibleReason("Policy status " + policy.getStatus() + " is not eligible for surrender.");
            return benefitsDao.createSurrenderQuote(req, null, user.getUsername());
        }
        if (elapsedYears < minYears) {
            req.setEligible(false);
            req.setIneligibleReason("Elapsed policy duration (" + elapsedYears + " years) is less than minimum required " + minYears + " years.");
            return benefitsDao.createSurrenderQuote(req, null, user.getUsername());
        }

        BigDecimal gsvFactor;
        if (elapsedYears <= 5) {
            gsvFactor = new BigDecimal(rules.getOrDefault("GSV_FACTOR_3_TO_5_YRS", "0.3000"));
        } else if (elapsedYears <= 10) {
            gsvFactor = new BigDecimal(rules.getOrDefault("GSV_FACTOR_6_TO_10_YRS", "0.5000"));
        } else {
            gsvFactor = new BigDecimal(rules.getOrDefault("GSV_FACTOR_11_PLUS_YRS", "0.6500"));
        }
        BigDecimal bsvFactor = new BigDecimal(rules.getOrDefault("BSV_FACTOR_DEFAULT", "0.4000"));

        BigDecimal paidPremiums = premiumDao.sumPaidPremiums(policy.getPolicyId());
        BigDecimal vestedBonus = benefitsDao.sumVestedBonus(policy.getPolicyId());
        BigDecimal deductions = policy.getOutstandingLoan() == null ? MoneyUtil.ZERO : policy.getOutstandingLoan();

        SurrenderCalculation calc = calculateSurrenderValues(policy.getPolicyId(), elapsedYears, paidPremiums,
                gsvFactor, vestedBonus, bsvFactor, deductions, user.getBusinessDate(), user.getUsername());
        req.setEligible(true);
        return benefitsDao.createSurrenderQuote(req, calc, user.getUsername());
    }

    public void decideSurrender(long surrenderId, boolean approve, UserSession user) {
        if (!user.hasAnyRole(RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Only a Branch Manager can approve or reject surrender requests.");
        }
        benefitsDao.decideSurrender(surrenderId, approve, user.getUsername(), user.getBranchId());
    }

    public String settleSurrender(long surrenderId, UserSession user) {
        if (!user.hasAnyRole(RoleCode.SERVICING_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Insufficient role to settle surrender payout.");
        }
        return benefitsDao.settleSurrender(surrenderId, user.getUsername(), user.getBranchId());
    }

    public MaturityCase calculateAndSaveMaturity(long policyId, boolean dischargeRecd, boolean identityVerified,
            BigDecimal extraDeductions, UserSession user) {
        Policy policy = policyDao.findById(policyId);
        if (policy == null) throw new BusinessRuleException("Policy not found.");
        BigDecimal vestedBonus = benefitsDao.sumVestedBonus(policyId);
        BigDecimal totalDed = MoneyUtil.add(policy.getOutstandingLoan(), extraDeductions);
        MaturityCase mc = calculateMaturityBenefit(policy, vestedBonus, MoneyUtil.ZERO, totalDed, dischargeRecd, identityVerified);
        return benefitsDao.saveOrUpdateMaturityCalculation(mc, user.getUsername());
    }

    public void approveMaturity(long maturityId, UserSession user) {
        if (!user.hasAnyRole(RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Only a Branch Manager can approve maturity benefits.");
        }
        benefitsDao.approveMaturity(maturityId, user.getUsername(), user.getBranchId());
    }

    public String settleMaturity(long maturityId, UserSession user) {
        if (!user.hasAnyRole(RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Only Claims Officer or Branch Manager can settle maturity benefits.");
        }
        return benefitsDao.settleMaturity(maturityId, user.getUsername(), user.getBranchId());
    }

    // ---- DEATH CLAIMS ----
    public DeathClaim intimateDeathClaim(String policyNo, LocalDate dateOfDeath, String causeOfDeath,
            String claimantName, String claimantRelation, String claimantContact, UserSession user) {
        Policy policy = policyDao.findByPolicyNo(policyNo);
        if (policy == null) throw new BusinessRuleException("Policy not found: " + policyNo);
        if (!("IN_FORCE".equals(policy.getStatus()) || "PAID_UP".equals(policy.getStatus()) || "GRACE_PERIOD".equals(policy.getStatus()))) {
            throw new BusinessRuleException("Policy " + policyNo + " in status " + policy.getStatus() + " is not eligible for active death claim intimation.");
        }
        if (dateOfDeath == null || dateOfDeath.isAfter(user.getBusinessDate())) {
            throw new BusinessRuleException("Date of death must be valid and cannot be in the future.");
        }
        if (dateOfDeath.isBefore(policy.getCommencementDate())) {
            throw new BusinessRuleException("Date of death cannot be before policy commencement date.");
        }
        if (ValidationUtil.isBlank(causeOfDeath) || ValidationUtil.isBlank(claimantName) || ValidationUtil.isBlank(claimantContact)) {
            throw new BusinessRuleException("Cause of death, claimant name, and contact details are mandatory.");
        }

        Map<String, String> rules = productDao.getRuleMap(policy.getProductId());
        int contestabilityYears = Integer.parseInt(rules.getOrDefault("CONTESTABILITY_YEARS", "2"));
        boolean contestable = DateUtil.completedYearsBetween(policy.getCommencementDate(), dateOfDeath) < contestabilityYears;
        BigDecimal multiple = new BigDecimal(rules.getOrDefault("DEATH_PREMIUM_MULTIPLE", "10.00"));
        BigDecimal vestedBonus = benefitsDao.sumVestedBonus(policy.getPolicyId());
        BigDecimal provisional = calculateProvisionalDeathBenefit(policy.getSumAssured(), policy.getModalPremium(),
                multiple, vestedBonus, policy.getOutstandingLoan());

        DeathClaim claim = new DeathClaim();
        claim.setPolicyId(policy.getPolicyId());
        claim.setPolicyNo(policy.getPolicyNo());
        claim.setCustomerName(policy.getCustomerName());
        claim.setIntimationDate(user.getBusinessDate());
        claim.setDateOfDeath(dateOfDeath);
        claim.setCauseOfDeath(causeOfDeath.trim());
        claim.setClaimantName(claimantName.trim());
        claim.setClaimantRelation(claimantRelation);
        claim.setClaimantContact(claimantContact.trim());
        claim.setProvisionalBenefit(provisional);
        claim.setDeductions(policy.getOutstandingLoan());
        claim.setFormulaVersion("DEATH_ENDOW_V1");
        claim.setContestabilityFlag(contestable);
        claim.setExclusionFlag(false);
        claim.setBranchId(user.getBranchId());

        return claimsDao.registerIntimation(claim, policy.getStatus(), user.getUsername());
    }

    public void assessClaim(long claimId, BigDecimal provisionalBenefit, BigDecimal deductions,
            boolean contestability, boolean exclusion, String notes, UserSession user) {
        if (!user.hasAnyRole(RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Only Claims Officer or Branch Manager can assess death claims.");
        }
        DeathClaim claim = claimsDao.findById(claimId);
        if (claim == null) throw new BusinessRuleException("Death claim not found.");
        List<ClaimDocument> docs = claimsDao.listDocuments(claimId);
        for (ClaimDocument d : docs) {
            if (d.isMandatory() && !d.isReceived()) {
                throw new BusinessRuleException("Mandatory claim document '" + d.getDocName() + "' must be verified before assessment.");
            }
        }
        claimsDao.updateClaimAssessment(claimId, claim.getClaimNo(), provisionalBenefit, deductions,
                "DEATH_ENDOW_V1", contestability, exclusion, notes, user.getUsername(), user.getBranchId());
    }

    public void decideClaim(long claimId, String decisionType, BigDecimal approvedAmount, String reason, UserSession user) {
        if (!user.hasAnyRole(RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Only a Branch Manager can approve or reject death claims.");
        }
        DeathClaim claim = claimsDao.findById(claimId);
        if (claim == null) throw new BusinessRuleException("Death claim not found.");
        if (ValidationUtil.isBlank(reason)) throw new BusinessRuleException("Decision reason is mandatory.");
        claimsDao.decideClaim(claimId, claim.getClaimNo(), claim.getPolicyId(), decisionType, approvedAmount, reason.trim(),
                user.getUsername(), user.getBranchId());
    }

    public ClaimSettlement settleClaim(long claimId, String paymentMode, String instrumentRef, UserSession user) {
        if (!user.hasAnyRole(RoleCode.CLAIMS_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Insufficient role to settle death claim.");
        }
        if (ValidationUtil.isBlank(instrumentRef)) {
            throw new BusinessRuleException("Cheque/DD/Transaction instrument reference is mandatory.");
        }
        return claimsDao.settleClaim(claimId, paymentMode, instrumentRef.trim(), user.getBusinessDate(),
                user.getUsername(), user.getBranchId());
    }
}
