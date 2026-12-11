package com.blac.lipas.service;

import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.dao.PremiumDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.PremiumQuoteResult;
import com.blac.lipas.model.PremiumReceipt;
import com.blac.lipas.model.PremiumSchedule;
import com.blac.lipas.model.Product;
import com.blac.lipas.model.ProductRate;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PremiumCalculationService {
    private final ProductDAO productDao = new ProductDAO();
    private final PolicyDAO policyDao = new PolicyDAO();
    private final PremiumDAO premiumDao = new PremiumDAO();

    public PremiumQuoteResult calculateQuoteFromMaster(long productId, int entryAge, BigDecimal sumAssured,
            int termYears, int pptYears, String frequency, BigDecimal loadingPct, LocalDate calcDate) {
        Product product = productDao.findById(productId);
        if (product == null || !product.isActive()) {
            throw new BusinessRuleException("Selected insurance product is not active.");
        }
        validateQuoteInputs(product, entryAge, sumAssured, termYears, pptYears, frequency);

        ProductRate rate = productDao.findApplicableRate(productId, entryAge, termYears, sumAssured, calcDate);
        if (rate == null) {
            throw new BusinessRuleException("No active premium rate found for Age=" + entryAge
                    + ", Term=" + termYears + ", Sum Assured=" + MoneyUtil.formatInr(sumAssured));
        }
        return calculateQuote(product, rate, entryAge, sumAssured, termYears, pptYears, frequency, loadingPct, calcDate);
    }

    /**
     * Pure deterministic premium quote calculation (unit-testable without DB).
     */
    public PremiumQuoteResult calculateQuote(Product product, ProductRate rate, int entryAge, BigDecimal sumAssured,
            int termYears, int pptYears, String frequency, BigDecimal loadingPct, LocalDate calcDate) {
        validateQuoteInputs(product, entryAge, sumAssured, termYears, pptYears, frequency);

        BigDecimal saUnits = MoneyUtil.scale(sumAssured).divide(MoneyUtil.ONE_THOUSAND, 6, MoneyUtil.ROUNDING_MODE);
        BigDecimal annualBase = MoneyUtil.scale(saUnits.multiply(rate.getRatePerThousand()));
        BigDecimal modalFactor = resolveModalFactor(rate, frequency);
        BigDecimal modalBase = MoneyUtil.scale(annualBase.multiply(modalFactor));

        BigDecimal effectiveLoadingPct = loadingPct == null ? MoneyUtil.ZERO : MoneyUtil.scale(loadingPct);
        if (effectiveLoadingPct.compareTo(MoneyUtil.ZERO) < 0 || effectiveLoadingPct.compareTo(new BigDecimal("200")) > 0) {
            throw new BusinessRuleException("Underwriting loading % must be between 0 and 200.");
        }
        BigDecimal loadingAmount = MoneyUtil.percentageOf(modalBase, effectiveLoadingPct);

        BigDecimal taxPct = product.getTaxLevyPct() == null ? MoneyUtil.ZERO : MoneyUtil.scale(product.getTaxLevyPct());
        BigDecimal preTaxTotal = MoneyUtil.add(modalBase, loadingAmount);
        BigDecimal taxAmount = MoneyUtil.percentageOf(preTaxTotal, taxPct);
        BigDecimal totalModal = MoneyUtil.add(preTaxTotal, taxAmount);

        PremiumQuoteResult res = new PremiumQuoteResult();
        res.setProductCode(product.getProductCode());
        res.setProductName(product.getProductName());
        res.setEntryAge(entryAge);
        res.setSumAssured(MoneyUtil.scale(sumAssured));
        res.setPolicyTermYears(termYears);
        res.setPptYears(pptYears);
        res.setPremiumFrequency(frequency);
        res.setRateVersion(rate.getRateVersion());
        res.setRatePerThousand(rate.getRatePerThousand());
        res.setModalFactor(modalFactor);
        res.setAnnualBasePremium(annualBase);
        res.setModalBasePremium(modalBase);
        res.setLoadingPct(effectiveLoadingPct);
        res.setLoadingAmount(loadingAmount);
        res.setTaxPct(taxPct);
        res.setTaxAmount(taxAmount);
        res.setTotalModalPremium(totalModal);
        res.setCalculationDate(calcDate);
        return res;
    }

    /**
     * Generates deterministic premium installment schedule rows for the entire Premium Paying Term (PPT).
     */
    public List<PremiumSchedule> generatePremiumSchedule(BigDecimal basePremium, BigDecimal loadingAmount,
            BigDecimal taxAmount, BigDecimal totalModalPremium, int pptYears, String frequency, LocalDate commencementDate) {
        int monthsStep = resolveFrequencyMonths(frequency);
        int installmentsPerYear = 12 / monthsStep;
        int totalInstallments = pptYears * installmentsPerYear;

        List<PremiumSchedule> list = new ArrayList<>(totalInstallments);
        for (int i = 0; i < totalInstallments; i++) {
            PremiumSchedule row = new PremiumSchedule();
            row.setInstallmentNo(i + 1);
            LocalDate dueDate = i == 0 ? commencementDate : DateUtil.addMonthsWithAnchor(commencementDate, i * monthsStep);
            row.setDueDate(dueDate);
            row.setBasePremium(MoneyUtil.scale(basePremium));
            row.setLoadingAmount(MoneyUtil.scale(loadingAmount));
            row.setTaxAmount(MoneyUtil.scale(taxAmount));
            row.setTotalDue(MoneyUtil.scale(totalModalPremium));
            row.setAmountPaid(MoneyUtil.ZERO);
            row.setBalanceDue(MoneyUtil.scale(totalModalPremium));
            row.setStatus("DUE");
            list.add(row);
        }
        return list;
    }

    public PremiumReceipt collectPremium(String policyNo, LocalDate collectionDate, String paymentMode,
            String instrumentNo, LocalDate instrumentDate, String bankName, BigDecimal amount,
            String idempotencyKey, UserSession user) {
        if (ValidationUtil.isBlank(policyNo)) {
            throw new BusinessRuleException("Policy number is required.");
        }
        if (collectionDate == null) {
            throw new BusinessRuleException("Collection date is required.");
        }
        if (collectionDate.isAfter(user.getBusinessDate())) {
            throw new BusinessRuleException("Collection date cannot exceed current branch business date ("
                    + DateUtil.formatDisplay(user.getBusinessDate()) + ").");
        }
        if (!MoneyUtil.isPositive(amount)) {
            throw new BusinessRuleException("Collection amount must be positive.");
        }
        if ("CHEQUE".equals(paymentMode) || "DEMAND_DRAFT".equals(paymentMode)) {
            if (ValidationUtil.isBlank(instrumentNo) || ValidationUtil.isBlank(bankName)) {
                throw new BusinessRuleException("Instrument number and bank name are mandatory for Cheque / Demand Draft.");
            }
        }
        Policy policy = policyDao.findByPolicyNo(policyNo);
        if (policy == null) {
            throw new BusinessRuleException("Policy not found: " + policyNo);
        }
        Product product = productDao.findById(policy.getProductId());
        boolean allowPartial = product != null && product.isPartialPaymentAllowed();

        return premiumDao.collectPremium(policy.getPolicyId(), policy.getPolicyNo(), collectionDate, paymentMode,
                instrumentNo, instrumentDate, bankName, amount, allowPartial, idempotencyKey,
                user.getUsername(), user.getBranchId());
    }

    public String reverseReceipt(long receiptId, String reason, UserSession user) {
        if (!user.hasAnyRole(RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN)) {
            throw new BusinessRuleException("Only a Branch Manager or System Administrator can authorize a premium receipt reversal.");
        }
        if (ValidationUtil.isBlank(reason)) {
            throw new BusinessRuleException("Reversal reason is mandatory.");
        }
        return premiumDao.reverseReceipt(receiptId, reason.trim(), user.getUsername(), user.getUsername(), user.getBranchId());
    }

    public BigDecimal resolveModalFactor(ProductRate rate, String frequency) {
        if ("ANNUAL".equalsIgnoreCase(frequency)) {
            return BigDecimal.ONE.setScale(MoneyUtil.RATE_SCALE, MoneyUtil.ROUNDING_MODE);
        } else if ("HALF_YEARLY".equalsIgnoreCase(frequency)) {
            return rate.getHalfYearlyFactor();
        } else if ("QUARTERLY".equalsIgnoreCase(frequency)) {
            return rate.getQuarterlyFactor();
        } else if ("MONTHLY".equalsIgnoreCase(frequency)) {
            return rate.getMonthlyFactor();
        }
        throw new BusinessRuleException("Unsupported premium frequency: " + frequency);
    }

    public int resolveFrequencyMonths(String frequency) {
        if ("ANNUAL".equalsIgnoreCase(frequency)) return 12;
        if ("HALF_YEARLY".equalsIgnoreCase(frequency)) return 6;
        if ("QUARTERLY".equalsIgnoreCase(frequency)) return 3;
        if ("MONTHLY".equalsIgnoreCase(frequency)) return 1;
        throw new BusinessRuleException("Unsupported premium frequency: " + frequency);
    }

    private void validateQuoteInputs(Product product, int entryAge, BigDecimal sumAssured,
            int termYears, int pptYears, String frequency) {
        if (entryAge < product.getMinEntryAge() || entryAge > product.getMaxEntryAge()) {
            throw new BusinessRuleException("Entry age " + entryAge + " is outside product bounds ("
                    + product.getMinEntryAge() + " to " + product.getMaxEntryAge() + ").");
        }
        if (termYears < product.getMinTermYears() || termYears > product.getMaxTermYears()) {
            throw new BusinessRuleException("Policy term " + termYears + " years is outside product bounds ("
                    + product.getMinTermYears() + " to " + product.getMaxTermYears() + ").");
        }
        if (pptYears <= 0 || pptYears > termYears) {
            throw new BusinessRuleException("Premium-paying term (" + pptYears + ") must be between 1 and policy term (" + termYears + ").");
        }
        if (sumAssured == null || sumAssured.compareTo(product.getMinSumAssured()) < 0
                || sumAssured.compareTo(product.getMaxSumAssured()) > 0) {
            throw new BusinessRuleException("Sum Assured must be between "
                    + MoneyUtil.formatInr(product.getMinSumAssured()) + " and " + MoneyUtil.formatInr(product.getMaxSumAssured()) + ".");
        }
        resolveFrequencyMonths(frequency);
    }
}
