package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ProposalNominee implements Serializable {
    private static final long serialVersionUID = 1L;
    private long propNomineeId;
    private long proposalId;
    private String nomineeName;
    private String relationship;
    private LocalDate nomineeDob;
    private BigDecimal sharePct;
    private String appointeeName;
    private String appointeeRel;

    public String getFormattedNomineeDob() { return DateUtil.formatDisplay(nomineeDob); }
    public long getPropNomineeId() { return propNomineeId; }
    public void setPropNomineeId(long propNomineeId) { this.propNomineeId = propNomineeId; }
    public long getProposalId() { return proposalId; }
    public void setProposalId(long proposalId) { this.proposalId = proposalId; }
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
}
