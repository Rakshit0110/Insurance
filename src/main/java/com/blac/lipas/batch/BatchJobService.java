package com.blac.lipas.batch;

import com.blac.lipas.dao.AuditLogDAO;
import com.blac.lipas.dao.BatchAndReportDAO;
import com.blac.lipas.dao.BenefitsDAO;
import com.blac.lipas.dao.DbConnectionManager;
import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.dao.SequenceControlDAO;
import com.blac.lipas.dao.SystemDAO;
import com.blac.lipas.model.BatchRun;
import com.blac.lipas.service.BenefitCalculationService;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import org.apache.log4j.Logger;

/**
 * Implements the 6 restartable, idempotent LIPAS batch jobs.
 */
public class BatchJobService {
    private static final Logger LOG = Logger.getLogger(BatchJobService.class);

    public static final String JOB_PREMIUM_DUE = "PREMIUM_DUE_BATCH";
    public static final String JOB_LAPSE = "LAPSE_BATCH";
    public static final String JOB_MATURITY_DUE = "MATURITY_DUE_BATCH";
    public static final String JOB_BONUS_ALLOCATION = "BONUS_ALLOCATION_BATCH";
    public static final String JOB_DAILY_COLLECTION = "DAILY_COLLECTION_BATCH";
    public static final String JOB_RECONCILIATION = "RECONCILIATION_BATCH";

    private final BatchAndReportDAO batchDao = new BatchAndReportDAO();
    private final PolicyDAO policyDao = new PolicyDAO();
    private final ProductDAO productDao = new ProductDAO();
    private final BenefitsDAO benefitsDao = new BenefitsDAO();
    private final SystemDAO systemDao = new SystemDAO();
    private final SequenceControlDAO seqDao = new SequenceControlDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();
    private final BenefitCalculationService benefitService = new BenefitCalculationService();

    public BatchRun runJob(String jobName, LocalDate businessDate, String initiatedBy) {
        LocalDate effectiveDate = businessDate != null ? businessDate : systemDao.getCurrentBusinessDate();
        long batchRunId = batchDao.startBatchRun(jobName, effectiveDate, initiatedBy);
        LOG.info("Starting batch job " + jobName + " [batchRunId=" + batchRunId + "] for businessDate=" + effectiveDate);

        if (JOB_PREMIUM_DUE.equals(jobName)) {
            runPremiumDueBatch(batchRunId, effectiveDate, initiatedBy);
        } else if (JOB_LAPSE.equals(jobName)) {
            runLapseBatch(batchRunId, effectiveDate, initiatedBy);
        } else if (JOB_MATURITY_DUE.equals(jobName)) {
            runMaturityDueBatch(batchRunId, effectiveDate, initiatedBy);
        } else if (JOB_BONUS_ALLOCATION.equals(jobName)) {
            runBonusAllocationBatch(batchRunId, effectiveDate, initiatedBy);
        } else if (JOB_DAILY_COLLECTION.equals(jobName)) {
            runDailyCollectionBatch(batchRunId, effectiveDate);
        } else if (JOB_RECONCILIATION.equals(jobName)) {
            runReconciliationBatch(batchRunId);
        } else {
            batchDao.finishBatchRun(batchRunId, 0, 0, 0, 1, "FAILED", "Unknown batch job: " + jobName);
        }

        for (BatchRun br : batchDao.listRecentBatchRuns()) {
            if (br.getBatchRunId() == batchRunId) {
                return br;
            }
        }
        return null;
    }

