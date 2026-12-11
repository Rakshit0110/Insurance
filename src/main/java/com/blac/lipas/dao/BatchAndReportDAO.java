package com.blac.lipas.dao;

import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.BatchError;
import com.blac.lipas.model.BatchRun;
import com.blac.lipas.model.ReportRow;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides Batch Run logging and operational report queries.
 */
public class BatchAndReportDAO {

    public long startBatchRun(String jobName, LocalDate businessDate, String initiatedBy) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_BATCH_RUN");
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO BL_BATCH_RUN (BATCH_RUN_ID, JOB_NAME, BUSINESS_DATE, START_TIME, INITIATED_BY, STATUS) "
                    + "VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?, 'RUNNING')")) {
                ps.setLong(1, id);
                ps.setString(2, jobName);
                ps.setDate(3, DateUtil.toSqlDate(businessDate));
                ps.setString(4, initiatedBy);
                ps.executeUpdate();
            }
            return id;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to start batch run log", ex);
        }
    }

    public void finishBatchRun(long batchRunId, int read, int processed, int skipped, int failed, String status, String summary) {
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE BL_BATCH_RUN SET END_TIME = CURRENT_TIMESTAMP, RECORDS_READ = ?, RECORDS_PROCESSED = ?, "
                     + "RECORDS_SKIPPED = ?, RECORDS_FAILED = ?, STATUS = ?, SUMMARY_MESSAGE = ? WHERE BATCH_RUN_ID = ?")) {
            ps.setInt(1, read);
            ps.setInt(2, processed);
            ps.setInt(3, skipped);
            ps.setInt(4, failed);
            ps.setString(5, status);
            ps.setString(6, summary);
            ps.setLong(7, batchRunId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to finalize batch run log", ex);
        }
    }

    public void logBatchError(long batchRunId, String recordRef, String errorCode, String errorMessage) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            long errId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_BATCH_ERROR");
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO BL_BATCH_ERROR (BATCH_ERROR_ID, BATCH_RUN_ID, RECORD_REF, ERROR_CODE, ERROR_MESSAGE) VALUES (?, ?, ?, ?, ?)")) {
                ps.setLong(1, errId);
                ps.setLong(2, batchRunId);
                ps.setString(3, recordRef);
                ps.setString(4, errorCode);
                ps.setString(5, errorMessage != null && errorMessage.length() > 490 ? errorMessage.substring(0, 490) : errorMessage);
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to log batch error", ex);
        }
    }

    public List<BatchRun> listRecentBatchRuns() {
        String sql = "SELECT * FROM BL_BATCH_RUN ORDER BY BATCH_RUN_ID DESC";
        List<BatchRun> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BatchRun br = new BatchRun();
                br.setBatchRunId(rs.getLong("BATCH_RUN_ID"));
                br.setJobName(rs.getString("JOB_NAME"));
                br.setBusinessDate(DateUtil.fromSqlDate(rs.getDate("BUSINESS_DATE")));
                br.setStartTime(rs.getTimestamp("START_TIME"));
                br.setEndTime(rs.getTimestamp("END_TIME"));
                br.setInitiatedBy(rs.getString("INITIATED_BY"));
                br.setRecordsRead(rs.getInt("RECORDS_READ"));
                br.setRecordsProcessed(rs.getInt("RECORDS_PROCESSED"));
                br.setRecordsSkipped(rs.getInt("RECORDS_SKIPPED"));
                br.setRecordsFailed(rs.getInt("RECORDS_FAILED"));
                br.setStatus(rs.getString("STATUS"));
                br.setSummaryMessage(rs.getString("SUMMARY_MESSAGE"));
                list.add(br);
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load batch run history", ex);
        }
    }

    public List<BatchError> listBatchErrors(long batchRunId) {
        String sql = "SELECT * FROM BL_BATCH_ERROR WHERE BATCH_RUN_ID = ? ORDER BY BATCH_ERROR_ID";
        List<BatchError> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, batchRunId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BatchError e = new BatchError();
                    e.setBatchErrorId(rs.getLong("BATCH_ERROR_ID"));
                    e.setBatchRunId(rs.getLong("BATCH_RUN_ID"));
                    e.setRecordRef(rs.getString("RECORD_REF"));
                    e.setErrorCode(rs.getString("ERROR_CODE"));
                    e.setErrorMessage(rs.getString("ERROR_MESSAGE"));
                    e.setLoggedAt(rs.getTimestamp("LOGGED_AT"));
                    list.add(e);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load batch errors", ex);
        }
    }

    // ---- 10 OPERATIONAL REPORTS ----
    public List<ReportRow> dailyPremiumCollectionReport(LocalDate fromDate, LocalDate toDate, Long branchId) {
        StringBuilder sql = new StringBuilder(
                "SELECT r.RECEIPT_NO, r.TXN_REF_NO, p.POLICY_NO, c.FULL_NAME, r.PAYMENT_MODE, r.COLLECTION_DATE, r.STATUS, r.AMOUNT_RECEIVED, b.BRANCH_CODE "
                + "FROM BL_PREMIUM_RECEIPT r "
                + "JOIN BL_POLICY p ON p.POLICY_ID = r.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = r.BRANCH_ID "
                + "WHERE r.COLLECTION_DATE BETWEEN ? AND ? ");
        if (branchId != null && branchId.longValue() > 0) sql.append(" AND r.BRANCH_ID = ? ");
        sql.append(" ORDER BY r.COLLECTION_DATE DESC, r.RECEIPT_ID DESC");

        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setDate(1, DateUtil.toSqlDate(fromDate));
            ps.setDate(2, DateUtil.toSqlDate(toDate));
            if (branchId != null && branchId.longValue() > 0) ps.setLong(3, branchId.longValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReportRow r = new ReportRow();
                    r.setCol1(rs.getString("RECEIPT_NO"));
                    r.setCol2(rs.getString("POLICY_NO"));
                    r.setCol3(rs.getString("FULL_NAME"));
                    r.setCol4(rs.getString("BRANCH_CODE") + " / " + rs.getString("PAYMENT_MODE"));
                    r.setCol5(DateUtil.formatDisplay(rs.getDate("COLLECTION_DATE")));
                    r.setCol6(rs.getString("STATUS"));
                    r.setAmount1(MoneyUtil.scale(rs.getBigDecimal("AMOUNT_RECEIVED")));
                    rows.add(r);
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run daily collection report", ex);
        }
    }

    public List<ReportRow> premiumArrearsReport(LocalDate asOfDate, Long branchId) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.POLICY_NO, c.FULL_NAME, b.BRANCH_CODE, s.INSTALLMENT_NO, s.DUE_DATE, s.STATUS, s.BALANCE_DUE "
                + "FROM BL_PREMIUM_SCHEDULE s "
                + "JOIN BL_POLICY p ON p.POLICY_ID = s.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = p.BRANCH_ID "
                + "WHERE s.STATUS IN ('DUE','PART_PAID','OVERDUE') AND s.DUE_DATE <= ? ");
        if (branchId != null && branchId.longValue() > 0) sql.append(" AND p.BRANCH_ID = ? ");
        sql.append(" ORDER BY s.DUE_DATE ASC");
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setDate(1, DateUtil.toSqlDate(asOfDate));
            if (branchId != null && branchId.longValue() > 0) ps.setLong(2, branchId.longValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReportRow r = new ReportRow();
                    r.setCol1(rs.getString("POLICY_NO"));
                    r.setCol2(rs.getString("FULL_NAME"));
                    r.setCol3(rs.getString("BRANCH_CODE"));
                    r.setCol4("Inst #" + rs.getInt("INSTALLMENT_NO"));
                    r.setCol5(DateUtil.formatDisplay(rs.getDate("DUE_DATE")));
                    r.setCol6(rs.getString("STATUS"));
                    r.setAmount1(MoneyUtil.scale(rs.getBigDecimal("BALANCE_DUE")));
                    rows.add(r);
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run premium arrears report", ex);
        }
    }

    public List<ReportRow> lapsedPoliciesReport(Long branchId) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.POLICY_NO, c.FULL_NAME, b.BRANCH_CODE, p.LAPSE_DATE, p.LAPSE_REASON, p.SUM_ASSURED, p.MODAL_PREMIUM "
                + "FROM BL_POLICY p JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = p.BRANCH_ID WHERE p.STATUS IN ('LAPSED','REVIVAL_PENDING') ");
        if (branchId != null && branchId.longValue() > 0) sql.append(" AND p.BRANCH_ID = ? ");
        sql.append(" ORDER BY p.LAPSE_DATE DESC NULLS LAST");
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (branchId != null && branchId.longValue() > 0) ps.setLong(1, branchId.longValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReportRow r = new ReportRow();
                    r.setCol1(rs.getString("POLICY_NO"));
                    r.setCol2(rs.getString("FULL_NAME"));
                    r.setCol3(rs.getString("BRANCH_CODE"));
                    r.setCol4(DateUtil.formatDisplay(rs.getDate("LAPSE_DATE")));
                    r.setCol5(rs.getString("LAPSE_REASON"));
                    r.setAmount1(MoneyUtil.scale(rs.getBigDecimal("SUM_ASSURED")));
                    r.setAmount2(MoneyUtil.scale(rs.getBigDecimal("MODAL_PREMIUM")));
                    rows.add(r);
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run lapsed policies report", ex);
        }
    }

    public List<ReportRow> revivalReport(String statusFilter) {
        StringBuilder sql = new StringBuilder(
                "SELECT r.REVIVAL_REF_NO, p.POLICY_NO, c.FULL_NAME, r.REQUEST_DATE, r.STATUS, r.OVERDUE_PREMIUM_AMT, r.TOTAL_REVIVAL_DUE "
                + "FROM BL_REVIVAL_REQUEST r JOIN BL_POLICY p ON p.POLICY_ID = r.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID WHERE 1=1 ");
        if (statusFilter != null && !statusFilter.trim().isEmpty()) sql.append(" AND r.STATUS = ? ");
        sql.append(" ORDER BY r.REVIVAL_ID DESC");
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (statusFilter != null && !statusFilter.trim().isEmpty()) ps.setString(1, statusFilter.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReportRow r = new ReportRow();
                    r.setCol1(rs.getString("REVIVAL_REF_NO"));
                    r.setCol2(rs.getString("POLICY_NO"));
                    r.setCol3(rs.getString("FULL_NAME"));
                    r.setCol4(DateUtil.formatDisplay(rs.getDate("REQUEST_DATE")));
                    r.setCol5(rs.getString("STATUS"));
                    r.setAmount1(MoneyUtil.scale(rs.getBigDecimal("OVERDUE_PREMIUM_AMT")));
                    r.setAmount2(MoneyUtil.scale(rs.getBigDecimal("TOTAL_REVIVAL_DUE")));
                    rows.add(r);
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run revival report", ex);
        }
    }

    public List<ReportRow> maturityDueReport(LocalDate toDate) {
        String sql = "SELECT p.POLICY_NO, c.FULL_NAME, b.BRANCH_CODE, p.MATURITY_DATE, p.STATUS, p.SUM_ASSURED "
                + "FROM BL_POLICY p JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = p.BRANCH_ID "
                + "WHERE p.MATURITY_DATE <= ? AND p.STATUS IN ('IN_FORCE','PAID_UP','MATURED') ORDER BY p.MATURITY_DATE ASC";
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, DateUtil.toSqlDate(toDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReportRow r = new ReportRow();
                    r.setCol1(rs.getString("POLICY_NO"));
                    r.setCol2(rs.getString("FULL_NAME"));
                    r.setCol3(rs.getString("BRANCH_CODE"));
                    r.setCol4(DateUtil.formatDisplay(rs.getDate("MATURITY_DATE")));
                    r.setCol5(rs.getString("STATUS"));
                    r.setAmount1(MoneyUtil.scale(rs.getBigDecimal("SUM_ASSURED")));
                    rows.add(r);
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run maturity due report", ex);
        }
    }

    public List<ReportRow> claimsPendingReport() {
        String sql = "SELECT dc.CLAIM_NO, p.POLICY_NO, dc.CLAIMANT_NAME, dc.INTIMATION_DATE, dc.DATE_OF_DEATH, dc.STATUS, dc.PROVISIONAL_BENEFIT "
                + "FROM BL_DEATH_CLAIM dc JOIN BL_POLICY p ON p.POLICY_ID = dc.POLICY_ID "
                + "WHERE dc.STATUS NOT IN ('SETTLED','REJECTED') ORDER BY dc.INTIMATION_DATE ASC";
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ReportRow r = new ReportRow();
                r.setCol1(rs.getString("CLAIM_NO"));
                r.setCol2(rs.getString("POLICY_NO"));
                r.setCol3(rs.getString("CLAIMANT_NAME"));
                r.setCol4(DateUtil.formatDisplay(rs.getDate("INTIMATION_DATE")));
                r.setCol5(DateUtil.formatDisplay(rs.getDate("DATE_OF_DEATH")));
                r.setCol6(rs.getString("STATUS"));
                r.setAmount1(MoneyUtil.scale(rs.getBigDecimal("PROVISIONAL_BENEFIT")));
                rows.add(r);
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run claims pending report", ex);
        }
    }

    public List<ReportRow> surrenderReport() {
        String sql = "SELECT sr.SURRENDER_REF_NO, p.POLICY_NO, c.FULL_NAME, sr.REQUEST_DATE, sr.STATUS, sc.NET_SURRENDER_VALUE "
                + "FROM BL_SURRENDER_REQUEST sr JOIN BL_POLICY p ON p.POLICY_ID = sr.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                + "LEFT JOIN BL_SURRENDER_CALCULATION sc ON sc.SURRENDER_ID = sr.SURRENDER_ID ORDER BY sr.SURRENDER_ID DESC";
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ReportRow r = new ReportRow();
                r.setCol1(rs.getString("SURRENDER_REF_NO"));
                r.setCol2(rs.getString("POLICY_NO"));
                r.setCol3(rs.getString("FULL_NAME"));
                r.setCol4(DateUtil.formatDisplay(rs.getDate("REQUEST_DATE")));
                r.setCol5(rs.getString("STATUS"));
                r.setAmount1(MoneyUtil.scale(rs.getBigDecimal("NET_SURRENDER_VALUE")));
                rows.add(r);
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run surrender report", ex);
        }
    }

    public List<ReportRow> policyPortfolioReport(Long productId, String statusFilter) {
        StringBuilder sql = new StringBuilder(
                "SELECT pr.PRODUCT_CODE, p.STATUS, COUNT(*) AS CNT, NVL(SUM(p.SUM_ASSURED),0) AS TOTAL_SA, NVL(SUM(p.MODAL_PREMIUM),0) AS TOTAL_PREM "
                + "FROM BL_POLICY p JOIN BL_PRODUCT pr ON pr.PRODUCT_ID = p.PRODUCT_ID WHERE 1=1 ");
        if (productId != null && productId.longValue() > 0) sql.append(" AND p.PRODUCT_ID = ? ");
        if (statusFilter != null && !statusFilter.trim().isEmpty()) sql.append(" AND p.STATUS = ? ");
        sql.append(" GROUP BY pr.PRODUCT_CODE, p.STATUS ORDER BY pr.PRODUCT_CODE, p.STATUS");
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (productId != null && productId.longValue() > 0) ps.setLong(idx++, productId.longValue());
            if (statusFilter != null && !statusFilter.trim().isEmpty()) ps.setString(idx, statusFilter.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReportRow r = new ReportRow();
                    r.setCol1(rs.getString("PRODUCT_CODE"));
                    r.setCol2(rs.getString("STATUS"));
                    r.setCount1(rs.getInt("CNT"));
                    r.setAmount1(MoneyUtil.scale(rs.getBigDecimal("TOTAL_SA")));
                    r.setAmount2(MoneyUtil.scale(rs.getBigDecimal("TOTAL_PREM")));
                    rows.add(r);
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run policy portfolio report", ex);
        }
    }

    public List<ReportRow> branchProductionReport() {
        String sql = "SELECT b.BRANCH_CODE, b.BRANCH_NAME, COUNT(p.POLICY_ID) AS POL_COUNT, "
                + "NVL(SUM(p.SUM_ASSURED),0) AS TOTAL_SA, NVL(SUM(p.MODAL_PREMIUM),0) AS TOTAL_PREM "
                + "FROM BL_BRANCH b LEFT JOIN BL_POLICY p ON p.BRANCH_ID = b.BRANCH_ID "
                + "GROUP BY b.BRANCH_CODE, b.BRANCH_NAME ORDER BY b.BRANCH_CODE";
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ReportRow r = new ReportRow();
                r.setCol1(rs.getString("BRANCH_CODE"));
                r.setCol2(rs.getString("BRANCH_NAME"));
                r.setCount1(rs.getInt("POL_COUNT"));
                r.setAmount1(MoneyUtil.scale(rs.getBigDecimal("TOTAL_SA")));
                r.setAmount2(MoneyUtil.scale(rs.getBigDecimal("TOTAL_PREM")));
                rows.add(r);
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run branch production report", ex);
        }
    }

    public List<ReportRow> userAuditReport(String usernameFilter) {
        StringBuilder sql = new StringBuilder(
                "SELECT USERNAME, EVENT_TYPE, COUNT(*) AS CNT, MAX(EVENT_AT) AS LAST_EVENT "
                + "FROM BL_AUDIT_LOG WHERE 1=1 ");
        if (usernameFilter != null && !usernameFilter.trim().isEmpty()) {
            sql.append(" AND UPPER(USERNAME) LIKE ? ");
        }
        sql.append(" GROUP BY USERNAME, EVENT_TYPE ORDER BY USERNAME, EVENT_TYPE");
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (usernameFilter != null && !usernameFilter.trim().isEmpty()) {
                ps.setString(1, "%" + usernameFilter.trim().toUpperCase() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReportRow r = new ReportRow();
                    r.setCol1(rs.getString("USERNAME"));
                    r.setCol2(rs.getString("EVENT_TYPE"));
                    r.setCount1(rs.getInt("CNT"));
                    r.setCol3(String.valueOf(rs.getTimestamp("LAST_EVENT")));
                    rows.add(r);
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run user audit report", ex);
        }
    }
}
