package com.blac.lipas.model;

import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class PolicyBonus implements Serializable {
    private static final long serialVersionUID = 1L;
    private long policyBonusId;
    private long policyId;
    private String policyNo;
    private long declarationId;
    private String financialYear;
    private BigDecimal sumAssuredBasis;
    private BigDecimal ratePerThousand;
    private BigDecimal bonusAmount;
    private String vestedStatus;
    private String allocatedBy;
    private Timestamp allocatedAt;

    public String getFormattedSumAssuredBasis() { return MoneyUtil.formatInr(sumAssuredBasis); }
    public String getFormattedBonusAmount() { return MoneyUtil.formatInr(bonusAmount); }

    public long getPolicyBonusId() { return policyBonusId; }
    public void setPolicyBonusId(long policyBonusId) { this.policyBonusId = policyBonusId; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public long getDeclarationId() { return declarationId; }
    public void setDeclarationId(long declarationId) { this.declarationId = declarationId; }
    public String getFinancialYear() { return financialYear; }
    public void setFinancialYear(String financialYear) { this.financialYear = financialYear; }
    public BigDecimal getSumAssuredBasis() { return sumAssuredBasis; }
    public void setSumAssuredBasis(BigDecimal sumAssuredBasis) { this.sumAssuredBasis = sumAssuredBasis; }
    public BigDecimal getRatePerThousand() { return ratePerThousand; }
    public void setRatePerThousand(BigDecimal ratePerThousand) { this.ratePerThousand = ratePerThousand; }
    public BigDecimal getBonusAmount() { return bonusAmount; }
    public void setBonusAmount(BigDecimal bonusAmount) { this.bonusAmount = bonusAmount; }
    public String getVestedStatus() { return vestedStatus; }
    public void setVestedStatus(String vestedStatus) { this.vestedStatus = vestedStatus; }
    public String getAllocatedBy() { return allocatedBy; }
    public void setAllocatedBy(String allocatedBy) { this.allocatedBy = allocatedBy; }
    public Timestamp getAllocatedAt() { return allocatedAt; }
    public void setAllocatedAt(Timestamp allocatedAt) { this.allocatedAt = allocatedAt; }
}
