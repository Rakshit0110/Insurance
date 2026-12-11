package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Policy implements Serializable {
    private static final long serialVersionUID = 1L;
    private long policyId;
    private String policyNo;
    private long proposalId;
    private String proposalNo;
    private long customerId;
    private String customerNo;
    private String customerName;
    private long branchId;
    private String branchCode;
    private String branchName;
    private Long agentId;
    private String agentCode;
    private long productId;
    private String productCode;
    private String productName;
    private BigDecimal sumAssured;
    private int policyTermYears;
    private int pptYears;
    private String premiumFrequency;
    private int entryAge;
    private String rateVersion;
    private BigDecimal ratePerThousand;
    private BigDecimal basePremium;
    private BigDecimal loadingAmount;
    private BigDecimal taxAmount;
    private BigDecimal modalPremium;
    private LocalDate commencementDate;
    private LocalDate maturityDate;
    private LocalDate nextDueDate;
    private LocalDate paidUpToDate;
    private BigDecimal outstandingLoan;
    private String status;
    private LocalDate lapseDate;
    private String lapseReason;
    private String issuedBy;

    public String getFormattedSumAssured() { return MoneyUtil.formatInr(sumAssured); }
    public String getFormattedModalPremium() { return MoneyUtil.formatInr(modalPremium); }
    public String getFormattedBasePremium() { return MoneyUtil.formatInr(basePremium); }
    public String getFormattedLoadingAmount() { return MoneyUtil.formatInr(loadingAmount); }
    public String getFormattedTaxAmount() { return MoneyUtil.formatInr(taxAmount); }
    public String getFormattedOutstandingLoan() { return MoneyUtil.formatInr(outstandingLoan); }
    public String getFormattedCommencementDate() { return DateUtil.formatDisplay(commencementDate); }
    public String getFormattedMaturityDate() { return DateUtil.formatDisplay(maturityDate); }
    public String getFormattedNextDueDate() { return DateUtil.formatDisplay(nextDueDate); }
    public String getFormattedPaidUpToDate() { return DateUtil.formatDisplay(paidUpToDate); }
    public String getFormattedLapseDate() { return DateUtil.formatDisplay(lapseDate); }

    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
    public String getProposalNo() { return proposalNo; }
    public void setProposalNo(String proposalNo) { this.proposalNo = proposalNo; }
    public long getCustomerId() { return customerId; }
    public void setCustomerId(long customerId) { this.customerId = customerId; }
    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
    public String getBranchCode() { return branchCode; }
    public void setBranchCode(String branchCode) { this.branchCode = branchCode; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public Long getAgentId() { return agentId; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }
    public String getAgentCode() { return agentCode; }
    public void setAgentCode(String agentCode) { this.agentCode = agentCode; }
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
    public String getRateVersion() { return rateVersion; }
    public void setRateVersion(String rateVersion) { this.rateVersion = rateVersion; }
    public BigDecimal getRatePerThousand() { return ratePerThousand; }
    public void setRatePerThousand(BigDecimal ratePerThousand) { this.ratePerThousand = ratePerThousand; }
    public BigDecimal getBasePremium() { return basePremium; }
    public void setBasePremium(BigDecimal basePremium) { this.basePremium = basePremium; }
    public BigDecimal getLoadingAmount() { return loadingAmount; }
    public void setLoadingAmount(BigDecimal loadingAmount) { this.loadingAmount = loadingAmount; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public BigDecimal getModalPremium() { return modalPremium; }
    public void setModalPremium(BigDecimal modalPremium) { this.modalPremium = modalPremium; }
    public LocalDate getCommencementDate() { return commencementDate; }
    public void setCommencementDate(LocalDate commencementDate) { this.commencementDate = commencementDate; }
    public LocalDate getMaturityDate() { return maturityDate; }
    public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }
    public LocalDate getNextDueDate() { return nextDueDate; }
    public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; }
    public LocalDate getPaidUpToDate() { return paidUpToDate; }
    public void setPaidUpToDate(LocalDate paidUpToDate) { this.paidUpToDate = paidUpToDate; }
    public BigDecimal getOutstandingLoan() { return outstandingLoan; }
    public void setOutstandingLoan(BigDecimal outstandingLoan) { this.outstandingLoan = outstandingLoan; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getLapseDate() { return lapseDate; }
    public void setLapseDate(LocalDate lapseDate) { this.lapseDate = lapseDate; }
    public String getLapseReason() { return lapseReason; }
    public void setLapseReason(String lapseReason) { this.lapseReason = lapseReason; }
    public String getIssuedBy() { return issuedBy; }
    public void setIssuedBy(String issuedBy) { this.issuedBy = issuedBy; }
}
