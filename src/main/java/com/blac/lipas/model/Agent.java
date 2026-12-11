package com.blac.lipas.model;

import java.io.Serializable;

public class Agent implements Serializable {
    private static final long serialVersionUID = 1L;
    private long agentId;
    private String agentCode;
    private String agentName;
    private long branchId;
    private String licenseRef;
    private String phone;
    private boolean active;

    public long getAgentId() { return agentId; }
    public void setAgentId(long agentId) { this.agentId = agentId; }
    public String getAgentCode() { return agentCode; }
    public void setAgentCode(String agentCode) { this.agentCode = agentCode; }
    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
    public String getLicenseRef() { return licenseRef; }
    public void setLicenseRef(String licenseRef) { this.licenseRef = licenseRef; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
