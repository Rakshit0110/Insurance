package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PolicyNominee implements Serializable {
    private static final long serialVersionUID = 1L;
    private long policyNomineeId;
    private long policyId;
    private String nomineeName;
    private String relationship;
    private LocalDate nomineeDob;
    private BigDecimal sharePct;
    private String appointeeName;
    private String appointeeRel;
    private boolean active;

    public String getFormattedNomineeDob() { return DateUtil.formatDisplay(nomineeDob); }
    public long getPolicyNomineeId() { return policyNomineeId; }
    public void setPolicyNomineeId(long policyNomineeId) { this.policyNomineeId = policyNomineeId; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public String getNomineeName() { return nomineeName; }
    public void setNomineeName(String nomineeName) { this.nomineeName = nomineeName; }
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    public LocalDate getNomineeDob() { return nomineeDob; }
    public void setNomineeDob(LocalDate nomineeDob) { this.nomineeDob = nomineeDob; }
    public BigDecimal getSharePct() { return sharePct; }
    public void setSharePct(BigDecimal sharePct) { this.sharePct = sharePct; }
    public String getAppointeeName() { return appointeeName; }
    public void setAppointeeName(String appointeeName) { this.appointeeName = appointeeName; }
    public String getAppointeeRel() { return appointeeRel; }
    public void setAppointeeRel(String appointeeRel) { this.appointeeRel = appointeeRel; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
