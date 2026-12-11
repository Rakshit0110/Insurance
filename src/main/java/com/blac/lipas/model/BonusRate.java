package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class BonusRate implements Serializable {
    private static final long serialVersionUID = 1L;
    private long bonusRateId;
    private long productId;
    private String productCode;
    private String productName;
    private String financialYear;
    private BigDecimal ratePerThousand;
    private BigDecimal terminalBonusPct;
    private LocalDate effectiveFrom;
    private boolean active;

    public String getFormattedEffectiveFrom() { return DateUtil.formatDisplay(effectiveFrom); }
    public long getBonusRateId() { return bonusRateId; }
    public void setBonusRateId(long bonusRateId) { this.bonusRateId = bonusRateId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getFinancialYear() { return financialYear; }
    public void setFinancialYear(String financialYear) { this.financialYear = financialYear; }
    public BigDecimal getRatePerThousand() { return ratePerThousand; }
    public void setRatePerThousand(BigDecimal ratePerThousand) { this.ratePerThousand = ratePerThousand; }
    public BigDecimal getTerminalBonusPct() { return terminalBonusPct; }
    public void setTerminalBonusPct(BigDecimal terminalBonusPct) { this.terminalBonusPct = terminalBonusPct; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
