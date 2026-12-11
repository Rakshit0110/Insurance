package com.blac.lipas.form;

import org.apache.struts.action.ActionForm;

public class PremiumForm extends ActionForm {
    private static final long serialVersionUID = 1L;
    // Quote fields
    private long productId = 1L;
    private String entryAge = "30";
    private String sumAssured = "1000000";
    private String policyTermYears = "20";
    private String pptYears = "15";
    private String premiumFrequency = "ANNUAL";
    private String loadingPct = "0";

    // Collection & Search fields
    private String policyNo;
    private String statusFilter;
    private String collectionDate;
    private String paymentMode = "CASH";
    private String instrumentNo;
    private String instrumentDate;
    private String bankName;
    private String amountReceived;
    private String idempotencyKey;

    // Reversal fields
    private long receiptId;
    private String reversalReason;

    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getEntryAge() { return entryAge; }
    public void setEntryAge(String entryAge) { this.entryAge = entryAge; }
    public String getSumAssured() { return sumAssured; }
    public void setSumAssured(String sumAssured) { this.sumAssured = sumAssured; }
    public String getPolicyTermYears() { return policyTermYears; }
    public void setPolicyTermYears(String policyTermYears) { this.policyTermYears = policyTermYears; }
    public String getPptYears() { return pptYears; }
    public void setPptYears(String pptYears) { this.pptYears = pptYears; }
    public String getPremiumFrequency() { return premiumFrequency; }
    public void setPremiumFrequency(String premiumFrequency) { this.premiumFrequency = premiumFrequency; }
    public String getLoadingPct() { return loadingPct; }
    public void setLoadingPct(String loadingPct) { this.loadingPct = loadingPct; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public String getStatusFilter() { return statusFilter; }
    public void setStatusFilter(String statusFilter) { this.statusFilter = statusFilter; }
    public String getCollectionDate() { return collectionDate; }
    public void setCollectionDate(String collectionDate) { this.collectionDate = collectionDate; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getInstrumentNo() { return instrumentNo; }
    public void setInstrumentNo(String instrumentNo) { this.instrumentNo = instrumentNo; }
    public String getInstrumentDate() { return instrumentDate; }
    public void setInstrumentDate(String instrumentDate) { this.instrumentDate = instrumentDate; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getAmountReceived() { return amountReceived; }
    public void setAmountReceived(String amountReceived) { this.amountReceived = amountReceived; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public long getReceiptId() { return receiptId; }
    public void setReceiptId(long receiptId) { this.receiptId = receiptId; }
    public String getReversalReason() { return reversalReason; }
    public void setReversalReason(String reversalReason) { this.reversalReason = reversalReason; }
}
