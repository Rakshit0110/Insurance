package com.blac.lipas.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class UnderwritingDecision implements Serializable {
    private static final long serialVersionUID = 1L;
    private long uwDecisionId;
    private long proposalId;
    private String decisionType;
    private BigDecimal loadingPct;
    private String decisionReason;
    private String decidedBy;
    private Timestamp decidedAt;

    public long getUwDecisionId() { return uwDecisionId; }
    public void setUwDecisionId(long uwDecisionId) { this.uwDecisionId = uwDecisionId; }
    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
    public String getDecisionType() { return decisionType; }
    public void setDecisionType(String decisionType) { this.decisionType = decisionType; }
    public BigDecimal getLoadingPct() { return loadingPct; }
    public void setLoadingPct(BigDecimal loadingPct) { this.loadingPct = loadingPct; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
    public String getDecidedBy() { return decidedBy; }
    public void setDecidedBy(String decidedBy) { this.decidedBy = decidedBy; }
    public Timestamp getDecidedAt() { return decidedAt; }
    public void setDecidedAt(Timestamp decidedAt) { this.decidedAt = decidedAt; }
}
