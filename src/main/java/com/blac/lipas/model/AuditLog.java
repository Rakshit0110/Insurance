package com.blac.lipas.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class AuditLog implements Serializable {
    private static final long serialVersionUID = 1L;
    private long auditId;
    private String eventType;
    private String entityName;
    private String entityId;
    private String businessRef;
    private String oldValue;
    private String newValue;
    private String changeReason;
    private String username;
    private Long branchId;
    private Timestamp eventAt;

    public long getAuditId() { return auditId; }
    public void setAuditId(long auditId) { this.auditId = auditId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getEntityName() { return entityName; }
    public void setEntityName(String entityName) { this.entityName = entityName; }
    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }
    public String getBusinessRef() { return businessRef; }
    public void setBusinessRef(String businessRef) { this.businessRef = businessRef; }
    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }
    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }
    public String getChangeReason() { return changeReason; }
    public void setChangeReason(String changeReason) { this.changeReason = changeReason; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }
    public Timestamp getEventAt() { return eventAt; }
    public void setEventAt(Timestamp eventAt) { this.eventAt = eventAt; }
}
