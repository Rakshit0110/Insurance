package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Proposal implements Serializable {
    private static final long serialVersionUID = 1L;
    private long proposalId;
    private String proposalNo;
    private long branchId;
    private String branchName;
    private Long agentId;
    private String agentCode;
    private String agentName;
    private long proposerCustomerId;
    private String customerNo;
    private String customerName;
    private long productId;
    private String productCode;
    private String productName;
    private BigDecimal sumAssured;
    private int policyTermYears;
    private int pptYears;
    private String premiumFrequency;
    private int entryAge;
    private BigDecimal baseAnnualPremium;
    private BigDecimal loadingPct;
    private BigDecimal modalPremium;
    private String occupationDecl;
    private BigDecimal declaredIncome;
    private String existingInsurance;
    private LocalDate proposalDate;
    private String status;
    private String enteredBy;
    private String decisionRemarks;

    public String getFormattedProposalDate() { return DateUtil.formatDisplay(proposalDate); }
    public String getFormattedSumAssured() { return MoneyUtil.formatInr(sumAssured); }
    public String getFormattedModalPremium() { return MoneyUtil.formatInr(modalPremium); }
    public String getFormattedBaseAnnualPremium() { return MoneyUtil.formatInr(baseAnnualPremium); }

    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
    public String getProposalNo() { return proposalNo; }
    public void setProposalNo(String proposalNo) { this.proposalNo = proposalNo; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public Long getAgentId() { return agentId; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }
    public String getAgentCode() { return agentCode; }
    public void setAgentCode(String agentCode) { this.agentCode = agentCode; }
    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }
    public long getProposerCustomerId() { return proposerCustomerId; }
    public void setProposerCustomerId(long proposerCustomerId) { this.proposerCustomerId = proposerCustomerId; }
    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public BigDecimal getSumAssured() { return sumAssured; }
    public void setSumAssured(BigDecimal sumAssured) { this.sumAssured = sumAssured; }
    public int getPolicyTermYears() { return policyTermYears; }
    public void setPolicyTermYears(int policyTermYears) { this.policyTermYears = policyTermYears; }
    public int getPptYears() { return pptYears; }
    public void setPptYears(int pptYears) { this.pptYears = pptYears; }
    public String getPremiumFrequency() { return premiumFrequency; }
    public void setPremiumFrequency(String premiumFrequency) { this.premiumFrequency = premiumFrequency; }
    public int getEntryAge() { return entryAge; }
    public void setEntryAge(int entryAge) { this.entryAge = entryAge; }
    public BigDecimal getBaseAnnualPremium() { return baseAnnualPremium; }
    public void setBaseAnnualPremium(BigDecimal baseAnnualPremium) { this.baseAnnualPremium = baseAnnualPremium; }
    public BigDecimal getLoadingPct() { return loadingPct; }
    public void setLoadingPct(BigDecimal loadingPct) { this.loadingPct = loadingPct; }
    public BigDecimal getModalPremium() { return modalPremium; }
    public void setModalPremium(BigDecimal modalPremium) { this.modalPremium = modalPremium; }
    public String getOccupationDecl() { return occupationDecl; }
    public void setOccupationDecl(String occupationDecl) { this.occupationDecl = occupationDecl; }
    public BigDecimal getDeclaredIncome() { return declaredIncome; }
    public void setDeclaredIncome(BigDecimal declaredIncome) { this.declaredIncome = declaredIncome; }
    public String getExistingInsurance() { return existingInsurance; }
    public void setExistingInsurance(String existingInsurance) { this.existingInsurance = existingInsurance; }
    public LocalDate getProposalDate() { return proposalDate; }
    public void setProposalDate(LocalDate proposalDate) { this.proposalDate = proposalDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getEnteredBy() { return enteredBy; }
    public void setEnteredBy(String enteredBy) { this.enteredBy = enteredBy; }
    public String getDecisionRemarks() { return decisionRemarks; }
    public void setDecisionRemarks(String decisionRemarks) { this.decisionRemarks = decisionRemarks; }
}
