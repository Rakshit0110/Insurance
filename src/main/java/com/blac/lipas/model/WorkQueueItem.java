package com.blac.lipas.model;

import java.io.Serializable;

public class WorkQueueItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private String module;
    private String referenceNo;
    private String title;
    private String status;
    private String dueOrDate;
    private String actionUrl;

    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public String getReferenceNo() { return referenceNo; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDueOrDate() { return dueOrDate; }
    public void setDueOrDate(String dueOrDate) { this.dueOrDate = dueOrDate; }
    public String getActionUrl() { return actionUrl; }
    public void setActionUrl(String actionUrl) { this.actionUrl = actionUrl; }
}
