package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ClaimSettlement implements Serializable {
    private static final long serialVersionUID = 1L;
    private long claimSettleId;
    private long claimId;
    private String settlementTxnNo;
    private String payeeName;
    private String paymentMode;
    private String instrumentRef;
    private BigDecimal settledAmount;
    private LocalDate settlementDate;
    private String settledBy;
    private long branchId;

    public String getFormattedSettlementDate() { return DateUtil.formatDisplay(settlementDate); }
    public String getFormattedSettledAmount() { return MoneyUtil.formatInr(settledAmount); }

    public long getClaimSettleId() { return claimSettleId; }
    public void setClaimSettleId(long claimSettleId) { this.claimSettleId = claimSettleId; }
    public long getClaimId() { return claimId; }
    public void setClaimId(long claimId) { this.claimId = claimId; }
    public String getSettlementTxnNo() { return settlementTxnNo; }
    public void setSettlementTxnNo(String settlementTxnNo) { this.settlementTxnNo = settlementTxnNo; }
    public String getPayeeName() { return payeeName; }
    public void setPayeeName(String payeeName) { this.payeeName = payeeName; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getInstrumentRef() { return instrumentRef; }
    public void setInstrumentRef(String instrumentRef) { this.instrumentRef = instrumentRef; }
    public BigDecimal getSettledAmount() { return settledAmount; }
    public void setSettledAmount(BigDecimal settledAmount) { this.settledAmount = settledAmount; }
    public LocalDate getSettlementDate() { return settlementDate; }
    public void setSettlementDate(LocalDate settlementDate) { this.settlementDate = settlementDate; }
    public String getSettledBy() { return settledBy; }
    public void setSettledBy(String settledBy) { this.settledBy = settledBy; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
}
