package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class DeathClaim implements Serializable {
    private static final long serialVersionUID = 1L;
    private long claimId;
    private String claimNo;
    private long policyId;
    private String policyNo;
    private String customerName;
    private LocalDate intimationDate;
    private LocalDate dateOfDeath;
    private String causeOfDeath;
    private String claimantName;
    private String claimantRelation;
    private String claimantContact;
    private BigDecimal provisionalBenefit;
    private BigDecimal deductions;
    private BigDecimal approvedBenefit;
    private String formulaVersion;
    private boolean contestabilityFlag;
    private boolean exclusionFlag;
    private String status;
    private String registeredBy;
    private long branchId;

    public String getFormattedIntimationDate() { return DateUtil.formatDisplay(intimationDate); }
    public String getFormattedDateOfDeath() { return DateUtil.formatDisplay(dateOfDeath); }
    public String getFormattedProvisionalBenefit() { return MoneyUtil.formatInr(provisionalBenefit); }
    public String getFormattedDeductions() { return MoneyUtil.formatInr(deductions); }
    public String getFormattedApprovedBenefit() { return MoneyUtil.formatInr(approvedBenefit); }

    public long getClaimId() { return claimId; }
    public void setClaimId(long claimId) { this.claimId = claimId; }
    public String getClaimNo() { return claimNo; }
    public void setClaimNo(String claimNo) { this.claimNo = claimNo; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public LocalDate getIntimationDate() { return intimationDate; }
    public void setIntimationDate(LocalDate intimationDate) { this.intimationDate = intimationDate; }
    public LocalDate getDateOfDeath() { return dateOfDeath; }
    public void setDateOfDeath(LocalDate dateOfDeath) { this.dateOfDeath = dateOfDeath; }
    public String getCauseOfDeath() { return causeOfDeath; }
    public void setCauseOfDeath(String causeOfDeath) { this.causeOfDeath = causeOfDeath; }
    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }
    public String getClaimantRelation() { return claimantRelation; }
    public void setClaimantRelation(String claimantRelation) { this.claimantRelation = claimantRelation; }
    public String getClaimantContact() { return claimantContact; }
    public void setClaimantContact(String claimantContact) { this.claimantContact = claimantContact; }
    public BigDecimal getProvisionalBenefit() { return provisionalBenefit; }
    public void setProvisionalBenefit(BigDecimal provisionalBenefit) { this.provisionalBenefit = provisionalBenefit; }
    public BigDecimal getDeductions() { return deductions; }
    public void setDeductions(BigDecimal deductions) { this.deductions = deductions; }
    public BigDecimal getApprovedBenefit() { return approvedBenefit; }
    public void setApprovedBenefit(BigDecimal approvedBenefit) { this.approvedBenefit = approvedBenefit; }
    public String getFormulaVersion() { return formulaVersion; }
    public void setFormulaVersion(String formulaVersion) { this.formulaVersion = formulaVersion; }
    public boolean isContestabilityFlag() { return contestabilityFlag; }
    public void setContestabilityFlag(boolean contestabilityFlag) { this.contestabilityFlag = contestabilityFlag; }
    public boolean isExclusionFlag() { return exclusionFlag; }
    public void setExclusionFlag(boolean exclusionFlag) { this.exclusionFlag = exclusionFlag; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRegisteredBy() { return registeredBy; }
    public void setRegisteredBy(String registeredBy) { this.registeredBy = registeredBy; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
}
