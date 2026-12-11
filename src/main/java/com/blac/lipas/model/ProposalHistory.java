package com.blac.lipas.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class ProposalHistory implements Serializable {
    private static final long serialVersionUID = 1L;
    private long propHistId;
    private long proposalId;
    private String fromStatus;
    private String toStatus;
    private String actionNote;
    private String changedBy;
    private Timestamp changedAt;

    public long getPropHistId() { return propHistId; }
    public void setPropHistId(long propHistId) { this.propHistId = propHistId; }
    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
    public String getFromStatus() { return fromStatus; }
    public void setFromStatus(String fromStatus) { this.fromStatus = fromStatus; }
    public String getToStatus() { return toStatus; }
    public void setToStatus(String toStatus) { this.toStatus = toStatus; }
    public String getActionNote() { return actionNote; }
    public void setActionNote(String actionNote) { this.actionNote = actionNote; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
    public Timestamp getChangedAt() { return changedAt; }
    public void setChangedAt(Timestamp changedAt) { this.changedAt = changedAt; }
}
