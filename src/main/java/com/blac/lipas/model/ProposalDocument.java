package com.blac.lipas.model;

import java.io.Serializable;

public class ProposalDocument implements Serializable {
    private static final long serialVersionUID = 1L;
    private long propDocId;
    private long proposalId;
    private String docCode;
    private String docName;
    private boolean mandatory;
    private boolean received;
    private String referenceNo;
    private String verifiedBy;
    private String remarks;

    public long getPropDocId() { return propDocId; }
    public void setPropDocId(long propDocId) { this.propDocId = propDocId; }
    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
    public String getDocCode() { return docCode; }
    public void setDocCode(String docCode) { this.docCode = docCode; }
    public String getDocName() { return docName; }
    public void setDocName(String docName) { this.docName = docName; }
    public boolean isMandatory() { return mandatory; }
    public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
    public boolean isReceived() { return received; }
    public void setReceived(boolean received) { this.received = received; }
    public String getReferenceNo() { return referenceNo; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo; }
    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
