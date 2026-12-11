package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PremiumQuoteResult implements Serializable {
    private static final long serialVersionUID = 1L;
    private String productCode;
    private String productName;
    private int entryAge;
    private BigDecimal sumAssured;
    private int policyTermYears;
    private int pptYears;
    private String premiumFrequency;
    private String rateVersion;
    private BigDecimal ratePerThousand;
    private BigDecimal modalFactor;
    private BigDecimal annualBasePremium;
    private BigDecimal modalBasePremium;
    private BigDecimal loadingPct;
    private BigDecimal loadingAmount;
    private BigDecimal taxPct;
    private BigDecimal taxAmount;
    private BigDecimal totalModalPremium;
    private LocalDate calculationDate;

    public String getFormattedSumAssured() { return MoneyUtil.formatInr(sumAssured); }
    public String getFormattedAnnualBasePremium() { return MoneyUtil.formatInr(annualBasePremium); }
    public String getFormattedModalBasePremium() { return MoneyUtil.formatInr(modalBasePremium); }
    public String getFormattedLoadingAmount() { return MoneyUtil.formatInr(loadingAmount); }
    public String getFormattedTaxAmount() { return MoneyUtil.formatInr(taxAmount); }
    public String getFormattedTotalModalPremium() { return MoneyUtil.formatInr(totalModalPremium); }
    public String getFormattedCalculationDate() { return DateUtil.formatDisplay(calculationDate); }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public int getEntryAge() { return entryAge; }
    public void setEntryAge(int entryAge) { this.entryAge = entryAge; }
    public BigDecimal getSumAssured() { return sumAssured; }
    public void setSumAssured(BigDecimal sumAssured) { this.sumAssured = sumAssured; }
    public int getPolicyTermYears() { return policyTermYears; }
    public void setPolicyTermYears(int policyTermYears) { this.policyTermYears = policyTermYears; }
    public int getPptYears() { return pptYears; }
    public void setPptYears(int pptYears) { this.pptYears = pptYears; }
    public String getPremiumFrequency() { return premiumFrequency; }
    public void setPremiumFrequency(String premiumFrequency) { this.premiumFrequency = premiumFrequency; }
    public String getRateVersion() { return rateVersion; }
    public void setRateVersion(String rateVersion) { this.rateVersion = rateVersion; }
    public BigDecimal getRatePerThousand() { return ratePerThousand; }
    public void setRatePerThousand(BigDecimal ratePerThousand) { this.ratePerThousand = ratePerThousand; }
    public BigDecimal getModalFactor() { return modalFactor; }
    public void setModalFactor(BigDecimal modalFactor) { this.modalFactor = modalFactor; }
    public BigDecimal getAnnualBasePremium() { return annualBasePremium; }
    public void setAnnualBasePremium(BigDecimal annualBasePremium) { this.annualBasePremium = annualBasePremium; }
    public BigDecimal getModalBasePremium() { return modalBasePremium; }
    public void setModalBasePremium(BigDecimal modalBasePremium) { this.modalBasePremium = modalBasePremium; }
    public BigDecimal getLoadingPct() { return loadingPct; }
    public void setLoadingPct(BigDecimal loadingPct) { this.loadingPct = loadingPct; }
    public BigDecimal getLoadingAmount() { return loadingAmount; }
    public void setLoadingAmount(BigDecimal loadingAmount) { this.loadingAmount = loadingAmount; }
    public BigDecimal getTaxPct() { return taxPct; }
    public void setTaxPct(BigDecimal taxPct) { this.taxPct = taxPct; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public BigDecimal getTotalModalPremium() { return totalModalPremium; }
    public void setTotalModalPremium(BigDecimal totalModalPremium) { this.totalModalPremium = totalModalPremium; }
    public LocalDate getCalculationDate() { return calculationDate; }
    public void setCalculationDate(LocalDate calculationDate) { this.calculationDate = calculationDate; }
}
