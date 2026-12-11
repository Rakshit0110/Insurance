package com.blac.lipas.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class PolicyStatusHistory implements Serializable {
    private static final long serialVersionUID = 1L;
    private long statusHistId;
    private long policyId;
    private String oldStatus;
    private String newStatus;
    private String changeReason;
    private String refTxnNo;
    private String changedBy;
    private long branchId;
    private Timestamp changedAt;

    public long getStatusHistId() { return statusHistId; }
    public void setStatusHistId(long statusHistId) { this.statusHistId = statusHistId; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public String getOldStatus() { return oldStatus; }
    public void setOldStatus(String oldStatus) { this.oldStatus = oldStatus; }
    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }
    public String getChangeReason() { return changeReason; }
    public void setChangeReason(String changeReason) { this.changeReason = changeReason; }
    public String getRefTxnNo() { return refTxnNo; }
    public void setRefTxnNo(String refTxnNo) { this.refTxnNo = refTxnNo; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
    public Timestamp getChangedAt() { return changedAt; }
    public void setChangedAt(Timestamp changedAt) { this.changedAt = changedAt; }
}
