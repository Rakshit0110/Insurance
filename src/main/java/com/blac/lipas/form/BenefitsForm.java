package com.blac.lipas.form;

import org.apache.struts.action.ActionForm;

public class BenefitsForm extends ActionForm {
    private static final long serialVersionUID = 1L;
    private String policyNo;
    private long policyId;

    // Bonus
    private long productId = 1L;
    private String financialYear;
    private String ratePerThousand;
    private String terminalBonusPct = "0";
    private String effectiveFrom;
    private long bonusRateId;

    // Surrender
    private long surrenderId;
    private String surrenderReason;

    // Maturity
    private long maturityId;
    private boolean dischargeDocReceived;
    private boolean identityVerified;
    private String extraDeductions = "0";

    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getFinancialYear() { return financialYear; }
    public void setFinancialYear(String financialYear) { this.financialYear = financialYear; }
    public String getRatePerThousand() { return ratePerThousand; }
    public void setRatePerThousand(String ratePerThousand) { this.ratePerThousand = ratePerThousand; }
    public String getTerminalBonusPct() { return terminalBonusPct; }
    public void setTerminalBonusPct(String terminalBonusPct) { this.terminalBonusPct = terminalBonusPct; }
    public String getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(String effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public long getBonusRateId() { return bonusRateId; }
    public void setBonusRateId(long bonusRateId) { this.bonusRateId = bonusRateId; }
    public long getSurrenderId() { return surrenderId; }
    public void setSurrenderId(long surrenderId) { this.surrenderId = surrenderId; }
    public String getSurrenderReason() { return surrenderReason; }
    public void setSurrenderReason(String surrenderReason) { this.surrenderReason = surrenderReason; }
    public long getMaturityId() { return maturityId; }
    public void setMaturityId(long maturityId) { this.maturityId = maturityId; }
    public boolean isDischargeDocReceived() { return dischargeDocReceived; }
    public void setDischargeDocReceived(boolean dischargeDocReceived) { this.dischargeDocReceived = dischargeDocReceived; }
    public boolean isIdentityVerified() { return identityVerified; }
    public void setIdentityVerified(boolean identityVerified) { this.identityVerified = identityVerified; }
    public String getExtraDeductions() { return extraDeductions; }
    public void setExtraDeductions(String extraDeductions) { this.extraDeductions = extraDeductions; }
}
