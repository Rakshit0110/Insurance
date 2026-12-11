package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ProposalLifeAssured implements Serializable {
    private static final long serialVersionUID = 1L;
    private long lifeAssuredId;
    private long proposalId;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private String relationProposer;
    private String occupation;
    private boolean smoker;
    private BigDecimal heightCm;
    private BigDecimal weightKg;

    public String getFormattedDob() { return DateUtil.formatDisplay(dateOfBirth); }
    public long getLifeAssuredId() { return lifeAssuredId; }
    public void setLifeAssuredId(long lifeAssuredId) { this.lifeAssuredId = lifeAssuredId; }
    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getRelationProposer() { return relationProposer; }
    public void setRelationProposer(String relationProposer) { this.relationProposer = relationProposer; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public boolean isSmoker() { return smoker; }
    public void setSmoker(boolean smoker) { this.smoker = smoker; }
    public BigDecimal getHeightCm() { return heightCm; }
    public void setHeightCm(BigDecimal heightCm) { this.heightCm = heightCm; }
    public BigDecimal getWeightKg() { return weightKg; }
    public void setWeightKg(BigDecimal weightKg) { this.weightKg = weightKg; }
}
