package com.blac.lipas.model;

import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;

public class DashboardSummary implements Serializable {
    private static final long serialVersionUID = 1L;
    private int pendingProposals;
    private int policiesAwaitingIssue;
    private BigDecimal premiumsCollectedToday = MoneyUtil.ZERO;
    private int receiptsIssuedToday;
    private int claimsAwaitingAction;
    private int lapsedPoliciesCount;
    private int maturityDueCount;
    private int pendingSurrendersCount;

    public String getFormattedPremiumsCollectedToday() {
        return MoneyUtil.formatInr(premiumsCollectedToday);
    }

    public int getPendingProposals() { return pendingProposals; }
    public void setPendingProposals(int pendingProposals) { this.pendingProposals = pendingProposals; }
    public int getPoliciesAwaitingIssue() { return policiesAwaitingIssue; }
    public void setPoliciesAwaitingIssue(int policiesAwaitingIssue) { this.policiesAwaitingIssue = policiesAwaitingIssue; }
    public BigDecimal getPremiumsCollectedToday() { return premiumsCollectedToday; }
    public void setPremiumsCollectedToday(BigDecimal premiumsCollectedToday) { this.premiumsCollectedToday = premiumsCollectedToday; }
    public int getReceiptsIssuedToday() { return receiptsIssuedToday; }
    public void setReceiptsIssuedToday(int receiptsIssuedToday) { this.receiptsIssuedToday = receiptsIssuedToday; }
    public int getClaimsAwaitingAction() { return claimsAwaitingAction; }
    public void setClaimsAwaitingAction(int claimsAwaitingAction) { this.claimsAwaitingAction = claimsAwaitingAction; }
    public int getLapsedPoliciesCount() { return lapsedPoliciesCount; }
    public void setLapsedPoliciesCount(int lapsedPoliciesCount) { this.lapsedPoliciesCount = lapsedPoliciesCount; }
    public int getMaturityDueCount() { return maturityDueCount; }
    public void setMaturityDueCount(int maturityDueCount) { this.maturityDueCount = maturityDueCount; }
    public int getPendingSurrendersCount() { return pendingSurrendersCount; }
    public void setPendingSurrendersCount(int pendingSurrendersCount) { this.pendingSurrendersCount = pendingSurrendersCount; }
}