    private void runPremiumDueBatch(long batchRunId, LocalDate businessDate, String initiatedBy) {
        int read = 0, processed = 0, skipped = 0, failed = 0;
        String selectSql = "SELECT DISTINCT p.POLICY_ID, p.POLICY_NO, p.BRANCH_ID, p.STATUS "
                + "FROM BL_POLICY p JOIN BL_PREMIUM_SCHEDULE s ON s.POLICY_ID = p.POLICY_ID "
                + "WHERE p.STATUS = 'IN_FORCE' AND s.STATUS IN ('DUE','PART_PAID') AND s.DUE_DATE <= ?";
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setDate(1, DateUtil.toSqlDate(businessDate));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        read++;
                        long policyId = rs.getLong("POLICY_ID");
                        String policyNo = rs.getString("POLICY_NO");
                        long branchId = rs.getLong("BRANCH_ID");
                        try {
                            try (PreparedStatement ups = conn.prepareStatement(
                                    "UPDATE BL_POLICY SET STATUS = 'PREMIUM_DUE', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                                ups.setString(1, initiatedBy);
                                ups.setLong(2, policyId);
                                ups.executeUpdate();
                            }
                            policyDao.insertStatusHistory(conn, policyId, "IN_FORCE", "PREMIUM_DUE",
                                    "Premium due identified by " + JOB_PREMIUM_DUE, "BATCH-" + batchRunId, initiatedBy, branchId);
                            processed++;
                        } catch (Exception ex) {
                            failed++;
                            batchDao.logBatchError(batchRunId, policyNo, "ERR_PREM_DUE", ex.getMessage());
                        }
                    }
                }
            }
            conn.commit();
            batchDao.finishBatchRun(batchRunId, read, processed, skipped, failed,
                    failed > 0 ? "COMPLETED_WITH_ERRORS" : "COMPLETED",
                    "Moved " + processed + " policies to PREMIUM_DUE.");
        } catch (SQLException ex) {
            batchDao.finishBatchRun(batchRunId, read, processed, skipped, failed + 1, "FAILED", ex.getMessage());
        }
    }

    private void runLapseBatch(long batchRunId, LocalDate businessDate, String initiatedBy) {
        int read = 0, processed = 0, skipped = 0, failed = 0;
        String selectSql = "SELECT p.POLICY_ID, p.POLICY_NO, p.PRODUCT_ID, p.PREMIUM_FREQUENCY, p.BRANCH_ID, p.STATUS, "
                + "MIN(s.DUE_DATE) AS EARLIEST_DUE "
                + "FROM BL_POLICY p JOIN BL_PREMIUM_SCHEDULE s ON s.POLICY_ID = p.POLICY_ID "
                + "WHERE p.STATUS IN ('IN_FORCE','PREMIUM_DUE','GRACE_PERIOD') "
                + "AND s.STATUS IN ('DUE','PART_PAID','OVERDUE') AND s.DUE_DATE < ? "
                + "GROUP BY p.POLICY_ID, p.POLICY_NO, p.PRODUCT_ID, p.PREMIUM_FREQUENCY, p.BRANCH_ID, p.STATUS";
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setDate(1, DateUtil.toSqlDate(businessDate));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        read++;
                        long policyId = rs.getLong("POLICY_ID");
                        String policyNo = rs.getString("POLICY_NO");
                        long productId = rs.getLong("PRODUCT_ID");
                        String freq = rs.getString("PREMIUM_FREQUENCY");
                        long branchId = rs.getLong("BRANCH_ID");
                        String oldStatus = rs.getString("STATUS");
                        LocalDate earliestDue = DateUtil.fromSqlDate(rs.getDate("EARLIEST_DUE"));

                        try {
                            Map<String, String> rules = productDao.getRuleMap(productId);
                            int graceDays = Integer.parseInt(rules.getOrDefault("GRACE_DAYS_" + freq, "30"));
                            LocalDate graceEnd = earliestDue.plusDays(graceDays);

                            if (businessDate.isAfter(graceEnd)) {
                                // Move overdue installments to OVERDUE and policy to LAPSED
                                try (PreparedStatement sps = conn.prepareStatement(
                                        "UPDATE BL_PREMIUM_SCHEDULE SET STATUS = 'OVERDUE', UPDATED_AT = CURRENT_TIMESTAMP "
                                        + "WHERE POLICY_ID = ? AND STATUS IN ('DUE','PART_PAID') AND DUE_DATE < ?")) {
                                    sps.setLong(1, policyId);
                                    sps.setDate(2, DateUtil.toSqlDate(businessDate));
                                    sps.executeUpdate();
                                }
                                String reason = "Unpaid installment due " + DateUtil.formatDisplay(earliestDue)
                                        + " exceeded " + graceDays + "-day grace period.";
                                try (PreparedStatement ups = conn.prepareStatement(
                                        "UPDATE BL_POLICY SET STATUS = 'LAPSED', LAPSE_DATE = ?, LAPSE_REASON = ?, "
                                        + "UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                                    ups.setDate(1, DateUtil.toSqlDate(businessDate));
                                    ups.setString(2, reason);
                                    ups.setString(3, initiatedBy);
                                    ups.setLong(4, policyId);
                                    ups.executeUpdate();
                                }
                                policyDao.insertStatusHistory(conn, policyId, oldStatus, "LAPSED",
                                        reason, "BATCH-" + batchRunId, initiatedBy, branchId);
                                auditDao.record(conn, "STATUS_CHANGE", "BL_POLICY", String.valueOf(policyId),
                                        policyNo, oldStatus, "LAPSED", reason, initiatedBy, Long.valueOf(branchId));
                                processed++;
                            } else if (!"GRACE_PERIOD".equals(oldStatus)) {
                                try (PreparedStatement ups = conn.prepareStatement(
                                        "UPDATE BL_POLICY SET STATUS = 'GRACE_PERIOD', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                                    ups.setString(1, initiatedBy);
                                    ups.setLong(2, policyId);
                                    ups.executeUpdate();
                                }
                                policyDao.insertStatusHistory(conn, policyId, oldStatus, "GRACE_PERIOD",
                                        "Entered " + graceDays + "-day grace period", "BATCH-" + batchRunId, initiatedBy, branchId);
                                processed++;
                            } else {
                                skipped++;
                            }
                        } catch (Exception ex) {
                            failed++;
                            batchDao.logBatchError(batchRunId, policyNo, "ERR_LAPSE", ex.getMessage());
                        }
                    }
                }
            }
            conn.commit();
            batchDao.finishBatchRun(batchRunId, read, processed, skipped, failed,
                    failed > 0 ? "COMPLETED_WITH_ERRORS" : "COMPLETED",
                    "Processed " + processed + " grace/lapse transitions; skipped " + skipped + ".");
        } catch (SQLException ex) {
            batchDao.finishBatchRun(batchRunId, read, processed, skipped, failed + 1, "FAILED", ex.getMessage());
        }
    }

    private void runMaturityDueBatch(long batchRunId, LocalDate businessDate, String initiatedBy) {
        int read = 0, processed = 0, skipped = 0, failed = 0;
        String lookaheadStr = systemDao.getBusinessParameterValue("MATURITY_LOOKAHEAD_DAYS");
        int lookaheadDays = lookaheadStr == null ? 60 : Integer.parseInt(lookaheadStr.trim());
        LocalDate horizon = businessDate.plusDays(lookaheadDays);

        String selectSql = "SELECT POLICY_ID, POLICY_NO, MATURITY_DATE, SUM_ASSURED, OUTSTANDING_LOAN, BRANCH_ID "
                + "FROM BL_POLICY WHERE STATUS IN ('IN_FORCE','PAID_UP') AND MATURITY_DATE <= ?";
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setDate(1, DateUtil.toSqlDate(horizon));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        read++;
                        long policyId = rs.getLong("POLICY_ID");
                        String policyNo = rs.getString("POLICY_NO");
                        try {
                            if (benefitsDao.findMaturityByPolicyId(policyId) != null) {
                                skipped++;
                                continue;
                            }
                            long matId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_MATURITY_CASE");
                            String matRef = seqDao.nextFormattedNumber(conn, "MATURITY");
                            BigDecimal sa = MoneyUtil.scale(rs.getBigDecimal("SUM_ASSURED"));
                            BigDecimal vb = benefitsDao.sumVestedBonus(policyId);
                            BigDecimal gross = MoneyUtil.add(sa, vb);
                            BigDecimal ded = MoneyUtil.scale(rs.getBigDecimal("OUTSTANDING_LOAN"));
                            BigDecimal net = MoneyUtil.max(MoneyUtil.ZERO, MoneyUtil.subtract(gross, ded));

                            try (PreparedStatement ips = conn.prepareStatement(
                                    "INSERT INTO BL_MATURITY_CASE (MATURITY_ID, MATURITY_REF_NO, POLICY_ID, MATURITY_DATE, "
                                    + "DISCHARGE_DOC_RECD, IDENTITY_VERIFIED, SUM_ASSURED, VESTED_BONUS, TERMINAL_BONUS, "
                                    + "GROSS_BENEFIT, DEDUCTIONS, NET_BENEFIT, STATUS, PROCESSED_BY, BRANCH_ID) "
                                    + "VALUES (?, ?, ?, ?, 'N', 'N', ?, ?, 0, ?, ?, ?, 'IDENTIFIED', ?, ?)")) {
                                ips.setLong(1, matId);
                                ips.setString(2, matRef);
                                ips.setLong(3, policyId);
                                ips.setDate(4, rs.getDate("MATURITY_DATE"));
                                ips.setBigDecimal(5, sa);
                                ips.setBigDecimal(6, vb);
                                ips.setBigDecimal(7, gross);
                                ips.setBigDecimal(8, ded);
                                ips.setBigDecimal(9, net);
                                ips.setString(10, initiatedBy);
                                ips.setLong(11, rs.getLong("BRANCH_ID"));
                                ips.executeUpdate();
                            }
                            processed++;
                        } catch (Exception ex) {
                            failed++;
                            batchDao.logBatchError(batchRunId, policyNo, "ERR_MATURITY", ex.getMessage());
                        }
                    }
                }
            }
            conn.commit();
            batchDao.finishBatchRun(batchRunId, read, processed, skipped, failed,
                    failed > 0 ? "COMPLETED_WITH_ERRORS" : "COMPLETED",
                    "Identified " + processed + " new maturity cases (" + skipped + " already registered).");
        } catch (SQLException ex) {
            batchDao.finishBatchRun(batchRunId, read, processed, skipped, failed + 1, "FAILED", ex.getMessage());
        }
    }

    private void runBonusAllocationBatch(long batchRunId, LocalDate businessDate, String initiatedBy) {
        int read = 0, processed = 0, skipped = 0, failed = 0;
        String declSql = "SELECT DECLARATION_ID, PRODUCT_ID, FINANCIAL_YEAR, RATE_PER_THOUSAND "
                + "FROM BL_BONUS_DECLARATION WHERE STATUS = 'DECLARED'";
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement dps = conn.prepareStatement(declSql);
                 ResultSet drs = dps.executeQuery()) {
                while (drs.next()) {
                    long declId = drs.getLong("DECLARATION_ID");
                    long productId = drs.getLong("PRODUCT_ID");
                    String fy = drs.getString("FINANCIAL_YEAR");
                    BigDecimal rate = MoneyUtil.scaleRate(drs.getBigDecimal("RATE_PER_THOUSAND"));

                    String polSql = "SELECT POLICY_ID, POLICY_NO, SUM_ASSURED FROM BL_POLICY "
                            + "WHERE PRODUCT_ID = ? AND STATUS IN ('IN_FORCE','PREMIUM_DUE','GRACE_PERIOD') "
                            + "AND COMMENCEMENT_DATE <= ?";
                    try (PreparedStatement pps = conn.prepareStatement(polSql)) {
                        pps.setLong(1, productId);
                        pps.setDate(2, DateUtil.toSqlDate(businessDate));
                        try (ResultSet prs = pps.executeQuery()) {
                            while (prs.next()) {
                                read++;
                                long policyId = prs.getLong("POLICY_ID");
                                String policyNo = prs.getString("POLICY_NO");
                                BigDecimal sa = MoneyUtil.scale(prs.getBigDecimal("SUM_ASSURED"));
                                try {
                                    // Idempotent check per (POLICY_ID, FINANCIAL_YEAR)
                                    boolean exists = false;
                                    try (PreparedStatement eps = conn.prepareStatement(
                                            "SELECT POLICY_BONUS_ID FROM BL_POLICY_BONUS WHERE POLICY_ID = ? AND FINANCIAL_YEAR = ?")) {
                                        eps.setLong(1, policyId);
                                        eps.setString(2, fy);
                                        try (ResultSet ers = eps.executeQuery()) {
                                            exists = ers.next();
                                        }
                                    }
                                    if (exists) {
                                        skipped++;
                                        continue;
                                    }
                                    BigDecimal bonusAmt = benefitService.calculateAnnualBonus(sa, rate);
                                    long pbId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_POLICY_BONUS");
                                    try (PreparedStatement ips = conn.prepareStatement(
                                            "INSERT INTO BL_POLICY_BONUS (POLICY_BONUS_ID, POLICY_ID, DECLARATION_ID, FINANCIAL_YEAR, "
                                            + "SUM_ASSURED_BASIS, RATE_PER_THOUSAND, BONUS_AMOUNT, VESTED_STATUS, ALLOCATED_BY) "
                                            + "VALUES (?, ?, ?, ?, ?, ?, ?, 'VESTED', ?)")) {
                                        ips.setLong(1, pbId);
                                        ips.setLong(2, policyId);
                                        ips.setLong(3, declId);
                                        ips.setString(4, fy);
                                        ips.setBigDecimal(5, sa);
                                        ips.setBigDecimal(6, rate);
                                        ips.setBigDecimal(7, bonusAmt);
                                        ips.setString(8, initiatedBy);
                                        ips.executeUpdate();
                                    }
                                    processed++;
                                } catch (Exception ex) {
                                    failed++;
                                    batchDao.logBatchError(batchRunId, policyNo, "ERR_BONUS", ex.getMessage());
                                }
                            }
                        }
                    }

                    try (PreparedStatement ups = conn.prepareStatement(
                            "UPDATE BL_BONUS_DECLARATION SET STATUS = 'ALLOCATED' WHERE DECLARATION_ID = ?")) {
                        ups.setLong(1, declId);
                        ups.executeUpdate();
                    }
                }
            }
            conn.commit();
            batchDao.finishBatchRun(batchRunId, read, processed, skipped, failed,
                    failed > 0 ? "COMPLETED_WITH_ERRORS" : "COMPLETED",
                    "Allocated bonus to " + processed + " policies (" + skipped + " skipped as already allocated).");
        } catch (SQLException ex) {
            batchDao.finishBatchRun(batchRunId, read, processed, skipped, failed + 1, "FAILED", ex.getMessage());
        }
    }

    private void runDailyCollectionBatch(long batchRunId, LocalDate businessDate) {
        int read = 0, processed = 0, failed = 0;
        String sql = "SELECT r.RECEIPT_ID, r.RECEIPT_NO, r.RECEIPT_TYPE, r.AMOUNT_RECEIVED, r.STATUS, "
                + "(SELECT NVL(SUM(a.ALLOCATED_AMOUNT),0) FROM BL_PREMIUM_ALLOCATION a WHERE a.RECEIPT_ID = r.RECEIPT_ID) AS ALLOC_SUM "
                + "FROM BL_PREMIUM_RECEIPT r WHERE r.COLLECTION_DATE = ?";
        BigDecimal totalPosted = MoneyUtil.ZERO;
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, DateUtil.toSqlDate(businessDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    read++;
                    String rcptNo = rs.getString("RECEIPT_NO");
                    String type = rs.getString("RECEIPT_TYPE");
                    String status = rs.getString("STATUS");
                    BigDecimal amt = MoneyUtil.scale(rs.getBigDecimal("AMOUNT_RECEIVED"));
                    BigDecimal alloc = MoneyUtil.scale(rs.getBigDecimal("ALLOC_SUM"));
                    if ("POSTED".equals(status)) {
                        totalPosted = MoneyUtil.add(totalPosted, amt);
                        if ("REGULAR".equals(type) && amt.compareTo(alloc) != 0) {
                            failed++;
                            batchDao.logBatchError(batchRunId, rcptNo, "ERR_ALLOC_MISMATCH",
                                    "Receipt amount " + amt + " differs from allocated sum " + alloc);
                        } else {
                            processed++;
                        }
                    } else {
                        processed++;
                    }
                }
            }
            batchDao.finishBatchRun(batchRunId, read, processed, 0, failed,
                    failed > 0 ? "COMPLETED_WITH_ERRORS" : "COMPLETED",
                    "Daily control total (" + DateUtil.formatDisplay(businessDate) + "): " + MoneyUtil.formatInr(totalPosted));
        } catch (SQLException ex) {
            batchDao.finishBatchRun(batchRunId, read, processed, 0, failed + 1, "FAILED", ex.getMessage());
        }
    }

    private void runReconciliationBatch(long batchRunId) {
        int read = 0, processed = 0, failed = 0;
        String sql = "SELECT s.SCHEDULE_ID, p.POLICY_NO, s.INSTALLMENT_NO, s.TOTAL_DUE, s.AMOUNT_PAID, s.BALANCE_DUE, s.STATUS "
                + "FROM BL_PREMIUM_SCHEDULE s JOIN BL_POLICY p ON p.POLICY_ID = s.POLICY_ID";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                read++;
                BigDecimal totalDue = MoneyUtil.scale(rs.getBigDecimal("TOTAL_DUE"));
                BigDecimal paid = MoneyUtil.scale(rs.getBigDecimal("AMOUNT_PAID"));
                BigDecimal bal = MoneyUtil.scale(rs.getBigDecimal("BALANCE_DUE"));
                if (MoneyUtil.add(paid, bal).compareTo(totalDue) != 0) {
                    failed++;
                    batchDao.logBatchError(batchRunId, rs.getString("POLICY_NO") + "#" + rs.getInt("INSTALLMENT_NO"),
                            "ERR_SCHED_BAL", "PAID + BALANCE_DUE != TOTAL_DUE");
                } else {
                    processed++;
                }
            }
            batchDao.finishBatchRun(batchRunId, read, processed, 0, failed,
                    failed > 0 ? "COMPLETED_WITH_ERRORS" : "COMPLETED",
                    "Reconciled " + read + " schedule entries; anomalies found: " + failed);
        } catch (SQLException ex) {
            batchDao.finishBatchRun(batchRunId, read, processed, 0, failed + 1, "FAILED", ex.getMessage());
        }
    }
}
