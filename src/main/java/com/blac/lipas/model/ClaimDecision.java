package com.blac.lipas.model;

import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class ClaimDecision implements Serializable {
    private static final long serialVersionUID = 1L;
    private long claimDecisionId;
    private long claimId;
    private String decisionType;
    private BigDecimal assessedAmount;
    private String decisionReason;
    private String decidedBy;
    private Timestamp decidedAt;

    public String getFormattedAssessedAmount() { return MoneyUtil.formatInr(assessedAmount); }
    public long getClaimDecisionId() { return claimDecisionId; }
    public void setClaimDecisionId(long claimDecisionId) { this.claimDecisionId = claimDecisionId; }
    public long getClaimId() { return claimId; }
    public void setClaimId(long claimId) { this.claimId = claimId; }
    public String getDecisionType() { return decisionType; }
    public void setDecisionType(String decisionType) { this.decisionType = decisionType; }
    public BigDecimal getAssessedAmount() { return assessedAmount; }
    public void setAssessedAmount(BigDecimal assessedAmount) { this.assessedAmount = assessedAmount; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
    public String getDecidedBy() { return decidedBy; }
    public void setDecidedBy(String decidedBy) { this.decidedBy = decidedBy; }
    public Timestamp getDecidedAt() { return decidedAt; }
    public void setDecidedAt(Timestamp decidedAt) { this.decidedAt = decidedAt; }
}
