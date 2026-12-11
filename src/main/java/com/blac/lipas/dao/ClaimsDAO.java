package com.blac.lipas.dao;

import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.ClaimDecision;
import com.blac.lipas.model.ClaimDocument;
import com.blac.lipas.model.ClaimSettlement;
import com.blac.lipas.model.DeathClaim;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClaimsDAO {
    private final SequenceControlDAO seqDao = new SequenceControlDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();
    private final PolicyDAO policyDao = new PolicyDAO();

    public List<DeathClaim> searchClaims(String claimNo, String policyNo, String status) {
        StringBuilder sql = new StringBuilder(
                "SELECT dc.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME FROM BL_DEATH_CLAIM dc "
                + "JOIN BL_POLICY p ON p.POLICY_ID = dc.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (claimNo != null && !claimNo.trim().isEmpty()) {
            sql.append(" AND UPPER(dc.CLAIM_NO) LIKE ? ");
            params.add("%" + claimNo.trim().toUpperCase() + "%");
        }
        if (policyNo != null && !policyNo.trim().isEmpty()) {
            sql.append(" AND UPPER(p.POLICY_NO) LIKE ? ");
            params.add("%" + policyNo.trim().toUpperCase() + "%");
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND dc.STATUS = ? ");
            params.add(status.trim());
        }
        sql.append(" ORDER BY dc.CLAIM_ID DESC");

        List<DeathClaim> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapClaim(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to search death claims", ex);
        }
    }

    public DeathClaim findById(long claimId) {
        String sql = "SELECT dc.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME FROM BL_DEATH_CLAIM dc "
                + "JOIN BL_POLICY p ON p.POLICY_ID = dc.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID WHERE dc.CLAIM_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapClaim(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load death claim", ex);
        }
    }

    public DeathClaim registerIntimation(DeathClaim claim, String oldPolicyStatus, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement cps = conn.prepareStatement(
                        "SELECT CLAIM_ID FROM BL_DEATH_CLAIM WHERE POLICY_ID = ?")) {
                    cps.setLong(1, claim.getPolicyId());
                    try (ResultSet crs = cps.executeQuery()) {
                        if (crs.next()) {
                            throw new BusinessRuleException("A death claim is already registered for policy " + claim.getPolicyNo());
                        }
                    }
                }

                long claimId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_DEATH_CLAIM");
                String claimNo = seqDao.nextFormattedNumber(conn, "CLAIM");

                String sql = "INSERT INTO BL_DEATH_CLAIM (CLAIM_ID, CLAIM_NO, POLICY_ID, INTIMATION_DATE, DATE_OF_DEATH, "
                        + "CAUSE_OF_DEATH, CLAIMANT_NAME, CLAIMANT_RELATION, CLAIMANT_CONTACT, PROVISIONAL_BENEFIT, "
                        + "DEDUCTIONS, APPROVED_BENEFIT, FORMULA_VERSION, CONTESTABILITY_FLAG, EXCLUSION_FLAG, "
                        + "STATUS, REGISTERED_BY, BRANCH_ID) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?, 'INTIMATED', ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, claimId);
                    ps.setString(2, claimNo);
                    ps.setLong(3, claim.getPolicyId());
                    ps.setDate(4, DateUtil.toSqlDate(claim.getIntimationDate()));
                    ps.setDate(5, DateUtil.toSqlDate(claim.getDateOfDeath()));
                    ps.setString(6, claim.getCauseOfDeath());
                    ps.setString(7, claim.getClaimantName());
                    ps.setString(8, claim.getClaimantRelation());
                    ps.setString(9, claim.getClaimantContact());
                    ps.setBigDecimal(10, MoneyUtil.scale(claim.getProvisionalBenefit()));
                    ps.setBigDecimal(11, MoneyUtil.scale(claim.getDeductions()));
                    ps.setString(12, claim.getFormulaVersion());
                    ps.setString(13, claim.isContestabilityFlag() ? "Y" : "N");
                    ps.setString(14, claim.isExclusionFlag() ? "Y" : "N");
                    ps.setString(15, username);
                    ps.setLong(16, claim.getBranchId());
                    ps.executeUpdate();
                }

                seedDefaultClaimDocs(conn, claimId);

                try (PreparedStatement ups = conn.prepareStatement(
                        "UPDATE BL_POLICY SET STATUS = 'CLAIM_PENDING', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                    ups.setString(1, username);
                    ups.setLong(2, claim.getPolicyId());
                    ups.executeUpdate();
                }

                policyDao.insertStatusHistory(conn, claim.getPolicyId(), oldPolicyStatus, "CLAIM_PENDING",
                        "Death claim intimated (" + claimNo + ")", claimNo, username, claim.getBranchId());
                auditDao.record(conn, "CREATE", "BL_DEATH_CLAIM", String.valueOf(claimId), claimNo,
                        oldPolicyStatus, "CLAIM_PENDING", "Death claim registered", username, Long.valueOf(claim.getBranchId()));

                conn.commit();
                claim.setClaimId(claimId);
                claim.setClaimNo(claimNo);
                claim.setStatus("INTIMATED");
                return claim;
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to register death claim", ex);
        }
    }

    public List<ClaimDocument> listDocuments(long claimId) {
        String sql = "SELECT * FROM BL_CLAIM_DOCUMENT WHERE CLAIM_ID = ? ORDER BY CLAIM_DOC_ID";
        List<ClaimDocument> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClaimDocument d = new ClaimDocument();
                    d.setClaimDocId(rs.getLong("CLAIM_DOC_ID"));
                    d.setClaimId(rs.getLong("CLAIM_ID"));
                    d.setDocCode(rs.getString("DOC_CODE"));
                    d.setDocName(rs.getString("DOC_NAME"));
                    d.setMandatory("Y".equals(rs.getString("IS_MANDATORY")));
                    d.setReceived("Y".equals(rs.getString("IS_RECEIVED")));
                    d.setReferenceNo(rs.getString("REFERENCE_NO"));
                    d.setVerifiedBy(rs.getString("VERIFIED_BY"));
                    list.add(d);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load claim documents", ex);
        }
    }

    public void updateClaimDocument(long claimDocId, boolean received, String refNo, String username) {
        String sql = "UPDATE BL_CLAIM_DOCUMENT SET IS_RECEIVED = ?, REFERENCE_NO = ?, VERIFIED_BY = ?, "
                + "VERIFIED_AT = CURRENT_TIMESTAMP WHERE CLAIM_DOC_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, received ? "Y" : "N");
            ps.setString(2, refNo);
            ps.setString(3, received ? username : null);
            ps.setLong(4, claimDocId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update claim document", ex);
        }
    }

    public void updateClaimAssessment(long claimId, String claimNo, BigDecimal provisionalBenefit, BigDecimal deductions,
            String formulaVersion, boolean contestability, boolean exclusion, String notes, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE BL_DEATH_CLAIM SET PROVISIONAL_BENEFIT=?, DEDUCTIONS=?, FORMULA_VERSION=?, "
                        + "CONTESTABILITY_FLAG=?, EXCLUSION_FLAG=?, STATUS='UNDER_ASSESSMENT', UPDATED_BY=?, UPDATED_AT=CURRENT_TIMESTAMP "
                        + "WHERE CLAIM_ID=?")) {
                    ps.setBigDecimal(1, MoneyUtil.scale(provisionalBenefit));
                    ps.setBigDecimal(2, MoneyUtil.scale(deductions));
                    ps.setString(3, formulaVersion);
                    ps.setString(4, contestability ? "Y" : "N");
                    ps.setString(5, exclusion ? "Y" : "N");
                    ps.setString(6, username);
                    ps.setLong(7, claimId);
                    ps.executeUpdate();
                }
                insertClaimDecision(conn, claimId, "ASSESSED", MoneyUtil.subtract(provisionalBenefit, deductions), notes, username);
                auditDao.record(conn, "UPDATE", "BL_DEATH_CLAIM", String.valueOf(claimId), claimNo,
                        null, "UNDER_ASSESSMENT (Net=" + MoneyUtil.subtract(provisionalBenefit, deductions) + ")",
                        notes, username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to save claim assessment", ex);
        }
    }

    public void decideClaim(long claimId, String claimNo, long policyId, String decisionType, BigDecimal approvedAmount,
            String reason, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String newStatus;
                if ("APPROVED".equals(decisionType)) newStatus = "APPROVED";
                else if ("INFO_REQUIRED".equals(decisionType)) newStatus = "INFO_REQUIRED";
                else if ("REJECTED".equals(decisionType)) newStatus = "REJECTED";
                else throw new BusinessRuleException("Unsupported claim decision: " + decisionType);

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE BL_DEATH_CLAIM SET STATUS = ?, APPROVED_BENEFIT = ?, UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE CLAIM_ID = ?")) {
                    ps.setString(1, newStatus);
                    ps.setBigDecimal(2, "APPROVED".equals(newStatus) ? MoneyUtil.scale(approvedAmount) : MoneyUtil.ZERO);
                    ps.setString(3, username);
                    ps.setLong(4, claimId);
                    ps.executeUpdate();
                }
                insertClaimDecision(conn, claimId, decisionType, approvedAmount, reason, username);

                if ("REJECTED".equals(newStatus)) {
                    try (PreparedStatement pps = conn.prepareStatement(
                            "UPDATE BL_POLICY SET STATUS = 'CANCELLED', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                        pps.setString(1, username);
                        pps.setLong(2, policyId);
                        pps.executeUpdate();
                    }
                    policyDao.insertStatusHistory(conn, policyId, "CLAIM_PENDING", "CANCELLED",
                            "Death claim rejected: " + reason, claimNo, username, branchId);
                }
                auditDao.record(conn, "STATUS_CHANGE", "BL_DEATH_CLAIM", String.valueOf(claimId), claimNo,
                        null, newStatus, reason, username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to record claim decision", ex);
        }
    }

    public ClaimSettlement settleClaim(long claimId, String paymentMode, String instrumentRef,
            java.time.LocalDate settlementDate, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                DeathClaim claim = findById(claimId);
                if (claim == null) throw new BusinessRuleException("Claim not found.");
                if (!"APPROVED".equals(claim.getStatus())) {
                    throw new BusinessRuleException("Claim must be APPROVED before settlement.");
                }
                long settleId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_CLAIM_SETTLEMENT");
                String txnNo = seqDao.nextFormattedNumber(conn, "TXN");

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO BL_CLAIM_SETTLEMENT (CLAIM_SETTLE_ID, CLAIM_ID, SETTLEMENT_TXN_NO, PAYEE_NAME, "
                        + "PAYMENT_MODE, INSTRUMENT_REF, SETTLED_AMOUNT, SETTLEMENT_DATE, SETTLED_BY, BRANCH_ID) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    ps.setLong(1, settleId);
                    ps.setLong(2, claimId);
                    ps.setString(3, txnNo);
                    ps.setString(4, claim.getClaimantName());
                    ps.setString(5, paymentMode);
                    ps.setString(6, instrumentRef);
                    ps.setBigDecimal(7, MoneyUtil.scale(claim.getApprovedBenefit()));
                    ps.setDate(8, DateUtil.toSqlDate(settlementDate));
                    ps.setString(9, username);
                    ps.setLong(10, branchId);
                    ps.executeUpdate();
                }

                try (PreparedStatement cps = conn.prepareStatement(
                        "UPDATE BL_DEATH_CLAIM SET STATUS = 'SETTLED', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE CLAIM_ID = ?")) {
                    cps.setString(1, username);
                    cps.setLong(2, claimId);
                    cps.executeUpdate();
                }
                try (PreparedStatement pps = conn.prepareStatement(
                        "UPDATE BL_POLICY SET STATUS = 'CLAIM_SETTLED', NEXT_DUE_DATE = NULL, UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                    pps.setString(1, username);
                    pps.setLong(2, claim.getPolicyId());
                    pps.executeUpdate();
                }

                policyDao.insertStatusHistory(conn, claim.getPolicyId(), "CLAIM_PENDING", "CLAIM_SETTLED",
                        "Death claim settled (" + claim.getClaimNo() + ") to " + claim.getClaimantName(),
                        txnNo, username, branchId);
                auditDao.record(conn, "FINANCIAL_POST", "BL_CLAIM_SETTLEMENT", String.valueOf(settleId),
                        txnNo, "APPROVED", "SETTLED (" + claim.getFormattedApprovedBenefit() + ")",
                        "Death claim settled", username, Long.valueOf(branchId));

                conn.commit();
                ClaimSettlement cs = new ClaimSettlement();
                cs.setClaimSettleId(settleId);
                cs.setClaimId(claimId);
                cs.setSettlementTxnNo(txnNo);
                cs.setPayeeName(claim.getClaimantName());
                cs.setPaymentMode(paymentMode);
                cs.setInstrumentRef(instrumentRef);
                cs.setSettledAmount(claim.getApprovedBenefit());
                cs.setSettlementDate(settlementDate);
                cs.setSettledBy(username);
                cs.setBranchId(branchId);
                return cs;
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to settle death claim", ex);
        }
    }

    public List<ClaimDecision> listDecisions(long claimId) {
        String sql = "SELECT * FROM BL_CLAIM_DECISION WHERE CLAIM_ID = ? ORDER BY DECIDED_AT DESC";
        List<ClaimDecision> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClaimDecision d = new ClaimDecision();
                    d.setClaimDecisionId(rs.getLong("CLAIM_DECISION_ID"));
                    d.setClaimId(rs.getLong("CLAIM_ID"));
                    d.setDecisionType(rs.getString("DECISION_TYPE"));
                    d.setAssessedAmount(MoneyUtil.scale(rs.getBigDecimal("ASSESSED_AMOUNT")));
                    d.setDecisionReason(rs.getString("DECISION_REASON"));
                    d.setDecidedBy(rs.getString("DECIDED_BY"));
                    d.setDecidedAt(rs.getTimestamp("DECIDED_AT"));
                    list.add(d);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load claim decisions", ex);
        }
    }

    public ClaimSettlement findSettlementByClaimId(long claimId) {
        String sql = "SELECT * FROM BL_CLAIM_SETTLEMENT WHERE CLAIM_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                ClaimSettlement cs = new ClaimSettlement();
                cs.setClaimSettleId(rs.getLong("CLAIM_SETTLE_ID"));
                cs.setClaimId(rs.getLong("CLAIM_ID"));
                cs.setSettlementTxnNo(rs.getString("SETTLEMENT_TXN_NO"));
                cs.setPayeeName(rs.getString("PAYEE_NAME"));
                cs.setPaymentMode(rs.getString("PAYMENT_MODE"));
                cs.setInstrumentRef(rs.getString("INSTRUMENT_REF"));
                cs.setSettledAmount(MoneyUtil.scale(rs.getBigDecimal("SETTLED_AMOUNT")));
                cs.setSettlementDate(DateUtil.fromSqlDate(rs.getDate("SETTLEMENT_DATE")));
                cs.setSettledBy(rs.getString("SETTLED_BY"));
                cs.setBranchId(rs.getLong("BRANCH_ID"));
                return cs;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load claim settlement", ex);
        }
    }

    private void seedDefaultClaimDocs(Connection conn, long claimId) throws SQLException {
        String[][] docs = {
            {"DEATH_CERT", "Municipal Death Certificate (Original/Certified)", "Y"},
            {"POLICY_BOND", "Original Policy Bond Document", "Y"},
            {"CLAIMANT_ID", "Claimant Identity & Relationship Proof", "Y"},
            {"HOSPITAL_REC", "Medical Attendant / Hospital Treatment Certificate", "N"}
        };
        for (String[] row : docs) {
            long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_CLAIM_DOCUMENT");
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO BL_CLAIM_DOCUMENT (CLAIM_DOC_ID, CLAIM_ID, DOC_CODE, DOC_NAME, IS_MANDATORY, IS_RECEIVED) "
                    + "VALUES (?, ?, ?, ?, ?, 'N')")) {
                ps.setLong(1, id);
                ps.setLong(2, claimId);
                ps.setString(3, row[0]);
                ps.setString(4, row[1]);
                ps.setString(5, row[2]);
                ps.executeUpdate();
            }
        }
    }

    private void insertClaimDecision(Connection conn, long claimId, String type, BigDecimal amount, String reason, String username) throws SQLException {
        long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_CLAIM_DECISION");
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO BL_CLAIM_DECISION (CLAIM_DECISION_ID, CLAIM_ID, DECISION_TYPE, ASSESSED_AMOUNT, DECISION_REASON, DECIDED_BY) "
                + "VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setLong(1, id);
            ps.setLong(2, claimId);
            ps.setString(3, type);
            ps.setBigDecimal(4, MoneyUtil.scale(amount));
            ps.setString(5, reason);
            ps.setString(6, username);
            ps.executeUpdate();
        }
    }

    private DeathClaim mapClaim(ResultSet rs) throws SQLException {
        DeathClaim dc = new DeathClaim();
        dc.setClaimId(rs.getLong("CLAIM_ID"));
        dc.setClaimNo(rs.getString("CLAIM_NO"));
        dc.setPolicyId(rs.getLong("POLICY_ID"));
        dc.setPolicyNo(rs.getString("POLICY_NO"));
        dc.setCustomerName(rs.getString("CUSTOMER_NAME"));
        dc.setIntimationDate(DateUtil.fromSqlDate(rs.getDate("INTIMATION_DATE")));
        dc.setDateOfDeath(DateUtil.fromSqlDate(rs.getDate("DATE_OF_DEATH")));
        dc.setCauseOfDeath(rs.getString("CAUSE_OF_DEATH"));
        dc.setClaimantName(rs.getString("CLAIMANT_NAME"));
        dc.setClaimantRelation(rs.getString("CLAIMANT_RELATION"));
        dc.setClaimantContact(rs.getString("CLAIMANT_CONTACT"));
        dc.setProvisionalBenefit(MoneyUtil.scale(rs.getBigDecimal("PROVISIONAL_BENEFIT")));
        dc.setDeductions(MoneyUtil.scale(rs.getBigDecimal("DEDUCTIONS")));
        dc.setApprovedBenefit(MoneyUtil.scale(rs.getBigDecimal("APPROVED_BENEFIT")));
        dc.setFormulaVersion(rs.getString("FORMULA_VERSION"));
        dc.setContestabilityFlag("Y".equals(rs.getString("CONTESTABILITY_FLAG")));
        dc.setExclusionFlag("Y".equals(rs.getString("EXCLUSION_FLAG")));
        dc.setStatus(rs.getString("STATUS"));
        dc.setRegisteredBy(rs.getString("REGISTERED_BY"));
        dc.setBranchId(rs.getLong("BRANCH_ID"));
        return dc;
    }
}
