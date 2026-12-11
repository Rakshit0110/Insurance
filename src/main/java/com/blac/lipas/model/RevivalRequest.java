package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RevivalRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private long revivalId;
    private String revivalRefNo;
    private long policyId;
    private String policyNo;
    private String customerName;
    private LocalDate requestDate;
    private int overdueInstallments;
    private BigDecimal overduePremiumAmt;
    private BigDecimal interestRatePct;
    private BigDecimal lateFeeInterest;
    private BigDecimal totalRevivalDue;
    private boolean healthDeclReceived;
    private boolean uwReviewRequired;
    private String status;
    private String requestedBy;
    private String approvedBy;
    private String approvalRemarks;
    private long branchId;

    public String getFormattedRequestDate() { return DateUtil.formatDisplay(requestDate); }
    public String getFormattedOverduePremiumAmt() { return MoneyUtil.formatInr(overduePremiumAmt); }
    public String getFormattedLateFeeInterest() { return MoneyUtil.formatInr(lateFeeInterest); }
    public String getFormattedTotalRevivalDue() { return MoneyUtil.formatInr(totalRevivalDue); }

    public long getRevivalId() { return revivalId; }
    public void setRevivalId(long revivalId) { this.revivalId = revivalId; }
    public String getRevivalRefNo() { return revivalRefNo; }
    public void setRevivalRefNo(String revivalRefNo) { this.revivalRefNo = revivalRefNo; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
    public int getOverdueInstallments() { return overdueInstallments; }
    public void setOverdueInstallments(int overdueInstallments) { this.overdueInstallments = overdueInstallments; }
    public BigDecimal getOverduePremiumAmt() { return overduePremiumAmt; }
    public void setOverduePremiumAmt(BigDecimal overduePremiumAmt) { this.overduePremiumAmt = overduePremiumAmt; }
    public BigDecimal getInterestRatePct() { return interestRatePct; }
    public void setInterestRatePct(BigDecimal interestRatePct) { this.interestRatePct = interestRatePct; }
    public BigDecimal getLateFeeInterest() { return lateFeeInterest; }
    public void setLateFeeInterest(BigDecimal lateFeeInterest) { this.lateFeeInterest = lateFeeInterest; }
    public BigDecimal getTotalRevivalDue() { return totalRevivalDue; }
    public void setTotalRevivalDue(BigDecimal totalRevivalDue) { this.totalRevivalDue = totalRevivalDue; }
    public boolean isHealthDeclReceived() { return healthDeclReceived; }
    public void setHealthDeclReceived(boolean healthDeclReceived) { this.healthDeclReceived = healthDeclReceived; }
    public boolean isUwReviewRequired() { return uwReviewRequired; }
    public void setUwReviewRequired(boolean uwReviewRequired) { this.uwReviewRequired = uwReviewRequired; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public String getApprovalRemarks() { return approvalRemarks; }
    public void setApprovalRemarks(String approvalRemarks) { this.approvalRemarks = approvalRemarks; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
}
