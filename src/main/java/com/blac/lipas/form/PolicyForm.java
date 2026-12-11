package com.blac.lipas.form;

import org.apache.struts.action.ActionForm;

public class PolicyForm extends ActionForm {
    private static final long serialVersionUID = 1L;
    private long policyId;
    private long proposalId;
    private String policyNo;
    private String customerName;
    private String status;
    private long branchId;
    private String commencementDate;
    private int page = 1;

    // Nominee servicing
    private String nomineeName;
    private String relationship = "SPOUSE";
    private String nomineeDob;
    private String sharePct = "100";
    private String appointeeName;
    private String appointeeRel;
    private String servicingReason;

    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
    public String getCommencementDate() { return commencementDate; }
    public void setCommencementDate(String commencementDate) { this.commencementDate = commencementDate; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public String getNomineeName() { return nomineeName; }
    public void setNomineeName(String nomineeName) { this.nomineeName = nomineeName; }
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    public String getNomineeDob() { return nomineeDob; }
    public void setNomineeDob(String nomineeDob) { this.nomineeDob = nomineeDob; }
    public String getSharePct() { return sharePct; }
    public void setSharePct(String sharePct) { this.sharePct = sharePct; }
    public String getAppointeeName() { return appointeeName; }
    public void setAppointeeName(String appointeeName) { this.appointeeName = appointeeName; }
    public String getAppointeeRel() { return appointeeRel; }
    public void setAppointeeRel(String appointeeRel) { this.appointeeRel = appointeeRel; }
    public String getServicingReason() { return servicingReason; }
    public void setServicingReason(String servicingReason) { this.servicingReason = servicingReason; }
}
