package com.blac.lipas.dao;

import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.PolicyNominee;
import com.blac.lipas.model.PolicyStatusHistory;
import com.blac.lipas.model.PremiumSchedule;
import com.blac.lipas.model.ProposalNominee;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.util.PaginatedResult;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PolicyDAO {
    private final SequenceControlDAO seqDao = new SequenceControlDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();

    public PaginatedResult<Policy> search(String policyNo, String customerName, String status, Long branchId, int page, int pageSize) {
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (policyNo != null && !policyNo.trim().isEmpty()) {
            where.append(" AND UPPER(p.POLICY_NO) LIKE ? ");
            params.add("%" + policyNo.trim().toUpperCase() + "%");
        }
        if (customerName != null && !customerName.trim().isEmpty()) {
            where.append(" AND UPPER(c.FULL_NAME) LIKE ? ");
            params.add("%" + customerName.trim().toUpperCase() + "%");
        }
        if (status != null && !status.trim().isEmpty()) {
            where.append(" AND p.STATUS = ? ");
            params.add(status.trim());
        }
        if (branchId != null && branchId.longValue() > 0) {
            where.append(" AND p.BRANCH_ID = ? ");
            params.add(branchId);
        }

        String countSql = "SELECT COUNT(*) FROM BL_POLICY p JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID " + where;
        String dataSql = "SELECT * FROM (SELECT a.*, ROWNUM rn FROM ("
                + "SELECT p.*, prop.PROPOSAL_NO, c.CUSTOMER_NO, c.FULL_NAME AS CUSTOMER_NAME, "
                + "b.BRANCH_CODE, b.BRANCH_NAME, pr.PRODUCT_CODE, pr.PRODUCT_NAME, ag.AGENT_CODE "
                + "FROM BL_POLICY p "
                + "JOIN BL_PROPOSAL prop ON prop.PROPOSAL_ID = p.PROPOSAL_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = p.BRANCH_ID "
                + "JOIN BL_PRODUCT pr ON pr.PRODUCT_ID = p.PRODUCT_ID "
                + "LEFT JOIN BL_AGENT ag ON ag.AGENT_ID = p.AGENT_ID "
                + where + " ORDER BY p.POLICY_ID DESC) a WHERE ROWNUM <= ?) WHERE rn > ?";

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
            List<Policy> items = new ArrayList<>();
            try (PreparedStatement dps = conn.prepareStatement(dataSql)) {
                int idx = 1;
                for (Object param : params) dps.setObject(idx++, param);
                dps.setInt(idx++, maxRow);
                dps.setInt(idx, offset);
                try (ResultSet rs = dps.executeQuery()) {
                    while (rs.next()) items.add(mapPolicy(rs));
                }
            }
            return new PaginatedResult<>(items, page, pageSize, total);
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to search policies", ex);
        }
    }

    public Policy findById(long policyId) {
        String sql = baseSelect() + " WHERE p.POLICY_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, policyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPolicy(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load policy", ex);
        }
    }

    public Policy findByPolicyNo(String policyNo) {
        if (policyNo == null || policyNo.trim().isEmpty()) return null;
        String sql = baseSelect() + " WHERE UPPER(p.POLICY_NO) = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, policyNo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPolicy(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to lookup policy by number", ex);
        }
    }

    public List<Policy> listPoliciesByCustomer(long customerId) {
        String sql = baseSelect() + " WHERE p.CUSTOMER_ID = ? ORDER BY p.POLICY_ID DESC";
        List<Policy> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapPolicy(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load customer policies", ex);
        }
    }

    public Policy issuePolicy(Policy policy, List<PremiumSchedule> schedule, ProposalNominee propNominee, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Lock proposal row and verify READY_FOR_ISSUE
                String lockSql = "SELECT STATUS, PROPOSAL_NO FROM BL_PROPOSAL WHERE PROPOSAL_ID = ? FOR UPDATE";
                String propNo;
                try (PreparedStatement lps = conn.prepareStatement(lockSql)) {
                    lps.setLong(1, policy.getProposalId());
                    try (ResultSet lrs = lps.executeQuery()) {
                        if (!lrs.next()) {
                            throw new BusinessRuleException("Proposal record does not exist.");
                        }
                        String currentStatus = lrs.getString("STATUS");
                        propNo = lrs.getString("PROPOSAL_NO");
                        if (!"READY_FOR_ISSUE".equals(currentStatus)) {
                            throw new BusinessRuleException("Proposal " + propNo + " is in status " + currentStatus + " and cannot be issued.");
                        }
                    }
                }

                long policyId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_POLICY");
                String policyNo = seqDao.nextFormattedNumber(conn, "POLICY");
                String txnNo = seqDao.nextFormattedNumber(conn, "TXN");

                String insPolicy = "INSERT INTO BL_POLICY (POLICY_ID, POLICY_NO, PROPOSAL_ID, CUSTOMER_ID, BRANCH_ID, AGENT_ID, "
                        + "PRODUCT_ID, SUM_ASSURED, POLICY_TERM_YEARS, PPT_YEARS, PREMIUM_FREQUENCY, ENTRY_AGE, RATE_VERSION, "
                        + "RATE_PER_THOUSAND, BASE_PREMIUM, LOADING_AMOUNT, TAX_AMOUNT, MODAL_PREMIUM, COMMENCEMENT_DATE, "
                        + "MATURITY_DATE, NEXT_DUE_DATE, OUTSTANDING_LOAN, STATUS, ISSUED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 'IN_FORCE', ?)";
                try (PreparedStatement ps = conn.prepareStatement(insPolicy)) {
                    ps.setLong(1, policyId);
                    ps.setString(2, policyNo);
                    ps.setLong(3, policy.getProposalId());
                    ps.setLong(4, policy.getCustomerId());
                    ps.setLong(5, policy.getBranchId());
                    if (policy.getAgentId() == null) ps.setNull(6, java.sql.Types.NUMERIC);
                    else ps.setLong(6, policy.getAgentId().longValue());
                    ps.setLong(7, policy.getProductId());
                    ps.setBigDecimal(8, MoneyUtil.scale(policy.getSumAssured()));
                    ps.setInt(9, policy.getPolicyTermYears());
                    ps.setInt(10, policy.getPptYears());
                    ps.setString(11, policy.getPremiumFrequency());
                    ps.setInt(12, policy.getEntryAge());
                    ps.setString(13, policy.getRateVersion());
                    ps.setBigDecimal(14, MoneyUtil.scaleRate(policy.getRatePerThousand()));
                    ps.setBigDecimal(15, MoneyUtil.scale(policy.getBasePremium()));
                    ps.setBigDecimal(16, MoneyUtil.scale(policy.getLoadingAmount()));
                    ps.setBigDecimal(17, MoneyUtil.scale(policy.getTaxAmount()));
                    ps.setBigDecimal(18, MoneyUtil.scale(policy.getModalPremium()));
                    ps.setDate(19, DateUtil.toSqlDate(policy.getCommencementDate()));
                    ps.setDate(20, DateUtil.toSqlDate(policy.getMaturityDate()));
                    ps.setDate(21, DateUtil.toSqlDate(policy.getNextDueDate()));
                    ps.setString(22, username);
                    ps.executeUpdate();
                }

                // Copy nominee to BL_POLICY_NOMINEE
                if (propNominee != null) {
                    long pNomId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_POLICY_NOMINEE");
                    String nomSql = "INSERT INTO BL_POLICY_NOMINEE (POLICY_NOMINEE_ID, POLICY_ID, NOMINEE_NAME, RELATIONSHIP, "
                            + "NOMINEE_DOB, SHARE_PCT, APPOINTEE_NAME, APPOINTEE_REL, IS_ACTIVE, CREATED_BY) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?)";
                    try (PreparedStatement nps = conn.prepareStatement(nomSql)) {
                        nps.setLong(1, pNomId);
                        nps.setLong(2, policyId);
                        nps.setString(3, propNominee.getNomineeName());
                        nps.setString(4, propNominee.getRelationship());
                        nps.setDate(5, DateUtil.toSqlDate(propNominee.getNomineeDob()));
                        nps.setBigDecimal(6, MoneyUtil.scale(propNominee.getSharePct()));
                        nps.setString(7, propNominee.getAppointeeName());
                        nps.setString(8, propNominee.getAppointeeRel());
                        nps.setString(9, username);
                        nps.executeUpdate();
                    }
                }

                // Insert premium schedule rows
                String schedSql = "INSERT INTO BL_PREMIUM_SCHEDULE (SCHEDULE_ID, POLICY_ID, INSTALLMENT_NO, DUE_DATE, "
                        + "BASE_PREMIUM, LOADING_AMOUNT, TAX_AMOUNT, TOTAL_DUE, AMOUNT_PAID, BALANCE_DUE, STATUS) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, ?, 'DUE')";
                try (PreparedStatement sps = conn.prepareStatement(schedSql)) {
                    for (PremiumSchedule row : schedule) {
                        long schedId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PREMIUM_SCHEDULE");
                        sps.setLong(1, schedId);
                        sps.setLong(2, policyId);
                        sps.setInt(3, row.getInstallmentNo());
                        sps.setDate(4, DateUtil.toSqlDate(row.getDueDate()));
                        sps.setBigDecimal(5, MoneyUtil.scale(row.getBasePremium()));
                        sps.setBigDecimal(6, MoneyUtil.scale(row.getLoadingAmount()));
                        sps.setBigDecimal(7, MoneyUtil.scale(row.getTaxAmount()));
                        sps.setBigDecimal(8, MoneyUtil.scale(row.getTotalDue()));
                        sps.setBigDecimal(9, MoneyUtil.scale(row.getTotalDue()));
                        sps.executeUpdate();
                    }
                }

                // Update Proposal to ISSUED + History
                try (PreparedStatement ups = conn.prepareStatement(
                        "UPDATE BL_PROPOSAL SET STATUS = 'ISSUED', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE PROPOSAL_ID = ?")) {
                    ups.setString(1, username);
                    ups.setLong(2, policy.getProposalId());
                    ups.executeUpdate();
                }

                long propHistId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PROPOSAL_HISTORY");
                try (PreparedStatement hps = conn.prepareStatement(
                        "INSERT INTO BL_PROPOSAL_HISTORY (PROP_HIST_ID, PROPOSAL_ID, FROM_STATUS, TO_STATUS, ACTION_NOTE, CHANGED_BY) "
                        + "VALUES (?, ?, 'READY_FOR_ISSUE', 'ISSUED', ?, ?)")) {
                    hps.setLong(1, propHistId);
                    hps.setLong(2, policy.getProposalId());
                    hps.setString(3, "Issued as Policy " + policyNo);
                    hps.setString(4, username);
                    hps.executeUpdate();
                }

                insertStatusHistory(conn, policyId, "PENDING_ISSUE", "IN_FORCE",
                        "Policy issued from proposal " + propNo, txnNo, username, policy.getBranchId());

                // Policy Schedule Document Record
                long docId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_POLICY_DOCUMENT");
                String docRef = seqDao.nextFormattedNumber(conn, "POLICY_DOC");
                try (PreparedStatement dps = conn.prepareStatement(
                        "INSERT INTO BL_POLICY_DOCUMENT (POLICY_DOC_ID, POLICY_ID, DOC_TYPE, DOC_REF_NO, GENERATED_BY) "
                        + "VALUES (?, ?, 'POLICY_SCHEDULE', ?, ?)")) {
                    dps.setLong(1, docId);
                    dps.setLong(2, policyId);
                    dps.setString(3, docRef);
                    dps.setString(4, username);
                    dps.executeUpdate();
                }

                auditDao.record(conn, "CREATE", "BL_POLICY", String.valueOf(policyId), policyNo,
                        "READY_FOR_ISSUE", "IN_FORCE", "Policy issued (" + schedule.size() + " installments scheduled)",
                        username, Long.valueOf(policy.getBranchId()));

                conn.commit();
                policy.setPolicyId(policyId);
                policy.setPolicyNo(policyNo);
                policy.setStatus("IN_FORCE");
                return policy;
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to issue policy", ex);
        }
    }

    public List<PolicyNominee> listNominees(long policyId) {
        String sql = "SELECT * FROM BL_POLICY_NOMINEE WHERE POLICY_ID = ? ORDER BY IS_ACTIVE DESC, POLICY_NOMINEE_ID DESC";
        List<PolicyNominee> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, policyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PolicyNominee n = new PolicyNominee();
                    n.setPolicyNomineeId(rs.getLong("POLICY_NOMINEE_ID"));
                    n.setPolicyId(rs.getLong("POLICY_ID"));
                    n.setNomineeName(rs.getString("NOMINEE_NAME"));
                    n.setRelationship(rs.getString("RELATIONSHIP"));
                    n.setNomineeDob(DateUtil.fromSqlDate(rs.getDate("NOMINEE_DOB")));
                    n.setSharePct(MoneyUtil.scale(rs.getBigDecimal("SHARE_PCT")));
                    n.setAppointeeName(rs.getString("APPOINTEE_NAME"));
                    n.setAppointeeRel(rs.getString("APPOINTEE_REL"));
                    n.setActive("Y".equals(rs.getString("IS_ACTIVE")));
                    list.add(n);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load policy nominees", ex);
        }
    }

    public void changeNominee(long policyId, String policyNo, PolicyNominee newNominee, String reason, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement rps = conn.prepareStatement(
                        "UPDATE BL_POLICY_NOMINEE SET IS_ACTIVE = 'N', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ? AND IS_ACTIVE = 'Y'")) {
                    rps.setString(1, username);
                    rps.setLong(2, policyId);
                    rps.executeUpdate();
                }
                long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_POLICY_NOMINEE");
                try (PreparedStatement ips = conn.prepareStatement(
                        "INSERT INTO BL_POLICY_NOMINEE (POLICY_NOMINEE_ID, POLICY_ID, NOMINEE_NAME, RELATIONSHIP, "
                        + "NOMINEE_DOB, SHARE_PCT, APPOINTEE_NAME, APPOINTEE_REL, IS_ACTIVE, CREATED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?)")) {
                    ips.setLong(1, id);
                    ips.setLong(2, policyId);
                    ips.setString(3, newNominee.getNomineeName().trim());
                    ips.setString(4, newNominee.getRelationship());
                    ips.setDate(5, DateUtil.toSqlDate(newNominee.getNomineeDob()));
                    ips.setBigDecimal(6, MoneyUtil.scale(newNominee.getSharePct()));
                    ips.setString(7, newNominee.getAppointeeName());
                    ips.setString(8, newNominee.getAppointeeRel());
                    ips.setString(9, username);
                    ips.executeUpdate();
                }
                auditDao.record(conn, "UPDATE", "BL_POLICY_NOMINEE", String.valueOf(policyId), policyNo,
                        null, newNominee.getNomineeName() + " (" + newNominee.getRelationship() + ")",
                        reason, username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update policy nominee", ex);
        }
    }

    public List<PolicyStatusHistory> listStatusHistory(long policyId) {
        String sql = "SELECT * FROM BL_POLICY_STATUS_HISTORY WHERE POLICY_ID = ? ORDER BY CHANGED_AT DESC, STATUS_HIST_ID DESC";
        List<PolicyStatusHistory> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, policyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PolicyStatusHistory h = new PolicyStatusHistory();
                    h.setStatusHistId(rs.getLong("STATUS_HIST_ID"));
                    h.setPolicyId(rs.getLong("POLICY_ID"));
                    h.setOldStatus(rs.getString("OLD_STATUS"));
                    h.setNewStatus(rs.getString("NEW_STATUS"));
                    h.setChangeReason(rs.getString("CHANGE_REASON"));
                    h.setRefTxnNo(rs.getString("REF_TXN_NO"));
                    h.setChangedBy(rs.getString("CHANGED_BY"));
                    h.setBranchId(rs.getLong("BRANCH_ID"));
                    h.setChangedAt(rs.getTimestamp("CHANGED_AT"));
                    list.add(h);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load policy status history", ex);
        }
    }

    public void insertStatusHistory(Connection conn, long policyId, String oldStatus, String newStatus,
                                    String reason, String refTxnNo, String changedBy, long branchId) throws SQLException {
        long histId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_POLICY_STATUS_HISTORY");
        String sql = "INSERT INTO BL_POLICY_STATUS_HISTORY (STATUS_HIST_ID, POLICY_ID, OLD_STATUS, NEW_STATUS, "
                + "CHANGE_REASON, REF_TXN_NO, CHANGED_BY, BRANCH_ID) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, histId);
            ps.setLong(2, policyId);
            ps.setString(3, oldStatus);
            ps.setString(4, newStatus);
            ps.setString(5, reason);
            ps.setString(6, refTxnNo);
            ps.setString(7, changedBy);
            ps.setLong(8, branchId);
            ps.executeUpdate();
        }
    }

    private String baseSelect() {
        return "SELECT p.*, prop.PROPOSAL_NO, c.CUSTOMER_NO, c.FULL_NAME AS CUSTOMER_NAME, "
                + "b.BRANCH_CODE, b.BRANCH_NAME, pr.PRODUCT_CODE, pr.PRODUCT_NAME, ag.AGENT_CODE "
                + "FROM BL_POLICY p "
                + "JOIN BL_PROPOSAL prop ON prop.PROPOSAL_ID = p.PROPOSAL_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = p.BRANCH_ID "
                + "JOIN BL_PRODUCT pr ON pr.PRODUCT_ID = p.PRODUCT_ID "
                + "LEFT JOIN BL_AGENT ag ON ag.AGENT_ID = p.AGENT_ID ";
    }

    public static Policy mapPolicy(ResultSet rs) throws SQLException {
        Policy p = new Policy();
        p.setPolicyId(rs.getLong("POLICY_ID"));
        p.setPolicyNo(rs.getString("POLICY_NO"));
        p.setProposalId(rs.getLong("PROPOSAL_ID"));
        p.setProposalNo(rs.getString("PROPOSAL_NO"));
        p.setCustomerId(rs.getLong("CUSTOMER_ID"));
        p.setCustomerNo(rs.getString("CUSTOMER_NO"));
        p.setCustomerName(rs.getString("CUSTOMER_NAME"));
        p.setBranchId(rs.getLong("BRANCH_ID"));
        p.setBranchCode(rs.getString("BRANCH_CODE"));
        p.setBranchName(rs.getString("BRANCH_NAME"));
        long agId = rs.getLong("AGENT_ID");
        p.setAgentId(rs.wasNull() ? null : Long.valueOf(agId));
        p.setAgentCode(rs.getString("AGENT_CODE"));
        p.setProductId(rs.getLong("PRODUCT_ID"));
        p.setProductCode(rs.getString("PRODUCT_CODE"));
        p.setProductName(rs.getString("PRODUCT_NAME"));
        p.setSumAssured(MoneyUtil.scale(rs.getBigDecimal("SUM_ASSURED")));
        p.setPolicyTermYears(rs.getInt("POLICY_TERM_YEARS"));
        p.setPptYears(rs.getInt("PPT_YEARS"));
        p.setPremiumFrequency(rs.getString("PREMIUM_FREQUENCY"));
        p.setEntryAge(rs.getInt("ENTRY_AGE"));
        p.setRateVersion(rs.getString("RATE_VERSION"));
        p.setRatePerThousand(MoneyUtil.scaleRate(rs.getBigDecimal("RATE_PER_THOUSAND")));
        p.setBasePremium(MoneyUtil.scale(rs.getBigDecimal("BASE_PREMIUM")));
        p.setLoadingAmount(MoneyUtil.scale(rs.getBigDecimal("LOADING_AMOUNT")));
        p.setTaxAmount(MoneyUtil.scale(rs.getBigDecimal("TAX_AMOUNT")));
        p.setModalPremium(MoneyUtil.scale(rs.getBigDecimal("MODAL_PREMIUM")));
        p.setCommencementDate(DateUtil.fromSqlDate(rs.getDate("COMMENCEMENT_DATE")));
        p.setMaturityDate(DateUtil.fromSqlDate(rs.getDate("MATURITY_DATE")));
        p.setNextDueDate(DateUtil.fromSqlDate(rs.getDate("NEXT_DUE_DATE")));
        p.setPaidUpToDate(DateUtil.fromSqlDate(rs.getDate("PAID_UP_TO_DATE")));
        p.setOutstandingLoan(MoneyUtil.scale(rs.getBigDecimal("OUTSTANDING_LOAN")));
        p.setStatus(rs.getString("STATUS"));
        p.setLapseDate(DateUtil.fromSqlDate(rs.getDate("LAPSE_DATE")));
        p.setLapseReason(rs.getString("LAPSE_REASON"));
        p.setIssuedBy(rs.getString("ISSUED_BY"));
        return p;
    }
}
