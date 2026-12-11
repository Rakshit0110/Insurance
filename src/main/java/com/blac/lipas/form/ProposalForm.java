package com.blac.lipas.form;

import org.apache.struts.action.ActionForm;

public class ProposalForm extends ActionForm {
    private static final long serialVersionUID = 1L;
    private long proposalId;
    private String proposalNo;
    private long proposerCustomerId;
    private String customerNo;
    private String customerName;
    private long agentId;
    private long productId = 1L;
    private String sumAssured = "1000000";
    private String policyTermYears = "20";
    private String pptYears = "15";
    private String premiumFrequency = "ANNUAL";
    private String occupationDecl;
    private String declaredIncome;
    private String existingInsurance;
    private String status;
    private int page = 1;

    // Life Assured
    private String laFullName;
    private String laDateOfBirth;
    private String laGender = "MALE";
    private String laRelationProposer = "SELF";
    private String laOccupation;
    private boolean laSmoker;
    private String laHeightCm;
    private String laWeightKg;

    // Health
    private boolean goodHealth = true;
    private boolean hospitalized5y;
    private boolean chronicAilment;
    private String familyHistoryNote;
    private String healthRemarks;

    // Nominee
    private String nomineeName;
    private String relationship = "SPOUSE";
    private String nomineeDob;
    private String sharePct = "100";
    private String appointeeName;
    private String appointeeRel;

    // Underwriting Decision
    private String decisionType;
    private String loadingPct = "0";
    private String decisionReason;

    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
    public String getProposalNo() { return proposalNo; }
    public void setProposalNo(String proposalNo) { this.proposalNo = proposalNo; }
    public long getProposerCustomerId() { return proposerCustomerId; }
    public void setProposerCustomerId(long proposerCustomerId) { this.proposerCustomerId = proposerCustomerId; }
    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public long getAgentId() { return agentId; }
    public void setAgentId(long agentId) { this.agentId = agentId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getSumAssured() { return sumAssured; }
    public void setSumAssured(String sumAssured) { this.sumAssured = sumAssured; }
    public String getPolicyTermYears() { return policyTermYears; }
    public void setPolicyTermYears(String policyTermYears) { this.policyTermYears = policyTermYears; }
    public String getPptYears() { return pptYears; }
    public void setPptYears(String pptYears) { this.pptYears = pptYears; }
    public String getPremiumFrequency() { return premiumFrequency; }
    public void setPremiumFrequency(String premiumFrequency) { this.premiumFrequency = premiumFrequency; }
    public String getOccupationDecl() { return occupationDecl; }
    public void setOccupationDecl(String occupationDecl) { this.occupationDecl = occupationDecl; }
    public String getDeclaredIncome() { return declaredIncome; }
    public void setDeclaredIncome(String declaredIncome) { this.declaredIncome = declaredIncome; }
    public String getExistingInsurance() { return existingInsurance; }
    public void setExistingInsurance(String existingInsurance) { this.existingInsurance = existingInsurance; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public String getLaFullName() { return laFullName; }
    public void setLaFullName(String laFullName) { this.laFullName = laFullName; }
    public String getLaDateOfBirth() { return laDateOfBirth; }
    public void setLaDateOfBirth(String laDateOfBirth) { this.laDateOfBirth = laDateOfBirth; }
    public String getLaGender() { return laGender; }
    public void setLaGender(String laGender) { this.laGender = laGender; }
    public String getLaRelationProposer() { return laRelationProposer; }
    public void setLaRelationProposer(String laRelationProposer) { this.laRelationProposer = laRelationProposer; }
    public String getLaOccupation() { return laOccupation; }
    public void setLaOccupation(String laOccupation) { this.laOccupation = laOccupation; }
    public boolean isLaSmoker() { return laSmoker; }
    public void setLaSmoker(boolean laSmoker) { this.laSmoker = laSmoker; }
    public String getLaHeightCm() { return laHeightCm; }
    public void setLaHeightCm(String laHeightCm) { this.laHeightCm = laHeightCm; }
    public String getLaWeightKg() { return laWeightKg; }
    public void setLaWeightKg(String laWeightKg) { this.laWeightKg = laWeightKg; }
    public boolean isGoodHealth() { return goodHealth; }
    public void setGoodHealth(boolean goodHealth) { this.goodHealth = goodHealth; }
    public boolean isHospitalized5y() { return hospitalized5y; }
    public void setHospitalized5y(boolean hospitalized5y) { this.hospitalized5y = hospitalized5y; }
    public boolean isChronicAilment() { return chronicAilment; }
    public void setChronicAilment(boolean chronicAilment) { this.chronicAilment = chronicAilment; }
    public String getFamilyHistoryNote() { return familyHistoryNote; }
    public void setFamilyHistoryNote(String familyHistoryNote) { this.familyHistoryNote = familyHistoryNote; }
    public String getHealthRemarks() { return healthRemarks; }
    public void setHealthRemarks(String healthRemarks) { this.healthRemarks = healthRemarks; }
    public String getNomineeName() { return nomineeName; }
    public void setNomineeName(String nomineeName) { this.nomineeName = nomineeName; }
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    public String getNomineeDob() { return nomineeDob; }
    public void setNomineeDob(String nomineeDob) { this.nomineeDob = nomineeDob; }
    public String getSharePct() { return sharePct; }
    public void setSharePct(String sharePct) { this.sharePct = sharePct; }
    public String getAppointeeName() { return appointeeName; }
    public void setAppointeeName(String appointeeName) { this.appointeeName = appointeeName; }
    public String getAppointeeRel() { return appointeeRel; }
    public void setAppointeeRel(String appointeeRel) { this.appointeeRel = appointeeRel; }
    public String getDecisionType() { return decisionType; }
    public void setDecisionType(String decisionType) { this.decisionType = decisionType; }
    public String getLoadingPct() { return loadingPct; }
    public void setLoadingPct(String loadingPct) { this.loadingPct = loadingPct; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
}
