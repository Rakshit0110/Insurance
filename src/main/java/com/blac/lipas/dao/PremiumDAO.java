package com.blac.lipas.dao;

import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.PremiumReceipt;
import com.blac.lipas.model.PremiumSchedule;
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

public class PremiumDAO {
    private final SequenceControlDAO seqDao = new SequenceControlDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();
    private final PolicyDAO policyDao = new PolicyDAO();

    public List<PremiumSchedule> listScheduleByPolicy(long policyId) {
        String sql = "SELECT * FROM BL_PREMIUM_SCHEDULE WHERE POLICY_ID = ? ORDER BY INSTALLMENT_NO";
        List<PremiumSchedule> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, policyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapSchedule(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load premium schedule", ex);
        }
    }

    public List<PremiumSchedule> listDueInstallments(String policyNo, String statusFilter) {
        StringBuilder sql = new StringBuilder(
                "SELECT s.*, p.POLICY_NO FROM BL_PREMIUM_SCHEDULE s JOIN BL_POLICY p ON p.POLICY_ID = s.POLICY_ID "
                + "WHERE s.STATUS IN ('DUE','PART_PAID','OVERDUE') ");
        List<Object> params = new ArrayList<>();
        if (policyNo != null && !policyNo.trim().isEmpty()) {
            sql.append(" AND UPPER(p.POLICY_NO) LIKE ? ");
            params.add("%" + policyNo.trim().toUpperCase() + "%");
        }
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" AND s.STATUS = ? ");
            params.add(statusFilter.trim());
        }
        sql.append(" ORDER BY s.DUE_DATE, s.INSTALLMENT_NO");
        List<PremiumSchedule> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapSchedule(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to search due premiums", ex);
        }
    }

    public List<PremiumReceipt> listReceiptsByPolicy(long policyId) {
        String sql = "SELECT r.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME, b.BRANCH_NAME "
                + "FROM BL_PREMIUM_RECEIPT r "
                + "JOIN BL_POLICY p ON p.POLICY_ID = r.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = r.BRANCH_ID "
                + "WHERE r.POLICY_ID = ? ORDER BY r.RECEIPT_ID DESC";
        List<PremiumReceipt> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, policyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapReceipt(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load premium receipts", ex);
        }
    }

    public PremiumReceipt findReceiptById(long receiptId) {
        String sql = "SELECT r.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME, b.BRANCH_NAME "
                + "FROM BL_PREMIUM_RECEIPT r "
                + "JOIN BL_POLICY p ON p.POLICY_ID = r.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = r.BRANCH_ID "
                + "WHERE r.RECEIPT_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, receiptId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapReceipt(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load receipt", ex);
        }
    }

    public BigDecimal sumPaidPremiums(long policyId) {
        String sql = "SELECT NVL(SUM(AMOUNT_RECEIVED), 0) FROM BL_PREMIUM_RECEIPT WHERE POLICY_ID = ? AND STATUS = 'POSTED'";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, policyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? MoneyUtil.scale(rs.getBigDecimal(1)) : MoneyUtil.ZERO;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to sum paid premiums", ex);
        }
    }

    public PremiumReceipt collectPremium(long policyId, String policyNo, LocalDate collectionDate,
            String paymentMode, String instrumentNo, LocalDate instrumentDate, String bankName,
            BigDecimal amount, boolean allowPartial, String idempotencyKey, String username, long branchId) {

        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Idempotency check
                try (PreparedStatement ips = conn.prepareStatement(
                        "SELECT RECEIPT_ID FROM BL_PREMIUM_RECEIPT WHERE IDEMPOTENCY_KEY = ?")) {
                    ips.setString(1, idempotencyKey);
                    try (ResultSet irs = ips.executeQuery()) {
                        if (irs.next()) {
                            throw new BusinessRuleException("Duplicate payment submission detected (Idempotency key already posted).");
                        }
                    }
                }

                // Lock policy row and validate status
                String currentStatus;
                try (PreparedStatement lps = conn.prepareStatement(
                        "SELECT STATUS FROM BL_POLICY WHERE POLICY_ID = ? FOR UPDATE")) {
                    lps.setLong(1, policyId);
                    try (ResultSet lrs = lps.executeQuery()) {
                        if (!lrs.next()) {
                            throw new BusinessRuleException("Policy not found: " + policyNo);
                        }
                        currentStatus = lrs.getString("STATUS");
                    }
                }
                if (!("IN_FORCE".equals(currentStatus) || "PREMIUM_DUE".equals(currentStatus) || "GRACE_PERIOD".equals(currentStatus))) {
                    throw new BusinessRuleException("Policy " + policyNo + " in status " + currentStatus + " cannot accept regular premium collection.");
                }

                // Lock eligible unpaid installments oldest first
                List<PremiumSchedule> openInstallments = new ArrayList<>();
                try (PreparedStatement sps = conn.prepareStatement(
                        "SELECT * FROM BL_PREMIUM_SCHEDULE WHERE POLICY_ID = ? AND STATUS IN ('OVERDUE','PART_PAID','DUE') "
                        + "ORDER BY DUE_DATE ASC, INSTALLMENT_NO ASC FOR UPDATE")) {
                    sps.setLong(1, policyId);
                    try (ResultSet srs = sps.executeQuery()) {
                        while (srs.next()) openInstallments.add(mapSchedule(srs));
                    }
                }
                if (openInstallments.isEmpty()) {
                    throw new BusinessRuleException("No open due installments remain on policy " + policyNo);
                }

                BigDecimal totalOutstanding = MoneyUtil.ZERO;
                for (PremiumSchedule s : openInstallments) {
                    totalOutstanding = MoneyUtil.add(totalOutstanding, s.getBalanceDue());
                }
                if (amount.compareTo(totalOutstanding) > 0) {
                    throw new BusinessRuleException("Collection amount " + MoneyUtil.formatInr(amount)
                            + " exceeds total scheduled balance due " + MoneyUtil.formatInr(totalOutstanding));
                }

                PremiumSchedule oldest = openInstallments.get(0);
                if (!allowPartial && amount.compareTo(oldest.getBalanceDue()) < 0) {
                    throw new BusinessRuleException("Partial premium collection is disabled for this product. Minimum amount due for installment #"
                            + oldest.getInstallmentNo() + " is " + MoneyUtil.formatInr(oldest.getBalanceDue()));
                }

                long receiptId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PREMIUM_RECEIPT");
                String receiptNo = seqDao.nextFormattedNumber(conn, "RECEIPT");
                String txnRefNo = seqDao.nextFormattedNumber(conn, "TXN");

                String insReceipt = "INSERT INTO BL_PREMIUM_RECEIPT (RECEIPT_ID, RECEIPT_NO, TXN_REF_NO, IDEMPOTENCY_KEY, "
                        + "POLICY_ID, BRANCH_ID, COLLECTION_DATE, PAYMENT_MODE, INSTRUMENT_NO, INSTRUMENT_DATE, BANK_NAME, "
                        + "AMOUNT_RECEIVED, RECEIPT_TYPE, STATUS, COLLECTED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'REGULAR', 'POSTED', ?)";
                try (PreparedStatement rps = conn.prepareStatement(insReceipt)) {
                    rps.setLong(1, receiptId);
                    rps.setString(2, receiptNo);
                    rps.setString(3, txnRefNo);
                    rps.setString(4, idempotencyKey);
                    rps.setLong(5, policyId);
                    rps.setLong(6, branchId);
                    rps.setDate(7, DateUtil.toSqlDate(collectionDate));
                    rps.setString(8, paymentMode);
                    rps.setString(9, instrumentNo);
                    rps.setDate(10, DateUtil.toSqlDate(instrumentDate));
                    rps.setString(11, bankName);
                    rps.setBigDecimal(12, MoneyUtil.scale(amount));
                    rps.setString(13, username);
                    rps.executeUpdate();
                }

                // Allocate oldest first
                BigDecimal remaining = MoneyUtil.scale(amount);
                LocalDate latestPaidDueDate = null;
                for (PremiumSchedule inst : openInstallments) {
                    if (remaining.compareTo(MoneyUtil.ZERO) <= 0) break;
                    BigDecimal allocAmt = remaining.compareTo(inst.getBalanceDue()) >= 0 ? inst.getBalanceDue() : remaining;
                    BigDecimal newPaid = MoneyUtil.add(inst.getAmountPaid(), allocAmt);
                    BigDecimal newBalance = MoneyUtil.subtract(inst.getTotalDue(), newPaid);
                    String newInstStatus = newBalance.compareTo(MoneyUtil.ZERO) == 0 ? "PAID" : "PART_PAID";

                    long allocId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PREMIUM_ALLOCATION");
                    try (PreparedStatement aps = conn.prepareStatement(
                            "INSERT INTO BL_PREMIUM_ALLOCATION (ALLOCATION_ID, RECEIPT_ID, SCHEDULE_ID, ALLOCATED_AMOUNT) VALUES (?, ?, ?, ?)")) {
                        aps.setLong(1, allocId);
                        aps.setLong(2, receiptId);
                        aps.setLong(3, inst.getScheduleId());
                        aps.setBigDecimal(4, allocAmt);
                        aps.executeUpdate();
                    }

                    try (PreparedStatement ups = conn.prepareStatement(
                            "UPDATE BL_PREMIUM_SCHEDULE SET AMOUNT_PAID = ?, BALANCE_DUE = ?, STATUS = ?, "
                            + "PAID_DATE = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE SCHEDULE_ID = ?")) {
                        ups.setBigDecimal(1, newPaid);
                        ups.setBigDecimal(2, newBalance);
                        ups.setString(3, newInstStatus);
                        ups.setDate(4, "PAID".equals(newInstStatus) ? DateUtil.toSqlDate(collectionDate) : null);
                        ups.setLong(5, inst.getScheduleId());
                        ups.executeUpdate();
                    }

                    if ("PAID".equals(newInstStatus)) {
                        latestPaidDueDate = inst.getDueDate();
                    }
                    remaining = MoneyUtil.subtract(remaining, allocAmt);
                }

                // Determine next due date and whether policy returns to IN_FORCE
                LocalDate nextDueDate = null;
                boolean hasOverdueRemaining = false;
                try (PreparedStatement nps = conn.prepareStatement(
                        "SELECT DUE_DATE, STATUS FROM BL_PREMIUM_SCHEDULE WHERE POLICY_ID = ? AND STATUS IN ('DUE','PART_PAID','OVERDUE') ORDER BY DUE_DATE ASC")) {
                    nps.setLong(1, policyId);
                    try (ResultSet nrs = nps.executeQuery()) {
                        while (nrs.next()) {
                            if (nextDueDate == null) nextDueDate = DateUtil.fromSqlDate(nrs.getDate("DUE_DATE"));
                            if ("OVERDUE".equals(nrs.getString("STATUS"))) hasOverdueRemaining = true;
                        }
                    }
                }

                String newPolicyStatus = hasOverdueRemaining ? currentStatus : "IN_FORCE";
                try (PreparedStatement pps = conn.prepareStatement(
                        "UPDATE BL_POLICY SET STATUS = ?, NEXT_DUE_DATE = ?, PAID_UP_TO_DATE = NVL(?, PAID_UP_TO_DATE), "
                        + "UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                    pps.setString(1, newPolicyStatus);
                    pps.setDate(2, DateUtil.toSqlDate(nextDueDate));
                    pps.setDate(3, DateUtil.toSqlDate(latestPaidDueDate));
                    pps.setString(4, username);
                    pps.setLong(5, policyId);
                    pps.executeUpdate();
                }

                if (!newPolicyStatus.equals(currentStatus)) {
                    policyDao.insertStatusHistory(conn, policyId, currentStatus, newPolicyStatus,
                            "Premium collected via receipt " + receiptNo, txnRefNo, username, branchId);
                }
                auditDao.record(conn, "FINANCIAL_POST", "BL_PREMIUM_RECEIPT", String.valueOf(receiptId), receiptNo,
                        null, "Amount=" + amount + ", Mode=" + paymentMode,
                        "Premium collection posted for " + policyNo, username, Long.valueOf(branchId));

                conn.commit();
                return findReceiptById(receiptId);
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to post premium collection", ex);
        }
    }

    public String reverseReceipt(long receiptId, String reason, String username, String approver, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long policyId;
                BigDecimal amount;
                String receiptNo;
                String status;
                try (PreparedStatement lps = conn.prepareStatement(
                        "SELECT POLICY_ID, AMOUNT_RECEIVED, RECEIPT_NO, STATUS FROM BL_PREMIUM_RECEIPT WHERE RECEIPT_ID = ? FOR UPDATE")) {
                    lps.setLong(1, receiptId);
                    try (ResultSet rs = lps.executeQuery()) {
                        if (!rs.next()) {
                            throw new BusinessRuleException("Receipt ID not found.");
                        }
                        policyId = rs.getLong("POLICY_ID");
                        amount = MoneyUtil.scale(rs.getBigDecimal("AMOUNT_RECEIVED"));
                        receiptNo = rs.getString("RECEIPT_NO");
                        status = rs.getString("STATUS");
                    }
                }
                if (!"POSTED".equals(status)) {
                    throw new BusinessRuleException("Receipt " + receiptNo + " is already in status " + status + ".");
                }

                // Reverse each allocation on schedule rows
                try (PreparedStatement aps = conn.prepareStatement(
                        "SELECT SCHEDULE_ID, ALLOCATED_AMOUNT FROM BL_PREMIUM_ALLOCATION WHERE RECEIPT_ID = ?")) {
                    aps.setLong(1, receiptId);
                    try (ResultSet ars = aps.executeQuery()) {
                        while (ars.next()) {
                            long schedId = ars.getLong("SCHEDULE_ID");
                            BigDecimal alloc = MoneyUtil.scale(ars.getBigDecimal("ALLOCATED_AMOUNT"));
                            try (PreparedStatement ups = conn.prepareStatement(
                                    "UPDATE BL_PREMIUM_SCHEDULE SET AMOUNT_PAID = AMOUNT_PAID - ?, "
                                    + "BALANCE_DUE = BALANCE_DUE + ?, "
                                    + "STATUS = CASE WHEN (AMOUNT_PAID - ?) <= 0 THEN 'DUE' ELSE 'PART_PAID' END, "
                                    + "PAID_DATE = NULL, UPDATED_AT = CURRENT_TIMESTAMP WHERE SCHEDULE_ID = ?")) {
                                ups.setBigDecimal(1, alloc);
                                ups.setBigDecimal(2, alloc);
                                ups.setBigDecimal(3, alloc);
                                ups.setLong(4, schedId);
                                ups.executeUpdate();
                            }
                        }
                    }
                }

                try (PreparedStatement rps = conn.prepareStatement(
                        "UPDATE BL_PREMIUM_RECEIPT SET STATUS = 'REVERSED' WHERE RECEIPT_ID = ?")) {
                    rps.setLong(1, receiptId);
                    rps.executeUpdate();
                }

                long revId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PREMIUM_REVERSAL");
                String revTxnNo = seqDao.nextFormattedNumber(conn, "TXN");
                try (PreparedStatement irp = conn.prepareStatement(
                        "INSERT INTO BL_PREMIUM_REVERSAL (REVERSAL_ID, REVERSAL_TXN_NO, RECEIPT_ID, POLICY_ID, REVERSAL_AMOUNT, REVERSAL_REASON, REVERSED_BY, APPROVED_BY, BRANCH_ID) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    irp.setLong(1, revId);
                    irp.setString(2, revTxnNo);
                    irp.setLong(3, receiptId);
                    irp.setLong(4, policyId);
                    irp.setBigDecimal(5, amount);
                    irp.setString(6, reason);
                    irp.setString(7, username);
                    irp.setString(8, approver);
                    irp.setLong(9, branchId);
                    irp.executeUpdate();
                }

                auditDao.record(conn, "REVERSAL", "BL_PREMIUM_RECEIPT", String.valueOf(receiptId), receiptNo,
                        "POSTED", "REVERSED (" + revTxnNo + ")", reason, username, Long.valueOf(branchId));
                conn.commit();
                return revTxnNo;
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to reverse premium receipt", ex);
        }
    }

    private PremiumSchedule mapSchedule(ResultSet rs) throws SQLException {
        PremiumSchedule s = new PremiumSchedule();
        s.setScheduleId(rs.getLong("SCHEDULE_ID"));
        s.setPolicyId(rs.getLong("POLICY_ID"));
        s.setInstallmentNo(rs.getInt("INSTALLMENT_NO"));
        s.setDueDate(DateUtil.fromSqlDate(rs.getDate("DUE_DATE")));
        s.setBasePremium(MoneyUtil.scale(rs.getBigDecimal("BASE_PREMIUM")));
        s.setLoadingAmount(MoneyUtil.scale(rs.getBigDecimal("LOADING_AMOUNT")));
        s.setTaxAmount(MoneyUtil.scale(rs.getBigDecimal("TAX_AMOUNT")));
        s.setTotalDue(MoneyUtil.scale(rs.getBigDecimal("TOTAL_DUE")));
        s.setAmountPaid(MoneyUtil.scale(rs.getBigDecimal("AMOUNT_PAID")));
        s.setBalanceDue(MoneyUtil.scale(rs.getBigDecimal("BALANCE_DUE")));
        s.setStatus(rs.getString("STATUS"));
        s.setPaidDate(DateUtil.fromSqlDate(rs.getDate("PAID_DATE")));
        return s;
    }

    private PremiumReceipt mapReceipt(ResultSet rs) throws SQLException {
        PremiumReceipt r = new PremiumReceipt();
        r.setReceiptId(rs.getLong("RECEIPT_ID"));
        r.setReceiptNo(rs.getString("RECEIPT_NO"));
        r.setTxnRefNo(rs.getString("TXN_REF_NO"));
        r.setIdempotencyKey(rs.getString("IDEMPOTENCY_KEY"));
        r.setPolicyId(rs.getLong("POLICY_ID"));
        r.setPolicyNo(rs.getString("POLICY_NO"));
        r.setCustomerName(rs.getString("CUSTOMER_NAME"));
        r.setBranchId(rs.getLong("BRANCH_ID"));
        r.setBranchName(rs.getString("BRANCH_NAME"));
        r.setCollectionDate(DateUtil.fromSqlDate(rs.getDate("COLLECTION_DATE")));
        r.setPaymentMode(rs.getString("PAYMENT_MODE"));
        r.setInstrumentNo(rs.getString("INSTRUMENT_NO"));
        r.setInstrumentDate(DateUtil.fromSqlDate(rs.getDate("INSTRUMENT_DATE")));
        r.setBankName(rs.getString("BANK_NAME"));
        r.setAmountReceived(MoneyUtil.scale(rs.getBigDecimal("AMOUNT_RECEIVED")));
        r.setReceiptType(rs.getString("RECEIPT_TYPE"));
        r.setStatus(rs.getString("STATUS"));
        r.setCollectedBy(rs.getString("COLLECTED_BY"));
        return r;
    }
}
