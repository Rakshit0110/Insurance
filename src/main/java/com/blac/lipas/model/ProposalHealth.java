package com.blac.lipas.model;

import java.io.Serializable;

public class ProposalHealth implements Serializable {
    private static final long serialVersionUID = 1L;
    private long healthId;
    private long proposalId;
    private boolean goodHealth;
    private boolean hospitalized5y;
    private boolean chronicAilment;
    private String familyHistoryNote;
    private String healthRemarks;

    public long getHealthId() { return healthId; }
    public void setHealthId(long healthId) { this.healthId = healthId; }
    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
    public boolean isGoodHealth() { return goodHealth; }
    public void setGoodHealth(boolean goodHealth) { this.goodHealth = goodHealth; }
    public boolean isHospitalized5y() { return hospitalized5y; }
    public void setHospitalized5y(boolean hospitalized5y) { this.hospitalized5y = hospitalized5y; }
    public boolean isChronicAilment() { return chronicAilment; }
    public void setChronicAilment(boolean chronicAilment) { this.chronicAilment = chronicAilment; }
    public String getFamilyHistoryNote() { return familyHistoryNote; }
    public void setFamilyHistoryNote(String familyHistoryNote) { this.familyHistoryNote = familyHistoryNote; }
    public String getHealthRemarks() { return healthRemarks; }
    public void setHealthRemarks(String healthRemarks) { this.healthRemarks = healthRemarks; }
}
