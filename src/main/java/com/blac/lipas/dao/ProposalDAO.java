package com.blac.lipas.dao;

import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.Proposal;
import com.blac.lipas.model.ProposalDocument;
import com.blac.lipas.model.ProposalHealth;
import com.blac.lipas.model.ProposalHistory;
import com.blac.lipas.model.ProposalLifeAssured;
import com.blac.lipas.model.ProposalNominee;
import com.blac.lipas.model.UnderwritingDecision;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.util.PaginatedResult;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProposalDAO {
    private final SequenceControlDAO seqDao = new SequenceControlDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();

    public PaginatedResult<Proposal> search(String proposalNo, String customerName, String status, String enteredByOnly, int page, int pageSize) {
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (proposalNo != null && !proposalNo.trim().isEmpty()) {
            where.append(" AND UPPER(p.PROPOSAL_NO) LIKE ? ");
            params.add("%" + proposalNo.trim().toUpperCase() + "%");
        }
        if (customerName != null && !customerName.trim().isEmpty()) {
            where.append(" AND UPPER(c.FULL_NAME) LIKE ? ");
            params.add("%" + customerName.trim().toUpperCase() + "%");
        }
        if (status != null && !status.trim().isEmpty()) {
            where.append(" AND p.STATUS = ? ");
            params.add(status.trim());
        }
        if (enteredByOnly != null && !enteredByOnly.trim().isEmpty()) {
            where.append(" AND p.ENTERED_BY = ? ");
            params.add(enteredByOnly.trim());
        }

        String countSql = "SELECT COUNT(*) FROM BL_PROPOSAL p JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.PROPOSER_CUSTOMER_ID " + where;
        String dataSql = "SELECT * FROM (SELECT a.*, ROWNUM rn FROM ("
                + "SELECT p.*, c.CUSTOMER_NO, c.FULL_NAME AS CUSTOMER_NAME, b.BRANCH_NAME, "
                + "pr.PRODUCT_CODE, pr.PRODUCT_NAME, ag.AGENT_CODE, ag.AGENT_NAME "
                + "FROM BL_PROPOSAL p "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.PROPOSER_CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = p.BRANCH_ID "
                + "JOIN BL_PRODUCT pr ON pr.PRODUCT_ID = p.PRODUCT_ID "
                + "LEFT JOIN BL_AGENT ag ON ag.AGENT_ID = p.AGENT_ID "
                + where + " ORDER BY p.PROPOSAL_ID DESC) a WHERE ROWNUM <= ?) WHERE rn > ?";

        try (Connection conn = DbConnectionManager.getConnection()) {
            int total = 0;
            try (PreparedStatement cps = conn.prepareStatement(countSql)) {
                for (int i = 0; i < params.size(); i++) cps.setObject(i + 1, params.get(i));
                try (ResultSet crs = cps.executeQuery()) {
                    if (crs.next()) total = crs.getInt(1);
                }
            }
            int offset = (Math.max(1, page) - 1) * pageSize;
            int maxRow = offset + pageSize;
            List<Proposal> items = new ArrayList<>();
            try (PreparedStatement dps = conn.prepareStatement(dataSql)) {
                int idx = 1;
                for (Object param : params) dps.setObject(idx++, param);
                dps.setInt(idx++, maxRow);
                dps.setInt(idx, offset);
                try (ResultSet rs = dps.executeQuery()) {
                    while (rs.next()) items.add(mapProposal(rs));
                }
            }
            return new PaginatedResult<>(items, page, pageSize, total);
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to search proposals", ex);
        }
    }

    public Proposal findById(long proposalId) {
        String sql = "SELECT p.*, c.CUSTOMER_NO, c.FULL_NAME AS CUSTOMER_NAME, b.BRANCH_NAME, "
                + "pr.PRODUCT_CODE, pr.PRODUCT_NAME, ag.AGENT_CODE, ag.AGENT_NAME "
                + "FROM BL_PROPOSAL p "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.PROPOSER_CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = p.BRANCH_ID "
                + "JOIN BL_PRODUCT pr ON pr.PRODUCT_ID = p.PRODUCT_ID "
                + "LEFT JOIN BL_AGENT ag ON ag.AGENT_ID = p.AGENT_ID "
                + "WHERE p.PROPOSAL_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, proposalId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProposal(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load proposal", ex);
        }
    }

    public Proposal createProposal(Proposal p, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long proposalId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PROPOSAL");
                String proposalNo = seqDao.nextFormattedNumber(conn, "PROPOSAL");
                String sql = "INSERT INTO BL_PROPOSAL (PROPOSAL_ID, PROPOSAL_NO, BRANCH_ID, AGENT_ID, PROPOSER_CUSTOMER_ID, "
                        + "PRODUCT_ID, SUM_ASSURED, POLICY_TERM_YEARS, PPT_YEARS, PREMIUM_FREQUENCY, ENTRY_AGE, "
                        + "BASE_ANNUAL_PREMIUM, LOADING_PCT, MODAL_PREMIUM, OCCUPATION_DECL, DECLARED_INCOME, "
                        + "EXISTING_INSURANCE, PROPOSAL_DATE, STATUS, ENTERED_BY, CREATED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?, ?, ?, 'DRAFT', ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, proposalId);
                    ps.setString(2, proposalNo);
                    ps.setLong(3, p.getBranchId());
                    if (p.getAgentId() == null) ps.setNull(4, java.sql.Types.NUMERIC);
                    else ps.setLong(4, p.getAgentId().longValue());
                    ps.setLong(5, p.getProposerCustomerId());
                    ps.setLong(6, p.getProductId());
                    ps.setBigDecimal(7, MoneyUtil.scale(p.getSumAssured()));
                    ps.setInt(8, p.getPolicyTermYears());
                    ps.setInt(9, p.getPptYears());
                    ps.setString(10, p.getPremiumFrequency());
                    ps.setInt(11, p.getEntryAge());
                    ps.setBigDecimal(12, MoneyUtil.scale(p.getBaseAnnualPremium()));
                    ps.setBigDecimal(13, MoneyUtil.scale(p.getModalPremium()));
                    ps.setString(14, p.getOccupationDecl());
                    ps.setBigDecimal(15, MoneyUtil.scale(p.getDeclaredIncome()));
                    ps.setString(16, p.getExistingInsurance());
                    ps.setDate(17, DateUtil.toSqlDate(p.getProposalDate()));
                    ps.setString(18, username);
                    ps.setString(19, username);
                    ps.executeUpdate();
                }

                seedDefaultChecklist(conn, proposalId);
                insertHistory(conn, proposalId, null, "DRAFT", "Proposal created in DRAFT", username);
                auditDao.record(conn, "CREATE", "BL_PROPOSAL", String.valueOf(proposalId), proposalNo,
                        null, "DRAFT", "Proposal registered", username, Long.valueOf(p.getBranchId()));

                conn.commit();
                p.setProposalId(proposalId);
                p.setProposalNo(proposalNo);
                p.setStatus("DRAFT");
                return p;
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to create proposal", ex);
        }
    }

    public void updatePlanAndPersonal(Proposal p, String username) {
        String sql = "UPDATE BL_PROPOSAL SET AGENT_ID=?, PRODUCT_ID=?, SUM_ASSURED=?, POLICY_TERM_YEARS=?, PPT_YEARS=?, "
                + "PREMIUM_FREQUENCY=?, ENTRY_AGE=?, BASE_ANNUAL_PREMIUM=?, MODAL_PREMIUM=?, OCCUPATION_DECL=?, "
                + "DECLARED_INCOME=?, EXISTING_INSURANCE=?, UPDATED_BY=?, UPDATED_AT=CURRENT_TIMESTAMP WHERE PROPOSAL_ID=?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (p.getAgentId() == null) ps.setNull(1, java.sql.Types.NUMERIC);
            else ps.setLong(1, p.getAgentId().longValue());
            ps.setLong(2, p.getProductId());
            ps.setBigDecimal(3, MoneyUtil.scale(p.getSumAssured()));
            ps.setInt(4, p.getPolicyTermYears());
            ps.setInt(5, p.getPptYears());
            ps.setString(6, p.getPremiumFrequency());
            ps.setInt(7, p.getEntryAge());
            ps.setBigDecimal(8, MoneyUtil.scale(p.getBaseAnnualPremium()));
            ps.setBigDecimal(9, MoneyUtil.scale(p.getModalPremium()));
            ps.setString(10, p.getOccupationDecl());
            ps.setBigDecimal(11, MoneyUtil.scale(p.getDeclaredIncome()));
            ps.setString(12, p.getExistingInsurance());
            ps.setString(13, username);
            ps.setLong(14, p.getProposalId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update proposal details", ex);
        }
    }

    public ProposalLifeAssured loadLifeAssured(long proposalId) {
        String sql = "SELECT * FROM BL_PROPOSAL_LIFE_ASSURED WHERE PROPOSAL_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, proposalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                ProposalLifeAssured la = new ProposalLifeAssured();
                la.setLifeAssuredId(rs.getLong("LIFE_ASSURED_ID"));
                la.setProposalId(rs.getLong("PROPOSAL_ID"));
                la.setFullName(rs.getString("FULL_NAME"));
                la.setDateOfBirth(DateUtil.fromSqlDate(rs.getDate("DATE_OF_BIRTH")));
                la.setGender(rs.getString("GENDER"));
                la.setRelationProposer(rs.getString("RELATION_PROPOSER"));
                la.setOccupation(rs.getString("OCCUPATION"));
                la.setSmoker("Y".equals(rs.getString("SMOKER_FLAG")));
                la.setHeightCm(rs.getBigDecimal("HEIGHT_CM"));
                la.setWeightKg(rs.getBigDecimal("WEIGHT_KG"));
                return la;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load life assured details", ex);
        }
    }

    public void saveLifeAssured(ProposalLifeAssured la, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement dps = conn.prepareStatement("DELETE FROM BL_PROPOSAL_LIFE_ASSURED WHERE PROPOSAL_ID = ?")) {
                    dps.setLong(1, la.getProposalId());
                    dps.executeUpdate();
                }
                long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PROPOSAL_LIFE_ASSURED");
                String sql = "INSERT INTO BL_PROPOSAL_LIFE_ASSURED (LIFE_ASSURED_ID, PROPOSAL_ID, FULL_NAME, DATE_OF_BIRTH, "
                        + "GENDER, RELATION_PROPOSER, OCCUPATION, SMOKER_FLAG, HEIGHT_CM, WEIGHT_KG, CREATED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, id);
                    ps.setLong(2, la.getProposalId());
                    ps.setString(3, la.getFullName().trim());
                    ps.setDate(4, DateUtil.toSqlDate(la.getDateOfBirth()));
                    ps.setString(5, la.getGender());
                    ps.setString(6, la.getRelationProposer());
                    ps.setString(7, la.getOccupation().trim());
                    ps.setString(8, la.isSmoker() ? "Y" : "N");
                    ps.setBigDecimal(9, la.getHeightCm());
                    ps.setBigDecimal(10, la.getWeightKg());
                    ps.setString(11, username);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to save life assured details", ex);
        }
    }

    public ProposalHealth loadHealth(long proposalId) {
        String sql = "SELECT * FROM BL_PROPOSAL_HEALTH WHERE PROPOSAL_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, proposalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                ProposalHealth h = new ProposalHealth();
                h.setHealthId(rs.getLong("HEALTH_ID"));
                h.setProposalId(rs.getLong("PROPOSAL_ID"));
                h.setGoodHealth("Y".equals(rs.getString("GOOD_HEALTH_FLAG")));
                h.setHospitalized5y("Y".equals(rs.getString("HOSPITALIZED_5Y")));
                h.setChronicAilment("Y".equals(rs.getString("CHRONIC_AILMENT")));
                h.setFamilyHistoryNote(rs.getString("FAMILY_HISTORY_NOTE"));
                h.setHealthRemarks(rs.getString("HEALTH_REMARKS"));
                return h;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load proposal health details", ex);
        }
    }

    public void saveHealth(ProposalHealth h, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement dps = conn.prepareStatement("DELETE FROM BL_PROPOSAL_HEALTH WHERE PROPOSAL_ID = ?")) {
                    dps.setLong(1, h.getProposalId());
                    dps.executeUpdate();
                }
                long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PROPOSAL_HEALTH");
                String sql = "INSERT INTO BL_PROPOSAL_HEALTH (HEALTH_ID, PROPOSAL_ID, GOOD_HEALTH_FLAG, HOSPITALIZED_5Y, "
                        + "CHRONIC_AILMENT, FAMILY_HISTORY_NOTE, HEALTH_REMARKS, CREATED_BY) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, id);
                    ps.setLong(2, h.getProposalId());
                    ps.setString(3, h.isGoodHealth() ? "Y" : "N");
                    ps.setString(4, h.isHospitalized5y() ? "Y" : "N");
                    ps.setString(5, h.isChronicAilment() ? "Y" : "N");
                    ps.setString(6, h.getFamilyHistoryNote());
                    ps.setString(7, h.getHealthRemarks());
                    ps.setString(8, username);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to save health details", ex);
        }
    }

    public ProposalNominee loadNominee(long proposalId) {
        String sql = "SELECT * FROM BL_PROPOSAL_NOMINEE WHERE PROPOSAL_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, proposalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                ProposalNominee n = new ProposalNominee();
                n.setPropNomineeId(rs.getLong("PROP_NOMINEE_ID"));
                n.setProposalId(rs.getLong("PROPOSAL_ID"));
                n.setNomineeName(rs.getString("NOMINEE_NAME"));
                n.setRelationship(rs.getString("RELATIONSHIP"));
                n.setNomineeDob(DateUtil.fromSqlDate(rs.getDate("NOMINEE_DOB")));
                n.setSharePct(MoneyUtil.scale(rs.getBigDecimal("SHARE_PCT")));
                n.setAppointeeName(rs.getString("APPOINTEE_NAME"));
                n.setAppointeeRel(rs.getString("APPOINTEE_REL"));
                return n;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load proposal nominee", ex);
        }
    }

    public void saveNominee(ProposalNominee n, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement dps = conn.prepareStatement("DELETE FROM BL_PROPOSAL_NOMINEE WHERE PROPOSAL_ID = ?")) {
                    dps.setLong(1, n.getProposalId());
                    dps.executeUpdate();
                }
                long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PROPOSAL_NOMINEE");
                String sql = "INSERT INTO BL_PROPOSAL_NOMINEE (PROP_NOMINEE_ID, PROPOSAL_ID, NOMINEE_NAME, RELATIONSHIP, "
                        + "NOMINEE_DOB, SHARE_PCT, APPOINTEE_NAME, APPOINTEE_REL, CREATED_BY) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, id);
                    ps.setLong(2, n.getProposalId());
                    ps.setString(3, n.getNomineeName().trim());
                    ps.setString(4, n.getRelationship());
                    ps.setDate(5, DateUtil.toSqlDate(n.getNomineeDob()));
                    ps.setBigDecimal(6, MoneyUtil.scale(n.getSharePct()));
                    ps.setString(7, n.getAppointeeName());
                    ps.setString(8, n.getAppointeeRel());
                    ps.setString(9, username);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to save nominee", ex);
        }
    }

    public List<ProposalDocument> listDocuments(long proposalId) {
        String sql = "SELECT * FROM BL_PROPOSAL_DOCUMENT WHERE PROPOSAL_ID = ? ORDER BY PROP_DOC_ID";
        List<ProposalDocument> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, proposalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProposalDocument d = new ProposalDocument();
                    d.setPropDocId(rs.getLong("PROP_DOC_ID"));
                    d.setProposalId(rs.getLong("PROPOSAL_ID"));
                    d.setDocCode(rs.getString("DOC_CODE"));
                    d.setDocName(rs.getString("DOC_NAME"));
                    d.setMandatory("Y".equals(rs.getString("IS_MANDATORY")));
                    d.setReceived("Y".equals(rs.getString("IS_RECEIVED")));
                    d.setReferenceNo(rs.getString("REFERENCE_NO"));
                    d.setVerifiedBy(rs.getString("VERIFIED_BY"));
                    d.setRemarks(rs.getString("REMARKS"));
                    list.add(d);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load proposal documents", ex);
        }
    }

    public void updateDocumentChecklist(long propDocId, boolean received, String refNo, String remarks, String username) {
        String sql = "UPDATE BL_PROPOSAL_DOCUMENT SET IS_RECEIVED = ?, REFERENCE_NO = ?, REMARKS = ?, "
                + "VERIFIED_BY = ?, VERIFIED_AT = CURRENT_TIMESTAMP WHERE PROP_DOC_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, received ? "Y" : "N");
            ps.setString(2, refNo);
            ps.setString(3, remarks);
            ps.setString(4, received ? username : null);
            ps.setLong(5, propDocId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update document checklist", ex);
        }
    }

    public void submitProposal(long proposalId, String proposalNo, String oldStatus, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE BL_PROPOSAL SET STATUS = 'SUBMITTED', SUBMITTED_AT = CURRENT_TIMESTAMP, "
                        + "UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE PROPOSAL_ID = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, username);
                    ps.setLong(2, proposalId);
                    ps.executeUpdate();
                }
                insertHistory(conn, proposalId, oldStatus, "SUBMITTED", "Submitted for underwriting review", username);
                auditDao.record(conn, "STATUS_CHANGE", "BL_PROPOSAL", String.valueOf(proposalId), proposalNo,
                        oldStatus, "SUBMITTED", "Proposal submitted", username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to submit proposal", ex);
        }
    }

    public void recordUnderwritingDecision(long proposalId, String proposalNo, String oldStatus,
            String newStatus, String decisionType, BigDecimal loadingPct, BigDecimal updatedModalPremium,
            String reason, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String updSql = "UPDATE BL_PROPOSAL SET STATUS = ?, LOADING_PCT = ?, MODAL_PREMIUM = ?, "
                        + "DECISION_REMARKS = ?, UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE PROPOSAL_ID = ?";
                try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                    ps.setString(1, newStatus);
                    ps.setBigDecimal(2, MoneyUtil.scale(loadingPct));
                    ps.setBigDecimal(3, MoneyUtil.scale(updatedModalPremium));
                    ps.setString(4, reason);
                    ps.setString(5, username);
                    ps.setLong(6, proposalId);
                    ps.executeUpdate();
                }
                long uwId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_UNDERWRITING_DECISION");
                String uwSql = "INSERT INTO BL_UNDERWRITING_DECISION (UW_DECISION_ID, PROPOSAL_ID, DECISION_TYPE, LOADING_PCT, DECISION_REASON, DECIDED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ups = conn.prepareStatement(uwSql)) {
                    ups.setLong(1, uwId);
                    ups.setLong(2, proposalId);
                    ups.setString(3, decisionType);
                    ups.setBigDecimal(4, MoneyUtil.scale(loadingPct));
                    ups.setString(5, reason);
                    ups.setString(6, username);
                    ups.executeUpdate();
                }
                insertHistory(conn, proposalId, oldStatus, newStatus, decisionType + ": " + reason, username);
                auditDao.record(conn, "STATUS_CHANGE", "BL_PROPOSAL", String.valueOf(proposalId), proposalNo,
                        oldStatus, newStatus, reason, username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to save underwriting decision", ex);
        }
    }

    public List<UnderwritingDecision> listDecisions(long proposalId) {
        String sql = "SELECT * FROM BL_UNDERWRITING_DECISION WHERE PROPOSAL_ID = ? ORDER BY DECIDED_AT DESC";
        List<UnderwritingDecision> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, proposalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    UnderwritingDecision d = new UnderwritingDecision();
                    d.setUwDecisionId(rs.getLong("UW_DECISION_ID"));
                    d.setProposalId(rs.getLong("PROPOSAL_ID"));
                    d.setDecisionType(rs.getString("DECISION_TYPE"));
                    d.setLoadingPct(MoneyUtil.scale(rs.getBigDecimal("LOADING_PCT")));
                    d.setDecisionReason(rs.getString("DECISION_REASON"));
                    d.setDecidedBy(rs.getString("DECIDED_BY"));
                    d.setDecidedAt(rs.getTimestamp("DECIDED_AT"));
                    list.add(d);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load underwriting decisions", ex);
        }
    }

    public List<ProposalHistory> listHistory(long proposalId) {
        String sql = "SELECT * FROM BL_PROPOSAL_HISTORY WHERE PROPOSAL_ID = ? ORDER BY CHANGED_AT DESC, PROP_HIST_ID DESC";
        List<ProposalHistory> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, proposalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProposalHistory h = new ProposalHistory();
                    h.setPropHistId(rs.getLong("PROP_HIST_ID"));
                    h.setProposalId(rs.getLong("PROPOSAL_ID"));
                    h.setFromStatus(rs.getString("FROM_STATUS"));
                    h.setToStatus(rs.getString("TO_STATUS"));
                    h.setActionNote(rs.getString("ACTION_NOTE"));
                    h.setChangedBy(rs.getString("CHANGED_BY"));
                    h.setChangedAt(rs.getTimestamp("CHANGED_AT"));
                    list.add(h);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load proposal history", ex);
        }
    }

    private void seedDefaultChecklist(Connection conn, long proposalId) throws SQLException {
        String[][] defaults = {
            {"AGE_PROOF", "Birth Certificate / School Leaving Certificate", "Y"},
            {"ADDR_PROOF", "Residential Address Proof (Utility Bill / Ration Card)", "Y"},
            {"INCOME_PROOF", "Income Proof / Salary Certificate / IT Assessment", "Y"},
            {"MEDICAL_DECL", "Signed Personal Health & Habits Declaration", "Y"}
        };
        String sql = "INSERT INTO BL_PROPOSAL_DOCUMENT (PROP_DOC_ID, PROPOSAL_ID, DOC_CODE, DOC_NAME, IS_MANDATORY, IS_RECEIVED) "
                + "VALUES (?, ?, ?, ?, ?, 'N')";
        for (String[] row : defaults) {
            long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PROPOSAL_DOCUMENT");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                ps.setLong(2, proposalId);
                ps.setString(3, row[0]);
                ps.setString(4, row[1]);
                ps.setString(5, row[2]);
                ps.executeUpdate();
            }
        }
    }

    private void insertHistory(Connection conn, long proposalId, String fromStatus, String toStatus,
                               String note, String username) throws SQLException {
        long histId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PROPOSAL_HISTORY");
        String sql = "INSERT INTO BL_PROPOSAL_HISTORY (PROP_HIST_ID, PROPOSAL_ID, FROM_STATUS, TO_STATUS, ACTION_NOTE, CHANGED_BY) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, histId);
            ps.setLong(2, proposalId);
            ps.setString(3, fromStatus);
            ps.setString(4, toStatus);
            ps.setString(5, note);
            ps.setString(6, username);
            ps.executeUpdate();
        }
    }

    private Proposal mapProposal(ResultSet rs) throws SQLException {
        Proposal p = new Proposal();
        p.setProposalId(rs.getLong("PROPOSAL_ID"));
        p.setProposalNo(rs.getString("PROPOSAL_NO"));
        p.setBranchId(rs.getLong("BRANCH_ID"));
        p.setBranchName(rs.getString("BRANCH_NAME"));
        long agId = rs.getLong("AGENT_ID");
        p.setAgentId(rs.wasNull() ? null : Long.valueOf(agId));
        p.setAgentCode(rs.getString("AGENT_CODE"));
        p.setAgentName(rs.getString("AGENT_NAME"));
        p.setProposerCustomerId(rs.getLong("PROPOSER_CUSTOMER_ID"));
        p.setCustomerNo(rs.getString("CUSTOMER_NO"));
        p.setCustomerName(rs.getString("CUSTOMER_NAME"));
        p.setProductId(rs.getLong("PRODUCT_ID"));
        p.setProductCode(rs.getString("PRODUCT_CODE"));
        p.setProductName(rs.getString("PRODUCT_NAME"));
        p.setSumAssured(MoneyUtil.scale(rs.getBigDecimal("SUM_ASSURED")));
        p.setPolicyTermYears(rs.getInt("POLICY_TERM_YEARS"));
        p.setPptYears(rs.getInt("PPT_YEARS"));
        p.setPremiumFrequency(rs.getString("PREMIUM_FREQUENCY"));
        p.setEntryAge(rs.getInt("ENTRY_AGE"));
        p.setBaseAnnualPremium(MoneyUtil.scale(rs.getBigDecimal("BASE_ANNUAL_PREMIUM")));
        p.setLoadingPct(MoneyUtil.scale(rs.getBigDecimal("LOADING_PCT")));
        p.setModalPremium(MoneyUtil.scale(rs.getBigDecimal("MODAL_PREMIUM")));
        p.setOccupationDecl(rs.getString("OCCUPATION_DECL"));
        p.setDeclaredIncome(MoneyUtil.scale(rs.getBigDecimal("DECLARED_INCOME")));
        p.setExistingInsurance(rs.getString("EXISTING_INSURANCE"));
        p.setProposalDate(DateUtil.fromSqlDate(rs.getDate("PROPOSAL_DATE")));
        p.setStatus(rs.getString("STATUS"));
        p.setEnteredBy(rs.getString("ENTERED_BY"));
        p.setDecisionRemarks(rs.getString("DECISION_REMARKS"));
        return p;
    }
}
