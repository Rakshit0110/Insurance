package com.blac.lipas.dao;

import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.Policy;
import com.blac.lipas.model.PremiumReceipt;
import com.blac.lipas.model.RevivalRequest;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServicingDAO {
    private final SequenceControlDAO seqDao = new SequenceControlDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();
    private final PolicyDAO policyDao = new PolicyDAO();
    private final PremiumDAO premiumDao = new PremiumDAO();

    public List<Policy> listLapsedOrGracePolicies(String statusFilter) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, prop.PROPOSAL_NO, c.CUSTOMER_NO, c.FULL_NAME AS CUSTOMER_NAME, "
                + "b.BRANCH_CODE, b.BRANCH_NAME, pr.PRODUCT_CODE, pr.PRODUCT_NAME, ag.AGENT_CODE "
                + "FROM BL_POLICY p "
                + "JOIN BL_PROPOSAL prop ON prop.PROPOSAL_ID = p.PROPOSAL_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = p.BRANCH_ID "
                + "JOIN BL_PRODUCT pr ON pr.PRODUCT_ID = p.PRODUCT_ID "
                + "LEFT JOIN BL_AGENT ag ON ag.AGENT_ID = p.AGENT_ID ");
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" WHERE p.STATUS = ? ");
        } else {
            sql.append(" WHERE p.STATUS IN ('PREMIUM_DUE','GRACE_PERIOD','LAPSED','REVIVAL_PENDING') ");
        }
        sql.append(" ORDER BY p.LAPSE_DATE DESC NULLS LAST, p.NEXT_DUE_DATE ASC");
        List<Policy> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (statusFilter != null && !statusFilter.trim().isEmpty()) {
                ps.setString(1, statusFilter.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(PolicyDAO.mapPolicy(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load lapse worklist", ex);
        }
    }

    public RevivalRequest createRevivalRequest(RevivalRequest req, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long revId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_REVIVAL_REQUEST");
                String revRef = seqDao.nextFormattedNumber(conn, "REVIVAL");
                String sql = "INSERT INTO BL_REVIVAL_REQUEST (REVIVAL_ID, REVIVAL_REF_NO, POLICY_ID, REQUEST_DATE, "
                        + "OVERDUE_INSTALLMENTS, OVERDUE_PREMIUM_AMT, INTEREST_RATE_PCT, LATE_FEE_INTEREST, TOTAL_REVIVAL_DUE, "
                        + "HEALTH_DECL_RECD, UW_REVIEW_REQUIRED, STATUS, REQUESTED_BY, BRANCH_ID) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING_APPROVAL', ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, revId);
                    ps.setString(2, revRef);
                    ps.setLong(3, req.getPolicyId());
                    ps.setDate(4, DateUtil.toSqlDate(req.getRequestDate()));
                    ps.setInt(5, req.getOverdueInstallments());
                    ps.setBigDecimal(6, MoneyUtil.scale(req.getOverduePremiumAmt()));
                    ps.setBigDecimal(7, MoneyUtil.scale(req.getInterestRatePct()));
                    ps.setBigDecimal(8, MoneyUtil.scale(req.getLateFeeInterest()));
                    ps.setBigDecimal(9, MoneyUtil.scale(req.getTotalRevivalDue()));
                    ps.setString(10, req.isHealthDeclReceived() ? "Y" : "N");
                    ps.setString(11, req.isUwReviewRequired() ? "Y" : "N");
                    ps.setString(12, username);
                    ps.setLong(13, req.getBranchId());
                    ps.executeUpdate();
                }

                try (PreparedStatement ups = conn.prepareStatement(
                        "UPDATE BL_POLICY SET STATUS = 'REVIVAL_PENDING', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                    ups.setString(1, username);
                    ups.setLong(2, req.getPolicyId());
                    ups.executeUpdate();
                }
                policyDao.insertStatusHistory(conn, req.getPolicyId(), "LAPSED", "REVIVAL_PENDING",
                        "Revival request " + revRef + " submitted", revRef, username, req.getBranchId());
                auditDao.record(conn, "CREATE", "BL_REVIVAL_REQUEST", String.valueOf(revId), revRef,
                        "LAPSED", "REVIVAL_PENDING", "Revival application registered", username, Long.valueOf(req.getBranchId()));
                conn.commit();
                req.setRevivalId(revId);
                req.setRevivalRefNo(revRef);
                req.setStatus("PENDING_APPROVAL");
                return req;
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to create revival request", ex);
        }
    }

    public List<RevivalRequest> listRevivals(String statusFilter) {
        StringBuilder sql = new StringBuilder(
                "SELECT r.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME FROM BL_REVIVAL_REQUEST r "
                + "JOIN BL_POLICY p ON p.POLICY_ID = r.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID ");
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" WHERE r.STATUS = ? ");
        }
        sql.append(" ORDER BY r.REVIVAL_ID DESC");
        List<RevivalRequest> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (statusFilter != null && !statusFilter.trim().isEmpty()) ps.setString(1, statusFilter.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRevival(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list revival requests", ex);
        }
    }

    public RevivalRequest findRevivalById(long revivalId) {
        String sql = "SELECT r.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME FROM BL_REVIVAL_REQUEST r "
                + "JOIN BL_POLICY p ON p.POLICY_ID = r.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID WHERE r.REVIVAL_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, revivalId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRevival(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load revival request", ex);
        }
    }

    public void decideRevival(long revivalId, boolean approve, String remarks, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                RevivalRequest rev = findRevivalById(revivalId);
                if (rev == null) throw new BusinessRuleException("Revival request not found.");
                if (!"PENDING_APPROVAL".equals(rev.getStatus())) {
                    throw new BusinessRuleException("Revival request is already in status " + rev.getStatus());
                }
                String newStatus = approve ? "APPROVED" : "REJECTED";
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE BL_REVIVAL_REQUEST SET STATUS = ?, APPROVED_BY = ?, APPROVAL_REMARKS = ?, APPROVED_AT = CURRENT_TIMESTAMP WHERE REVIVAL_ID = ?")) {
                    ps.setString(1, newStatus);
                    ps.setString(2, username);
                    ps.setString(3, remarks);
                    ps.setLong(4, revivalId);
                    ps.executeUpdate();
                }
                if (!approve) {
                    try (PreparedStatement pps = conn.prepareStatement(
                            "UPDATE BL_POLICY SET STATUS = 'LAPSED', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                        pps.setString(1, username);
                        pps.setLong(2, rev.getPolicyId());
                        pps.executeUpdate();
                    }
                    policyDao.insertStatusHistory(conn, rev.getPolicyId(), "REVIVAL_PENDING", "LAPSED",
                            "Revival rejected: " + remarks, rev.getRevivalRefNo(), username, branchId);
                }
                auditDao.record(conn, "STATUS_CHANGE", "BL_REVIVAL_REQUEST", String.valueOf(revivalId),
                        rev.getRevivalRefNo(), "PENDING_APPROVAL", newStatus, remarks, username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to decide revival", ex);
        }
    }

    public PremiumReceipt completeRevivalPayment(long revivalId, LocalDate paymentDate, String paymentMode,
            String instrumentNo, String bankName, String idempotencyKey, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                RevivalRequest rev = findRevivalById(revivalId);
                if (rev == null) throw new BusinessRuleException("Revival request not found.");
                if (!"APPROVED".equals(rev.getStatus())) {
                    throw new BusinessRuleException("Revival payment can only be posted after approval. Current status: " + rev.getStatus());
                }

                long receiptId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PREMIUM_RECEIPT");
                String receiptNo = seqDao.nextFormattedNumber(conn, "RECEIPT");
                String txnNo = seqDao.nextFormattedNumber(conn, "TXN");

                try (PreparedStatement rps = conn.prepareStatement(
                        "INSERT INTO BL_PREMIUM_RECEIPT (RECEIPT_ID, RECEIPT_NO, TXN_REF_NO, IDEMPOTENCY_KEY, POLICY_ID, "
                        + "BRANCH_ID, COLLECTION_DATE, PAYMENT_MODE, INSTRUMENT_NO, BANK_NAME, AMOUNT_RECEIVED, RECEIPT_TYPE, STATUS, COLLECTED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'REVIVAL', 'POSTED', ?)")) {
                    rps.setLong(1, receiptId);
                    rps.setString(2, receiptNo);
                    rps.setString(3, txnNo);
                    rps.setString(4, idempotencyKey);
                    rps.setLong(5, rev.getPolicyId());
                    rps.setLong(6, branchId);
                    rps.setDate(7, DateUtil.toSqlDate(paymentDate));
                    rps.setString(8, paymentMode);
                    rps.setString(9, instrumentNo);
                    rps.setString(10, bankName);
                    rps.setBigDecimal(11, MoneyUtil.scale(rev.getTotalRevivalDue()));
                    rps.setString(12, username);
                    rps.executeUpdate();
                }

                // Mark overdue schedule installments PAID
                try (PreparedStatement sps = conn.prepareStatement(
                        "UPDATE BL_PREMIUM_SCHEDULE SET AMOUNT_PAID = TOTAL_DUE, BALANCE_DUE = 0, STATUS = 'PAID', "
                        + "PAID_DATE = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ? AND STATUS IN ('OVERDUE','PART_PAID')")) {
                    sps.setDate(1, DateUtil.toSqlDate(paymentDate));
                    sps.setLong(2, rev.getPolicyId());
                    sps.executeUpdate();
                }

                long rPayId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_REVIVAL_PAYMENT");
                try (PreparedStatement pps = conn.prepareStatement(
                        "INSERT INTO BL_REVIVAL_PAYMENT (REVIVAL_PAY_ID, REVIVAL_ID, RECEIPT_ID, PRINCIPAL_PAID, INTEREST_PAID, TOTAL_PAID) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")) {
                    pps.setLong(1, rPayId);
                    pps.setLong(2, revivalId);
                    pps.setLong(3, receiptId);
                    pps.setBigDecimal(4, MoneyUtil.scale(rev.getOverduePremiumAmt()));
                    pps.setBigDecimal(5, MoneyUtil.scale(rev.getLateFeeInterest()));
                    pps.setBigDecimal(6, MoneyUtil.scale(rev.getTotalRevivalDue()));
                    pps.executeUpdate();
                }

                try (PreparedStatement ur = conn.prepareStatement(
                        "UPDATE BL_REVIVAL_REQUEST SET STATUS = 'COMPLETED' WHERE REVIVAL_ID = ?")) {
                    ur.setLong(1, revivalId);
                    ur.executeUpdate();
                }

                // Restore policy to IN_FORCE
                try (PreparedStatement up = conn.prepareStatement(
                        "UPDATE BL_POLICY SET STATUS = 'IN_FORCE', LAPSE_DATE = NULL, LAPSE_REASON = NULL, "
                        + "PAID_UP_TO_DATE = ?, UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                    up.setDate(1, DateUtil.toSqlDate(paymentDate));
                    up.setString(2, username);
                    up.setLong(3, rev.getPolicyId());
                    up.executeUpdate();
                }

                policyDao.insertStatusHistory(conn, rev.getPolicyId(), "REVIVAL_PENDING", "IN_FORCE",
                        "Policy revived upon payment of " + rev.getFormattedTotalRevivalDue() + " (Receipt " + receiptNo + ")",
                        txnNo, username, branchId);
                auditDao.record(conn, "FINANCIAL_POST", "BL_REVIVAL_PAYMENT", String.valueOf(rPayId),
                        receiptNo, "REVIVAL_PENDING", "IN_FORCE", "Revival completed", username, Long.valueOf(branchId));

                conn.commit();
                return premiumDao.findReceiptById(receiptId);
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to complete revival payment", ex);
        }
    }

    private RevivalRequest mapRevival(ResultSet rs) throws SQLException {
        RevivalRequest r = new RevivalRequest();
        r.setRevivalId(rs.getLong("REVIVAL_ID"));
        r.setRevivalRefNo(rs.getString("REVIVAL_REF_NO"));
        r.setPolicyId(rs.getLong("POLICY_ID"));
        r.setPolicyNo(rs.getString("POLICY_NO"));
        r.setCustomerName(rs.getString("CUSTOMER_NAME"));
        r.setRequestDate(DateUtil.fromSqlDate(rs.getDate("REQUEST_DATE")));
        r.setOverdueInstallments(rs.getInt("OVERDUE_INSTALLMENTS"));
        r.setOverduePremiumAmt(MoneyUtil.scale(rs.getBigDecimal("OVERDUE_PREMIUM_AMT")));
        r.setInterestRatePct(MoneyUtil.scale(rs.getBigDecimal("INTEREST_RATE_PCT")));
        r.setLateFeeInterest(MoneyUtil.scale(rs.getBigDecimal("LATE_FEE_INTEREST")));
        r.setTotalRevivalDue(MoneyUtil.scale(rs.getBigDecimal("TOTAL_REVIVAL_DUE")));
        r.setHealthDeclReceived("Y".equals(rs.getString("HEALTH_DECL_RECD")));
        r.setUwReviewRequired("Y".equals(rs.getString("UW_REVIEW_REQUIRED")));
        r.setStatus(rs.getString("STATUS"));
        r.setRequestedBy(rs.getString("REQUESTED_BY"));
        r.setApprovedBy(rs.getString("APPROVED_BY"));
        r.setApprovalRemarks(rs.getString("APPROVAL_REMARKS"));
        r.setBranchId(rs.getLong("BRANCH_ID"));
        return r;
    }
}
