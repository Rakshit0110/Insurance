package com.blac.lipas.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class BatchError implements Serializable {
    private static final long serialVersionUID = 1L;
    private long batchErrorId;
    private long batchRunId;
    private String recordRef;
    private String errorCode;
    private String errorMessage;
    private Timestamp loggedAt;

    public long getBatchErrorId() { return batchErrorId; }
    public void setBatchErrorId(long batchErrorId) { this.batchErrorId = batchErrorId; }
    public long getBatchRunId() { return batchRunId; }
    public void setBatchRunId(long batchRunId) { this.batchRunId = batchRunId; }
    public String getRecordRef() { return recordRef; }
    public void setRecordRef(String recordRef) { this.recordRef = recordRef; }
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Timestamp getLoggedAt() { return loggedAt; }
    public void setLoggedAt(Timestamp loggedAt) { this.loggedAt = loggedAt; }
}
