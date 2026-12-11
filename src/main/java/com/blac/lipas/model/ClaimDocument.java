package com.blac.lipas.model;

import java.io.Serializable;

public class ClaimDocument implements Serializable {
    private static final long serialVersionUID = 1L;
    private long claimDocId;
    private long claimId;
    private String docCode;
    private String docName;
    private boolean mandatory;
    private boolean received;
    private String referenceNo;
    private String verifiedBy;

    public long getClaimDocId() { return claimDocId; }
    public void setClaimDocId(long claimDocId) { this.claimDocId = claimDocId; }
    public long getClaimId() { return claimId; }
    public void setClaimId(long claimId) { this.claimId = claimId; }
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
}
