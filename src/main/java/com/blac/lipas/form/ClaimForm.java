package com.blac.lipas.form;

import org.apache.struts.action.ActionForm;

public class ClaimForm extends ActionForm {
    private static final long serialVersionUID = 1L;
    private long claimId;
    private String claimNo;
    private String policyNo;
    private String statusFilter;
    private String dateOfDeath;
    private String causeOfDeath;
    private String claimantName;
    private String claimantRelation = "SPOUSE";
    private String claimantContact;

    // Assessment / Decision / Settlement
    private String provisionalBenefit;
    private String deductions = "0";
    private boolean contestabilityFlag;
    private boolean exclusionFlag;
    private String decisionType;
    private String approvedBenefit;
    private String reason;
    private String paymentMode = "CHEQUE";
    private String instrumentRef;

    public long getClaimId() { return claimId; }
    public void setClaimId(long claimId) { this.claimId = claimId; }
    public String getClaimNo() { return claimNo; }
    public void setClaimNo(String claimNo) { this.claimNo = claimNo; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public String getStatusFilter() { return statusFilter; }
    public void setStatusFilter(String statusFilter) { this.statusFilter = statusFilter; }
    public String getDateOfDeath() { return dateOfDeath; }
    public void setDateOfDeath(String dateOfDeath) { this.dateOfDeath = dateOfDeath; }
    public String getCauseOfDeath() { return causeOfDeath; }
    public void setCauseOfDeath(String causeOfDeath) { this.causeOfDeath = causeOfDeath; }
    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }
    public String getClaimantRelation() { return claimantRelation; }
    public void setClaimantRelation(String claimantRelation) { this.claimantRelation = claimantRelation; }
    public String getClaimantContact() { return claimantContact; }
    public void setClaimantContact(String claimantContact) { this.claimantContact = claimantContact; }
    public String getProvisionalBenefit() { return provisionalBenefit; }
    public void setProvisionalBenefit(String provisionalBenefit) { this.provisionalBenefit = provisionalBenefit; }
    public String getDeductions() { return deductions; }
    public void setDeductions(String deductions) { this.deductions = deductions; }
    public boolean isContestabilityFlag() { return contestabilityFlag; }
    public void setContestabilityFlag(boolean contestabilityFlag) { this.contestabilityFlag = contestabilityFlag; }
    public boolean isExclusionFlag() { return exclusionFlag; }
    public void setExclusionFlag(boolean exclusionFlag) { this.exclusionFlag = exclusionFlag; }
    public String getDecisionType() { return decisionType; }
    public void setDecisionType(String decisionType) { this.decisionType = decisionType; }
    public String getApprovedBenefit() { return approvedBenefit; }
    public void setApprovedBenefit(String approvedBenefit) { this.approvedBenefit = approvedBenefit; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getInstrumentRef() { return instrumentRef; }
    public void setInstrumentRef(String instrumentRef) { this.instrumentRef = instrumentRef; }
}
