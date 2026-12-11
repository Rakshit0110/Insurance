package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PremiumReceipt implements Serializable {
    private static final long serialVersionUID = 1L;
    private long receiptId;
    private String receiptNo;
    private String txnRefNo;
    private String idempotencyKey;
    private long policyId;
    private String policyNo;
    private String customerName;
    private long branchId;
    private String branchName;
    private LocalDate collectionDate;
    private String paymentMode;
    private String instrumentNo;
    private LocalDate instrumentDate;
    private String bankName;
    private BigDecimal amountReceived;
    private String receiptType;
    private String status;
    private String collectedBy;

    public String getFormattedCollectionDate() { return DateUtil.formatDisplay(collectionDate); }
    public String getFormattedInstrumentDate() { return DateUtil.formatDisplay(instrumentDate); }
    public String getFormattedAmountReceived() { return MoneyUtil.formatInr(amountReceived); }

    public long getReceiptId() { return receiptId; }
    public void setReceiptId(long receiptId) { this.receiptId = receiptId; }
    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
    public String getTxnRefNo() { return txnRefNo; }
    public void setTxnRefNo(String txnRefNo) { this.txnRefNo = txnRefNo; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public LocalDate getCollectionDate() { return collectionDate; }
    public void setCollectionDate(LocalDate collectionDate) { this.collectionDate = collectionDate; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getInstrumentNo() { return instrumentNo; }
    public void setInstrumentNo(String instrumentNo) { this.instrumentNo = instrumentNo; }
    public LocalDate getInstrumentDate() { return instrumentDate; }
    public void setInstrumentDate(LocalDate instrumentDate) { this.instrumentDate = instrumentDate; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public BigDecimal getAmountReceived() { return amountReceived; }
    public void setAmountReceived(BigDecimal amountReceived) { this.amountReceived = amountReceived; }
    public String getReceiptType() { return receiptType; }
    public void setReceiptType(String receiptType) { this.receiptType = receiptType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCollectedBy() { return collectedBy; }
    public void setCollectedBy(String collectedBy) { this.collectedBy = collectedBy; }
}
