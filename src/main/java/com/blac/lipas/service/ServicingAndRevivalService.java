package com.blac.lipas.service;

import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.dao.PremiumDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.dao.ServicingDAO;
import com.blac.lipas.exception.AuthorizationException;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.PolicyNominee;
import com.blac.lipas.model.PremiumReceipt;
import com.blac.lipas.model.PremiumSchedule;
import com.blac.lipas.model.RevivalRequest;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ServicingAndRevivalService {
    private final PolicyDAO policyDao = new PolicyDAO();
    private final PremiumDAO premiumDao = new PremiumDAO();
    private final ProductDAO productDao = new ProductDAO();
    private final ServicingDAO servicingDao = new ServicingDAO();

    /**
     * Pure calculation of overdue premium and simple pro-rata interest for policy revival.
     */
    public RevivalRequest calculateRevivalQuote(Policy policy, List<PremiumSchedule> schedule,
            BigDecimal annualInterestPct, int maxRevivalMonths, LocalDate asOfDate) {
        if (!"LAPSED".equals(policy.getStatus())) {
            throw new BusinessRuleException("Policy " + policy.getPolicyNo() + " is in status " + policy.getStatus() + ". Only LAPSED policies can apply for revival.");
        }

        int overdueCount = 0;
        BigDecimal overdueAmt = MoneyUtil.ZERO;
        BigDecimal interestTotal = MoneyUtil.ZERO;
        LocalDate earliestUnpaidDue = null;

        for (PremiumSchedule s : schedule) {
            if ("OVERDUE".equals(s.getStatus()) || "PART_PAID".equals(s.getStatus())
                    || ("DUE".equals(s.getStatus()) && !s.getDueDate().isAfter(asOfDate))) {
                overdueCount++;
                overdueAmt = MoneyUtil.add(overdueAmt, s.getBalanceDue());
                if (earliestUnpaidDue == null || s.getDueDate().isBefore(earliestUnpaidDue)) {
                    earliestUnpaidDue = s.getDueDate();
                }
                long daysLate = Math.max(0, DateUtil.daysBetween(s.getDueDate(), asOfDate));
                BigDecimal instInterest = s.getBalanceDue()
                        .multiply(annualInterestPct)
                        .multiply(new BigDecimal(daysLate))
                        .divide(new BigDecimal("36500"), MoneyUtil.CURRENCY_SCALE, MoneyUtil.ROUNDING_MODE);
                interestTotal = MoneyUtil.add(interestTotal, instInterest);
            }
        }

        if (overdueCount == 0) {
            throw new BusinessRuleException("No overdue installments found on lapsed policy " + policy.getPolicyNo());
        }
        int monthsElapsed = earliestUnpaidDue == null ? 0 : DateUtil.completedMonthsBetween(earliestUnpaidDue, asOfDate);
        if (monthsElapsed > maxRevivalMonths) {
            throw new BusinessRuleException("Policy elapsed " + monthsElapsed + " months since first unpaid due date, exceeding maximum revival window of " + maxRevivalMonths + " months.");
        }

        RevivalRequest quote = new RevivalRequest();
        quote.setPolicyId(policy.getPolicyId());
        quote.setPolicyNo(policy.getPolicyNo());
        quote.setCustomerName(policy.getCustomerName());
        quote.setRequestDate(asOfDate);
        quote.setOverdueInstallments(overdueCount);
        quote.setOverduePremiumAmt(overdueAmt);
        quote.setInterestRatePct(MoneyUtil.scale(annualInterestPct));
        quote.setLateFeeInterest(interestTotal);
        quote.setTotalRevivalDue(MoneyUtil.add(overdueAmt, interestTotal));
        quote.setUwReviewRequired(monthsElapsed >= 6);
        return quote;
    }

    public RevivalRequest prepareRevivalQuote(String policyNo, LocalDate asOfDate) {
        Policy policy = policyDao.findByPolicyNo(policyNo);
        if (policy == null) throw new BusinessRuleException("Policy not found: " + policyNo);
        Map<String, String> rules = productDao.getRuleMap(policy.getProductId());
        BigDecimal ratePct = new BigDecimal(rules.getOrDefault("REVIVAL_INTEREST_PCT", "9.00"));
        int maxMonths = Integer.parseInt(rules.getOrDefault("REVIVAL_MAX_MONTHS", "60"));
        List<PremiumSchedule> schedule = premiumDao.listScheduleByPolicy(policy.getPolicyId());
        return calculateRevivalQuote(policy, schedule, ratePct, maxMonths, asOfDate);
    }

    public RevivalRequest submitRevivalApplication(String policyNo, boolean healthDeclReceived, UserSession user) {
        if (!healthDeclReceived) {
            throw new BusinessRuleException("Signed Declaration of Good Health is mandatory to submit a revival request.");
        }
        RevivalRequest req = prepareRevivalQuote(policyNo, user.getBusinessDate());
        req.setHealthDeclReceived(true);
        req.setBranchId(user.getBranchId());
        return servicingDao.createRevivalRequest(req, user.getUsername());
    }

    public void decideRevival(long revivalId, boolean approve, String remarks, UserSession user) {
        if (!user.hasAnyRole(RoleCode.BRANCH_MANAGER, RoleCode.UNDERWRITER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Only a Branch Manager or Underwriter can approve/reject policy revivals.");
        }
        if (ValidationUtil.isBlank(remarks)) {
            throw new BusinessRuleException("Approval or rejection remarks are required.");
        }
        servicingDao.decideRevival(revivalId, approve, remarks.trim(), user.getUsername(), user.getBranchId());
    }

    public PremiumReceipt collectRevivalPayment(long revivalId, String paymentMode, String instrumentNo,
            String bankName, String idempotencyKey, UserSession user) {
        if ("CHEQUE".equals(paymentMode) || "DEMAND_DRAFT".equals(paymentMode)) {
            if (ValidationUtil.isBlank(instrumentNo) || ValidationUtil.isBlank(bankName)) {
                throw new BusinessRuleException("Instrument number and bank name are required for Cheque/DD.");
            }
        }
        return servicingDao.completeRevivalPayment(revivalId, user.getBusinessDate(), paymentMode,
                instrumentNo, bankName, idempotencyKey, user.getUsername(), user.getBranchId());
    }

    public void changePolicyNominee(String policyNo, PolicyNominee nominee, String reason, UserSession user) {
        if (!user.hasAnyRole(RoleCode.SERVICING_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new AuthorizationException("Only Policy Servicing Officers or Branch Managers can update policy nominees.");
        }
        Policy p = policyDao.findByPolicyNo(policyNo);
        if (p == null) throw new BusinessRuleException("Policy not found: " + policyNo);
        if (ValidationUtil.isBlank(nominee.getNomineeName()) || ValidationUtil.isBlank(nominee.getRelationship())
                || ValidationUtil.isBlank(reason)) {
            throw new BusinessRuleException("Nominee name, relationship, and servicing reason are mandatory.");
        }
        policyDao.changeNominee(p.getPolicyId(), p.getPolicyNo(), nominee, reason.trim(), user.getUsername(), user.getBranchId());
    }
}
