package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class MaturityCase implements Serializable {
    private static final long serialVersionUID = 1L;
    private long maturityId;
    private String maturityRefNo;
    private long policyId;
    private String policyNo;
    private String customerName;
    private LocalDate maturityDate;
    private boolean dischargeDocReceived;
    private boolean identityVerified;
    private BigDecimal sumAssured;
    private BigDecimal vestedBonus;
    private BigDecimal terminalBonus;
    private BigDecimal grossBenefit;
    private BigDecimal deductions;
    private BigDecimal netBenefit;
    private String status;
    private String processedBy;
    private String approvedBy;
    private String settledTxnNo;
    private long branchId;

    public String getFormattedMaturityDate() { return DateUtil.formatDisplay(maturityDate); }
    public String getFormattedSumAssured() { return MoneyUtil.formatInr(sumAssured); }
    public String getFormattedVestedBonus() { return MoneyUtil.formatInr(vestedBonus); }
    public String getFormattedTerminalBonus() { return MoneyUtil.formatInr(terminalBonus); }
    public String getFormattedGrossBenefit() { return MoneyUtil.formatInr(grossBenefit); }
    public String getFormattedDeductions() { return MoneyUtil.formatInr(deductions); }
    public String getFormattedNetBenefit() { return MoneyUtil.formatInr(netBenefit); }

    public long getMaturityId() { return maturityId; }
    public void setMaturityId(long maturityId) { this.maturityId = maturityId; }
    public String getMaturityRefNo() { return maturityRefNo; }
    public void setMaturityRefNo(String maturityRefNo) { this.maturityRefNo = maturityRefNo; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public LocalDate getMaturityDate() { return maturityDate; }
    public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }
    public boolean isDischargeDocReceived() { return dischargeDocReceived; }
    public void setDischargeDocReceived(boolean dischargeDocReceived) { this.dischargeDocReceived = dischargeDocReceived; }
    public boolean isIdentityVerified() { return identityVerified; }
    public void setIdentityVerified(boolean identityVerified) { this.identityVerified = identityVerified; }
    public BigDecimal getSumAssured() { return sumAssured; }
    public void setSumAssured(BigDecimal sumAssured) { this.sumAssured = sumAssured; }
    public BigDecimal getVestedBonus() { return vestedBonus; }
    public void setVestedBonus(BigDecimal vestedBonus) { this.vestedBonus = vestedBonus; }
    public BigDecimal getTerminalBonus() { return terminalBonus; }
    public void setTerminalBonus(BigDecimal terminalBonus) { this.terminalBonus = terminalBonus; }
    public BigDecimal getGrossBenefit() { return grossBenefit; }
    public void setGrossBenefit(BigDecimal grossBenefit) { this.grossBenefit = grossBenefit; }
    public BigDecimal getDeductions() { return deductions; }
    public void setDeductions(BigDecimal deductions) { this.deductions = deductions; }
    public BigDecimal getNetBenefit() { return netBenefit; }
    public void setNetBenefit(BigDecimal netBenefit) { this.netBenefit = netBenefit; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getProcessedBy() { return processedBy; }
    public void setProcessedBy(String processedBy) { this.processedBy = processedBy; }
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public String getSettledTxnNo() { return settledTxnNo; }
    public void setSettledTxnNo(String settledTxnNo) { this.settledTxnNo = settledTxnNo; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
}
