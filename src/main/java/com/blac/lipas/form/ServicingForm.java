package com.blac.lipas.form;

import org.apache.struts.action.ActionForm;

public class ServicingForm extends ActionForm {
    private static final long serialVersionUID = 1L;
    private String policyNo;
    private long revivalId;
    private boolean healthDeclReceived;
    private String decision;
    private String remarks;
    private String paymentMode = "CASH";
    private String instrumentNo;
    private String bankName;
    private String idempotencyKey;
    private String statusFilter;

    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public long getRevivalId() { return revivalId; }
    public void setRevivalId(long revivalId) { this.revivalId = revivalId; }
    public boolean isHealthDeclReceived() { return healthDeclReceived; }
    public void setHealthDeclReceived(boolean healthDeclReceived) { this.healthDeclReceived = healthDeclReceived; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getInstrumentNo() { return instrumentNo; }
    public void setInstrumentNo(String instrumentNo) { this.instrumentNo = instrumentNo; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getStatusFilter() { return statusFilter; }
    public void setStatusFilter(String statusFilter) { this.statusFilter = statusFilter; }
}
