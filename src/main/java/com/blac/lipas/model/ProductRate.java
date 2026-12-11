package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ProductRate implements Serializable {
    private static final long serialVersionUID = 1L;
    private long rateId;
    private long productId;
    private String productCode;
    private int minAge;
    private int maxAge;
    private int minTerm;
    private int maxTerm;
    private BigDecimal minSa;
    private BigDecimal maxSa;
    private BigDecimal ratePerThousand;
    private BigDecimal halfYearlyFactor;
    private BigDecimal quarterlyFactor;
    private BigDecimal monthlyFactor;
    private String rateVersion;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private boolean active;

    public String getFormattedEffectiveFrom() { return DateUtil.formatDisplay(effectiveFrom); }
    public long getRateId() { return rateId; }
    public void setRateId(long rateId) { this.rateId = rateId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public int getMinAge() { return minAge; }
    public void setMinAge(int minAge) { this.minAge = minAge; }
    public int getMaxAge() { return maxAge; }
    public void setMaxAge(int maxAge) { this.maxAge = maxAge; }
    public int getMinTerm() { return minTerm; }
    public void setMinTerm(int minTerm) { this.minTerm = minTerm; }
    public int getMaxTerm() { return maxTerm; }
    public void setMaxTerm(int maxTerm) { this.maxTerm = maxTerm; }
    public BigDecimal getMinSa() { return minSa; }
    public void setMinSa(BigDecimal minSa) { this.minSa = minSa; }
    public BigDecimal getMaxSa() { return maxSa; }
    public void setMaxSa(BigDecimal maxSa) { this.maxSa = maxSa; }
    public BigDecimal getRatePerThousand() { return ratePerThousand; }
    public void setRatePerThousand(BigDecimal ratePerThousand) { this.ratePerThousand = ratePerThousand; }
    public BigDecimal getHalfYearlyFactor() { return halfYearlyFactor; }
    public void setHalfYearlyFactor(BigDecimal halfYearlyFactor) { this.halfYearlyFactor = halfYearlyFactor; }
    public BigDecimal getQuarterlyFactor() { return quarterlyFactor; }
    public void setQuarterlyFactor(BigDecimal quarterlyFactor) { this.quarterlyFactor = quarterlyFactor; }
    public BigDecimal getMonthlyFactor() { return monthlyFactor; }
    public void setMonthlyFactor(BigDecimal monthlyFactor) { this.monthlyFactor = monthlyFactor; }
    public String getRateVersion() { return rateVersion; }
    public void setRateVersion(String rateVersion) { this.rateVersion = rateVersion; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public LocalDate getEffectiveTo() { return effectiveTo; }
    public void setEffectiveTo(LocalDate effectiveTo) { this.effectiveTo = effectiveTo; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
