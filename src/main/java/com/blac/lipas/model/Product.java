package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private long productId;
    private String productCode;
    private String productName;
    private String planType;
    private int minEntryAge;
    private int maxEntryAge;
    private int minTermYears;
    private int maxTermYears;
    private BigDecimal minSumAssured;
    private BigDecimal maxSumAssured;
    private boolean partialPaymentAllowed;
    private BigDecimal taxLevyPct;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private boolean active;

    public String getFormattedMinSa() { return MoneyUtil.formatInr(minSumAssured); }
    public String getFormattedMaxSa() { return MoneyUtil.formatInr(maxSumAssured); }
    public String getFormattedEffectiveFrom() { return DateUtil.formatDisplay(effectiveFrom); }

    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }
    public int getMinEntryAge() { return minEntryAge; }
    public void setMinEntryAge(int minEntryAge) { this.minEntryAge = minEntryAge; }
    public int getMaxEntryAge() { return maxEntryAge; }
    public void setMaxEntryAge(int maxEntryAge) { this.maxEntryAge = maxEntryAge; }
    public int getMinTermYears() { return minTermYears; }
    public void setMinTermYears(int minTermYears) { this.minTermYears = minTermYears; }
    public int getMaxTermYears() { return maxTermYears; }
    public void setMaxTermYears(int maxTermYears) { this.maxTermYears = maxTermYears; }
    public BigDecimal getMinSumAssured() { return minSumAssured; }
    public void setMinSumAssured(BigDecimal minSumAssured) { this.minSumAssured = minSumAssured; }
    public BigDecimal getMaxSumAssured() { return maxSumAssured; }
    public void setMaxSumAssured(BigDecimal maxSumAssured) { this.maxSumAssured = maxSumAssured; }
    public boolean isPartialPaymentAllowed() { return partialPaymentAllowed; }
    public void setPartialPaymentAllowed(boolean partialPaymentAllowed) { this.partialPaymentAllowed = partialPaymentAllowed; }
    public BigDecimal getTaxLevyPct() { return taxLevyPct; }
    public void setTaxLevyPct(BigDecimal taxLevyPct) { this.taxLevyPct = taxLevyPct; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public LocalDate getEffectiveTo() { return effectiveTo; }
    public void setEffectiveTo(LocalDate effectiveTo) { this.effectiveTo = effectiveTo; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
