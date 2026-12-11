package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class SurrenderRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private long surrenderId;
    private String surrenderRefNo;
    private long policyId;
    private String policyNo;
    private String customerName;
    private LocalDate requestDate;
    private String reason;
    private boolean eligible;
    private String ineligibleReason;
    private String status;
    private String requestedBy;
    private String approvedBy;
    private String settledTxnNo;
    private long branchId;

    // Attached calculation fields for convenience
    private SurrenderCalculation calculation;

    public String getFormattedRequestDate() { return DateUtil.formatDisplay(requestDate); }
    public long getSurrenderId() { return surrenderId; }
    public void setSurrenderId(long surrenderId) { this.surrenderId = surrenderId; }
    public String getSurrenderRefNo() { return surrenderRefNo; }
    public void setSurrenderRefNo(String surrenderRefNo) { this.surrenderRefNo = surrenderRefNo; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
    public String getIneligibleReason() { return ineligibleReason; }
    public void setIneligibleReason(String ineligibleReason) { this.ineligibleReason = ineligibleReason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public String getSettledTxnNo() { return settledTxnNo; }
    public void setSettledTxnNo(String settledTxnNo) { this.settledTxnNo = settledTxnNo; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
    public SurrenderCalculation getCalculation() { return calculation; }
    public void setCalculation(SurrenderCalculation calculation) { this.calculation = calculation; }
}
