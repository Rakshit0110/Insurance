package com.blac.lipas.dao;

import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.BonusDeclaration;
import com.blac.lipas.model.BonusRate;
import com.blac.lipas.model.MaturityCase;
import com.blac.lipas.model.PolicyBonus;
import com.blac.lipas.model.SurrenderCalculation;
import com.blac.lipas.model.SurrenderRequest;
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

public class BenefitsDAO {
    private final SequenceControlDAO seqDao = new SequenceControlDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();
    private final PolicyDAO policyDao = new PolicyDAO();

    // ---- BONUS ----
    public List<BonusRate> listBonusRates() {
        String sql = "SELECT br.*, p.PRODUCT_CODE, p.PRODUCT_NAME FROM BL_BONUS_RATE br "
                + "JOIN BL_PRODUCT p ON p.PRODUCT_ID = br.PRODUCT_ID ORDER BY br.FINANCIAL_YEAR DESC, p.PRODUCT_CODE";
        List<BonusRate> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BonusRate r = new BonusRate();
                r.setBonusRateId(rs.getLong("BONUS_RATE_ID"));
                r.setProductId(rs.getLong("PRODUCT_ID"));
                r.setProductCode(rs.getString("PRODUCT_CODE"));
                r.setProductName(rs.getString("PRODUCT_NAME"));
                r.setFinancialYear(rs.getString("FINANCIAL_YEAR"));
                r.setRatePerThousand(MoneyUtil.scaleRate(rs.getBigDecimal("RATE_PER_THOUSAND")));
                r.setTerminalBonusPct(MoneyUtil.scale(rs.getBigDecimal("TERMINAL_BONUS_PCT")));
                r.setEffectiveFrom(DateUtil.fromSqlDate(rs.getDate("EFFECTIVE_FROM")));
                r.setActive("Y".equals(rs.getString("IS_ACTIVE")));
                list.add(r);
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list bonus rates", ex);
        }
    }

    public BonusRate findBonusRateById(long bonusRateId) {
        String sql = "SELECT br.*, p.PRODUCT_CODE, p.PRODUCT_NAME FROM BL_BONUS_RATE br "
                + "JOIN BL_PRODUCT p ON p.PRODUCT_ID = br.PRODUCT_ID WHERE br.BONUS_RATE_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bonusRateId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                BonusRate r = new BonusRate();
                r.setBonusRateId(rs.getLong("BONUS_RATE_ID"));
                r.setProductId(rs.getLong("PRODUCT_ID"));
                r.setProductCode(rs.getString("PRODUCT_CODE"));
                r.setProductName(rs.getString("PRODUCT_NAME"));
                r.setFinancialYear(rs.getString("FINANCIAL_YEAR"));
                r.setRatePerThousand(MoneyUtil.scaleRate(rs.getBigDecimal("RATE_PER_THOUSAND")));
                r.setTerminalBonusPct(MoneyUtil.scale(rs.getBigDecimal("TERMINAL_BONUS_PCT")));
                r.setEffectiveFrom(DateUtil.fromSqlDate(rs.getDate("EFFECTIVE_FROM")));
                r.setActive("Y".equals(rs.getString("IS_ACTIVE")));
                return r;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load bonus rate", ex);
        }
    }

    public void createBonusRate(BonusRate r, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_BONUS_RATE");
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO BL_BONUS_RATE (BONUS_RATE_ID, PRODUCT_ID, FINANCIAL_YEAR, RATE_PER_THOUSAND, "
                        + "TERMINAL_BONUS_PCT, EFFECTIVE_FROM, IS_ACTIVE, CREATED_BY) VALUES (?, ?, ?, ?, ?, ?, 'Y', ?)")) {
                    ps.setLong(1, id);
                    ps.setLong(2, r.getProductId());
                    ps.setString(3, r.getFinancialYear().trim());
                    ps.setBigDecimal(4, MoneyUtil.scaleRate(r.getRatePerThousand()));
                    ps.setBigDecimal(5, MoneyUtil.scale(r.getTerminalBonusPct()));
                    ps.setDate(6, DateUtil.toSqlDate(r.getEffectiveFrom()));
                    ps.setString(7, username);
                    ps.executeUpdate();
                }
                auditDao.record(conn, "CONFIG_CHANGE", "BL_BONUS_RATE", String.valueOf(id), r.getFinancialYear(),
                        null, "Rate=" + r.getRatePerThousand(), "Added bonus rate", username, null);
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to create bonus rate", ex);
        }
    }

    public List<BonusDeclaration> listBonusDeclarations() {
        String sql = "SELECT bd.*, p.PRODUCT_CODE, p.PRODUCT_NAME FROM BL_BONUS_DECLARATION bd "
                + "JOIN BL_PRODUCT p ON p.PRODUCT_ID = bd.PRODUCT_ID ORDER BY bd.DECLARATION_ID DESC";
        List<BonusDeclaration> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BonusDeclaration d = new BonusDeclaration();
                d.setDeclarationId(rs.getLong("DECLARATION_ID"));
                d.setDeclarationRef(rs.getString("DECLARATION_REF"));
                d.setProductId(rs.getLong("PRODUCT_ID"));
                d.setProductCode(rs.getString("PRODUCT_CODE"));
                d.setProductName(rs.getString("PRODUCT_NAME"));
                d.setFinancialYear(rs.getString("FINANCIAL_YEAR"));
                d.setBonusRateId(rs.getLong("BONUS_RATE_ID"));
                d.setRatePerThousand(MoneyUtil.scaleRate(rs.getBigDecimal("RATE_PER_THOUSAND")));
                d.setDeclarationDate(DateUtil.fromSqlDate(rs.getDate("DECLARATION_DATE")));
                d.setStatus(rs.getString("STATUS"));
                d.setDeclaredBy(rs.getString("DECLARED_BY"));
                list.add(d);
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list bonus declarations", ex);
        }
    }

    public BonusDeclaration declareBonus(long bonusRateId, LocalDate declarationDate, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BonusRate rate = findBonusRateById(bonusRateId);
                if (rate == null) throw new BusinessRuleException("Selected bonus rate not found.");
                try (PreparedStatement cps = conn.prepareStatement(
                        "SELECT DECLARATION_ID FROM BL_BONUS_DECLARATION WHERE PRODUCT_ID = ? AND FINANCIAL_YEAR = ?")) {
                    cps.setLong(1, rate.getProductId());
                    cps.setString(2, rate.getFinancialYear());
                    try (ResultSet crs = cps.executeQuery()) {
                        if (crs.next()) {
                            throw new BusinessRuleException("Bonus already declared for product "
                                    + rate.getProductCode() + " and FY " + rate.getFinancialYear());
                        }
                    }
                }
                long declId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_BONUS_DECLARATION");
                String declRef = seqDao.nextFormattedNumber(conn, "BONUS_DECL");
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO BL_BONUS_DECLARATION (DECLARATION_ID, DECLARATION_REF, PRODUCT_ID, FINANCIAL_YEAR, "
                        + "BONUS_RATE_ID, RATE_PER_THOUSAND, DECLARATION_DATE, STATUS, DECLARED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, 'DECLARED', ?)")) {
                    ps.setLong(1, declId);
                    ps.setString(2, declRef);
                    ps.setLong(3, rate.getProductId());
                    ps.setString(4, rate.getFinancialYear());
                    ps.setLong(5, rate.getBonusRateId());
                    ps.setBigDecimal(6, MoneyUtil.scaleRate(rate.getRatePerThousand()));
                    ps.setDate(7, DateUtil.toSqlDate(declarationDate));
                    ps.setString(8, username);
                    ps.executeUpdate();
                }
                auditDao.record(conn, "CREATE", "BL_BONUS_DECLARATION", String.valueOf(declId), declRef,
                        null, rate.getFinancialYear() + " @ " + rate.getRatePerThousand(),
                        "Bonus declared", username, null);
                conn.commit();
                BonusDeclaration bd = new BonusDeclaration();
                bd.setDeclarationId(declId);
                bd.setDeclarationRef(declRef);
                bd.setStatus("DECLARED");
                return bd;
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to declare bonus", ex);
        }
    }

    public List<PolicyBonus> listPolicyBonuses(long policyId) {
        String sql = "SELECT pb.*, p.POLICY_NO FROM BL_POLICY_BONUS pb JOIN BL_POLICY p ON p.POLICY_ID = pb.POLICY_ID "
                + "WHERE pb.POLICY_ID = ? ORDER BY pb.FINANCIAL_YEAR";
        List<PolicyBonus> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, policyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PolicyBonus pb = new PolicyBonus();
                    pb.setPolicyBonusId(rs.getLong("POLICY_BONUS_ID"));
                    pb.setPolicyId(rs.getLong("POLICY_ID"));
                    pb.setPolicyNo(rs.getString("POLICY_NO"));
                    pb.setDeclarationId(rs.getLong("DECLARATION_ID"));
                    pb.setFinancialYear(rs.getString("FINANCIAL_YEAR"));
                    pb.setSumAssuredBasis(MoneyUtil.scale(rs.getBigDecimal("SUM_ASSURED_BASIS")));
                    pb.setRatePerThousand(MoneyUtil.scaleRate(rs.getBigDecimal("RATE_PER_THOUSAND")));
                    pb.setBonusAmount(MoneyUtil.scale(rs.getBigDecimal("BONUS_AMOUNT")));
                    pb.setVestedStatus(rs.getString("VESTED_STATUS"));
                    pb.setAllocatedBy(rs.getString("ALLOCATED_BY"));
                    pb.setAllocatedAt(rs.getTimestamp("ALLOCATED_AT"));
                    list.add(pb);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load policy bonus statement", ex);
        }
    }

    public BigDecimal sumVestedBonus(long policyId) {
        String sql = "SELECT NVL(SUM(BONUS_AMOUNT), 0) FROM BL_POLICY_BONUS WHERE POLICY_ID = ? AND VESTED_STATUS = 'VESTED'";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, policyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? MoneyUtil.scale(rs.getBigDecimal(1)) : MoneyUtil.ZERO;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to sum vested bonus", ex);
        }
    }

    // ---- SURRENDER ----
    public SurrenderRequest createSurrenderQuote(SurrenderRequest req, SurrenderCalculation calc, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long surrId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_SURRENDER_REQUEST");
                String surrRef = seqDao.nextFormattedNumber(conn, "SURRENDER");
                String status = req.isEligible() ? "PENDING_APPROVAL" : "REJECTED";
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO BL_SURRENDER_REQUEST (SURRENDER_ID, SURRENDER_REF_NO, POLICY_ID, REQUEST_DATE, REASON, "
                        + "ELIGIBLE_FLAG, INELIGIBLE_REASON, STATUS, REQUESTED_BY, BRANCH_ID) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    ps.setLong(1, surrId);
                    ps.setString(2, surrRef);
                    ps.setLong(3, req.getPolicyId());
                    ps.setDate(4, DateUtil.toSqlDate(req.getRequestDate()));
                    ps.setString(5, req.getReason());
                    ps.setString(6, req.isEligible() ? "Y" : "N");
                    ps.setString(7, req.getIneligibleReason());
                    ps.setString(8, status);
                    ps.setString(9, username);
                    ps.setLong(10, req.getBranchId());
                    ps.executeUpdate();
                }

                if (calc != null) {
                    long calcId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_SURRENDER_CALCULATION");
                    try (PreparedStatement cps = conn.prepareStatement(
                            "INSERT INTO BL_SURRENDER_CALCULATION (SURRENDER_CALC_ID, SURRENDER_ID, POLICY_ID, CALC_DATE, "
                            + "ELAPSED_YEARS, ELIGIBLE_PREM_PAID, GSV_FACTOR, GUARANTEED_SURR_VAL, VESTED_BONUS, BSV_FACTOR, "
                            + "BONUS_SURR_VAL, DEDUCTIONS, NET_SURRENDER_VALUE, FORMULA_VERSION, CALCULATED_BY) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                        cps.setLong(1, calcId);
                        cps.setLong(2, surrId);
                        cps.setLong(3, req.getPolicyId());
                        cps.setDate(4, DateUtil.toSqlDate(calc.getCalcDate()));
                        cps.setInt(5, calc.getElapsedYears());
                        cps.setBigDecimal(6, MoneyUtil.scale(calc.getEligiblePremPaid()));
                        cps.setBigDecimal(7, MoneyUtil.scaleRate(calc.getGsvFactor()));
                        cps.setBigDecimal(8, MoneyUtil.scale(calc.getGuaranteedSurrVal()));
                        cps.setBigDecimal(9, MoneyUtil.scale(calc.getVestedBonus()));
                        cps.setBigDecimal(10, MoneyUtil.scaleRate(calc.getBsvFactor()));
                        cps.setBigDecimal(11, MoneyUtil.scale(calc.getBonusSurrVal()));
                        cps.setBigDecimal(12, MoneyUtil.scale(calc.getDeductions()));
                        cps.setBigDecimal(13, MoneyUtil.scale(calc.getNetSurrenderValue()));
                        cps.setString(14, calc.getFormulaVersion());
                        cps.setString(15, username);
                        cps.executeUpdate();
                    }
                    calc.setSurrenderCalcId(calcId);
                    calc.setSurrenderId(surrId);
                }
                auditDao.record(conn, "CREATE", "BL_SURRENDER_REQUEST", String.valueOf(surrId), surrRef,
                        null, status, "Surrender quotation created", username, Long.valueOf(req.getBranchId()));
                conn.commit();
                req.setSurrenderId(surrId);
                req.setSurrenderRefNo(surrRef);
                req.setStatus(status);
                req.setCalculation(calc);
                return req;
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to save surrender quotation", ex);
        }
    }

    public List<SurrenderRequest> listSurrenders(String statusFilter) {
        StringBuilder sql = new StringBuilder(
                "SELECT sr.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME FROM BL_SURRENDER_REQUEST sr "
                + "JOIN BL_POLICY p ON p.POLICY_ID = sr.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID ");
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" WHERE sr.STATUS = ? ");
        }
        sql.append(" ORDER BY sr.SURRENDER_ID DESC");
        List<SurrenderRequest> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (statusFilter != null && !statusFilter.trim().isEmpty()) ps.setString(1, statusFilter.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SurrenderRequest sr = mapSurrender(rs);
                    sr.setCalculation(loadSurrenderCalc(conn, sr.getSurrenderId()));
                    list.add(sr);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list surrender requests", ex);
        }
    }

    public SurrenderRequest findSurrenderById(long surrenderId) {
        String sql = "SELECT sr.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME FROM BL_SURRENDER_REQUEST sr "
                + "JOIN BL_POLICY p ON p.POLICY_ID = sr.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID WHERE sr.SURRENDER_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, surrenderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                SurrenderRequest sr = mapSurrender(rs);
                sr.setCalculation(loadSurrenderCalc(conn, surrenderId));
                return sr;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load surrender request", ex);
        }
    }

    public void decideSurrender(long surrenderId, boolean approve, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                SurrenderRequest sr = findSurrenderById(surrenderId);
                if (sr == null) throw new BusinessRuleException("Surrender request not found.");
                if (!"PENDING_APPROVAL".equals(sr.getStatus())) {
                    throw new BusinessRuleException("Surrender request is in status " + sr.getStatus());
                }
                String newStatus = approve ? "APPROVED" : "REJECTED";
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE BL_SURRENDER_REQUEST SET STATUS = ?, APPROVED_BY = ?, APPROVED_AT = CURRENT_TIMESTAMP WHERE SURRENDER_ID = ?")) {
                    ps.setString(1, newStatus);
                    ps.setString(2, username);
                    ps.setLong(3, surrenderId);
                    ps.executeUpdate();
                }
                auditDao.record(conn, "STATUS_CHANGE", "BL_SURRENDER_REQUEST", String.valueOf(surrenderId),
                        sr.getSurrenderRefNo(), "PENDING_APPROVAL", newStatus, "Surrender decision recorded", username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to decide surrender", ex);
        }
    }

    public String settleSurrender(long surrenderId, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                SurrenderRequest sr = findSurrenderById(surrenderId);
                if (sr == null) throw new BusinessRuleException("Surrender request not found.");
                if (!"APPROVED".equals(sr.getStatus())) {
                    throw new BusinessRuleException("Surrender must be APPROVED before settlement.");
                }
                String txnNo = seqDao.nextFormattedNumber(conn, "TXN");
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE BL_SURRENDER_REQUEST SET STATUS = 'SETTLED', SETTLED_TXN_NO = ?, SETTLED_AT = CURRENT_TIMESTAMP WHERE SURRENDER_ID = ?")) {
                    ps.setString(1, txnNo);
                    ps.setLong(2, surrenderId);
                    ps.executeUpdate();
                }
                String oldPolStatus;
                try (PreparedStatement lps = conn.prepareStatement("SELECT STATUS FROM BL_POLICY WHERE POLICY_ID = ? FOR UPDATE")) {
                    lps.setLong(1, sr.getPolicyId());
                    try (ResultSet lrs = lps.executeQuery()) {
                        oldPolStatus = lrs.next() ? lrs.getString(1) : "IN_FORCE";
                    }
                }
                try (PreparedStatement ups = conn.prepareStatement(
                        "UPDATE BL_POLICY SET STATUS = 'SURRENDERED', NEXT_DUE_DATE = NULL, UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                    ups.setString(1, username);
                    ups.setLong(2, sr.getPolicyId());
                    ups.executeUpdate();
                }
                policyDao.insertStatusHistory(conn, sr.getPolicyId(), oldPolStatus, "SURRENDERED",
                        "Surrender settled (" + sr.getSurrenderRefNo() + ")", txnNo, username, branchId);
                auditDao.record(conn, "FINANCIAL_POST", "BL_SURRENDER_REQUEST", String.valueOf(surrenderId),
                        sr.getSurrenderRefNo(), oldPolStatus, "SURRENDERED (" + txnNo + ")",
                        "Surrender settled", username, Long.valueOf(branchId));
                conn.commit();
                return txnNo;
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to settle surrender", ex);
        }
    }

    // ---- MATURITY ----
    public List<MaturityCase> listMaturityCases() {
        String sql = "SELECT mc.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME FROM BL_MATURITY_CASE mc "
                + "JOIN BL_POLICY p ON p.POLICY_ID = mc.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID ORDER BY mc.MATURITY_DATE ASC";
        List<MaturityCase> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapMaturity(rs));
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list maturity cases", ex);
        }
    }

    public MaturityCase findMaturityById(long maturityId) {
        String sql = "SELECT mc.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME FROM BL_MATURITY_CASE mc "
                + "JOIN BL_POLICY p ON p.POLICY_ID = mc.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID WHERE mc.MATURITY_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, maturityId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapMaturity(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load maturity case", ex);
        }
    }

    public MaturityCase findMaturityByPolicyId(long policyId) {
        String sql = "SELECT mc.*, p.POLICY_NO, c.FULL_NAME AS CUSTOMER_NAME FROM BL_MATURITY_CASE mc "
                + "JOIN BL_POLICY p ON p.POLICY_ID = mc.POLICY_ID "
                + "JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID WHERE mc.POLICY_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, policyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapMaturity(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to lookup maturity case by policy", ex);
        }
    }

    public MaturityCase saveOrUpdateMaturityCalculation(MaturityCase mc, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                MaturityCase existing = findMaturityByPolicyId(mc.getPolicyId());
                if (existing == null) {
                    long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_MATURITY_CASE");
                    String ref = seqDao.nextFormattedNumber(conn, "MATURITY");
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO BL_MATURITY_CASE (MATURITY_ID, MATURITY_REF_NO, POLICY_ID, MATURITY_DATE, "
                            + "DISCHARGE_DOC_RECD, IDENTITY_VERIFIED, SUM_ASSURED, VESTED_BONUS, TERMINAL_BONUS, "
                            + "GROSS_BENEFIT, DEDUCTIONS, NET_BENEFIT, STATUS, PROCESSED_BY, BRANCH_ID) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'CALCULATED', ?, ?)")) {
                        ps.setLong(1, id);
                        ps.setString(2, ref);
                        ps.setLong(3, mc.getPolicyId());
                        ps.setDate(4, DateUtil.toSqlDate(mc.getMaturityDate()));
                        ps.setString(5, mc.isDischargeDocReceived() ? "Y" : "N");
                        ps.setString(6, mc.isIdentityVerified() ? "Y" : "N");
                        ps.setBigDecimal(7, MoneyUtil.scale(mc.getSumAssured()));
                        ps.setBigDecimal(8, MoneyUtil.scale(mc.getVestedBonus()));
                        ps.setBigDecimal(9, MoneyUtil.scale(mc.getTerminalBonus()));
                        ps.setBigDecimal(10, MoneyUtil.scale(mc.getGrossBenefit()));
                        ps.setBigDecimal(11, MoneyUtil.scale(mc.getDeductions()));
                        ps.setBigDecimal(12, MoneyUtil.scale(mc.getNetBenefit()));
                        ps.setString(13, username);
                        ps.setLong(14, mc.getBranchId());
                        ps.executeUpdate();
                    }
                    mc.setMaturityId(id);
                    mc.setMaturityRefNo(ref);
                    mc.setStatus("CALCULATED");
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE BL_MATURITY_CASE SET DISCHARGE_DOC_RECD=?, IDENTITY_VERIFIED=?, SUM_ASSURED=?, "
                            + "VESTED_BONUS=?, TERMINAL_BONUS=?, GROSS_BENEFIT=?, DEDUCTIONS=?, NET_BENEFIT=?, "
                            + "STATUS='CALCULATED', PROCESSED_BY=? WHERE MATURITY_ID=?")) {
                        ps.setString(1, mc.isDischargeDocReceived() ? "Y" : "N");
                        ps.setString(2, mc.isIdentityVerified() ? "Y" : "N");
                        ps.setBigDecimal(3, MoneyUtil.scale(mc.getSumAssured()));
                        ps.setBigDecimal(4, MoneyUtil.scale(mc.getVestedBonus()));
                        ps.setBigDecimal(5, MoneyUtil.scale(mc.getTerminalBonus()));
                        ps.setBigDecimal(6, MoneyUtil.scale(mc.getGrossBenefit()));
                        ps.setBigDecimal(7, MoneyUtil.scale(mc.getDeductions()));
                        ps.setBigDecimal(8, MoneyUtil.scale(mc.getNetBenefit()));
                        ps.setString(9, username);
                        ps.setLong(10, existing.getMaturityId());
                        ps.executeUpdate();
                    }
                    mc.setMaturityId(existing.getMaturityId());
                    mc.setMaturityRefNo(existing.getMaturityRefNo());
                    mc.setStatus("CALCULATED");
                }
                conn.commit();
                return findMaturityById(mc.getMaturityId());
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to save maturity calculation", ex);
        }
    }

    public void approveMaturity(long maturityId, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                MaturityCase mc = findMaturityById(maturityId);
                if (mc == null) throw new BusinessRuleException("Maturity case not found.");
                if (!mc.isDischargeDocReceived() || !mc.isIdentityVerified()) {
                    throw new BusinessRuleException("Both Discharge Document and Policyholder Identity verification are required before approval.");
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE BL_MATURITY_CASE SET STATUS = 'APPROVED', APPROVED_BY = ?, APPROVED_AT = CURRENT_TIMESTAMP WHERE MATURITY_ID = ?")) {
                    ps.setString(1, username);
                    ps.setLong(2, maturityId);
                    ps.executeUpdate();
                }
                auditDao.record(conn, "STATUS_CHANGE", "BL_MATURITY_CASE", String.valueOf(maturityId),
                        mc.getMaturityRefNo(), mc.getStatus(), "APPROVED", "Maturity benefit approved", username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to approve maturity case", ex);
        }
    }

    public String settleMaturity(long maturityId, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                MaturityCase mc = findMaturityById(maturityId);
                if (mc == null) throw new BusinessRuleException("Maturity case not found.");
                if (!"APPROVED".equals(mc.getStatus())) {
                    throw new BusinessRuleException("Maturity case must be APPROVED before settlement.");
                }
                String txnNo = seqDao.nextFormattedNumber(conn, "TXN");
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE BL_MATURITY_CASE SET STATUS = 'SETTLED', SETTLED_TXN_NO = ?, SETTLED_AT = CURRENT_TIMESTAMP WHERE MATURITY_ID = ?")) {
                    ps.setString(1, txnNo);
                    ps.setLong(2, maturityId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ups = conn.prepareStatement(
                        "UPDATE BL_POLICY SET STATUS = 'MATURED', NEXT_DUE_DATE = NULL, UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE POLICY_ID = ?")) {
                    ups.setString(1, username);
                    ups.setLong(2, mc.getPolicyId());
                    ups.executeUpdate();
                }
                policyDao.insertStatusHistory(conn, mc.getPolicyId(), "IN_FORCE", "MATURED",
                        "Maturity benefit settled (" + mc.getMaturityRefNo() + ")", txnNo, username, branchId);
                auditDao.record(conn, "FINANCIAL_POST", "BL_MATURITY_CASE", String.valueOf(maturityId),
                        mc.getMaturityRefNo(), "APPROVED", "SETTLED (" + txnNo + ")", "Maturity settled", username, Long.valueOf(branchId));
                conn.commit();
                return txnNo;
            } catch (SQLException | RuntimeException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to settle maturity", ex);
        }
    }

    private SurrenderCalculation loadSurrenderCalc(Connection conn, long surrenderId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM BL_SURRENDER_CALCULATION WHERE SURRENDER_ID = ?")) {
            ps.setLong(1, surrenderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                SurrenderCalculation c = new SurrenderCalculation();
                c.setSurrenderCalcId(rs.getLong("SURRENDER_CALC_ID"));
                c.setSurrenderId(rs.getLong("SURRENDER_ID"));
                c.setPolicyId(rs.getLong("POLICY_ID"));
                c.setCalcDate(DateUtil.fromSqlDate(rs.getDate("CALC_DATE")));
                c.setElapsedYears(rs.getInt("ELAPSED_YEARS"));
                c.setEligiblePremPaid(MoneyUtil.scale(rs.getBigDecimal("ELIGIBLE_PREM_PAID")));
                c.setGsvFactor(MoneyUtil.scaleRate(rs.getBigDecimal("GSV_FACTOR")));
                c.setGuaranteedSurrVal(MoneyUtil.scale(rs.getBigDecimal("GUARANTEED_SURR_VAL")));
                c.setVestedBonus(MoneyUtil.scale(rs.getBigDecimal("VESTED_BONUS")));
                c.setBsvFactor(MoneyUtil.scaleRate(rs.getBigDecimal("BSV_FACTOR")));
                c.setBonusSurrVal(MoneyUtil.scale(rs.getBigDecimal("BONUS_SURR_VAL")));
                c.setDeductions(MoneyUtil.scale(rs.getBigDecimal("DEDUCTIONS")));
                c.setNetSurrenderValue(MoneyUtil.scale(rs.getBigDecimal("NET_SURRENDER_VALUE")));
                c.setFormulaVersion(rs.getString("FORMULA_VERSION"));
                c.setCalculatedBy(rs.getString("CALCULATED_BY"));
                return c;
            }
        }
    }

    private SurrenderRequest mapSurrender(ResultSet rs) throws SQLException {
        SurrenderRequest s = new SurrenderRequest();
        s.setSurrenderId(rs.getLong("SURRENDER_ID"));
        s.setSurrenderRefNo(rs.getString("SURRENDER_REF_NO"));
        s.setPolicyId(rs.getLong("POLICY_ID"));
        s.setPolicyNo(rs.getString("POLICY_NO"));
        s.setCustomerName(rs.getString("CUSTOMER_NAME"));
        s.setRequestDate(DateUtil.fromSqlDate(rs.getDate("REQUEST_DATE")));
        s.setReason(rs.getString("REASON"));
        s.setEligible("Y".equals(rs.getString("ELIGIBLE_FLAG")));
        s.setIneligibleReason(rs.getString("INELIGIBLE_REASON"));
        s.setStatus(rs.getString("STATUS"));
        s.setRequestedBy(rs.getString("REQUESTED_BY"));
        s.setApprovedBy(rs.getString("APPROVED_BY"));
        s.setSettledTxnNo(rs.getString("SETTLED_TXN_NO"));
        s.setBranchId(rs.getLong("BRANCH_ID"));
        return s;
    }

    private MaturityCase mapMaturity(ResultSet rs) throws SQLException {
        MaturityCase m = new MaturityCase();
        m.setMaturityId(rs.getLong("MATURITY_ID"));
        m.setMaturityRefNo(rs.getString("MATURITY_REF_NO"));
        m.setPolicyId(rs.getLong("POLICY_ID"));
        m.setPolicyNo(rs.getString("POLICY_NO"));
        m.setCustomerName(rs.getString("CUSTOMER_NAME"));
        m.setMaturityDate(DateUtil.fromSqlDate(rs.getDate("MATURITY_DATE")));
        m.setDischargeDocReceived("Y".equals(rs.getString("DISCHARGE_DOC_RECD")));
        m.setIdentityVerified("Y".equals(rs.getString("IDENTITY_VERIFIED")));
        m.setSumAssured(MoneyUtil.scale(rs.getBigDecimal("SUM_ASSURED")));
        m.setVestedBonus(MoneyUtil.scale(rs.getBigDecimal("VESTED_BONUS")));
        m.setTerminalBonus(MoneyUtil.scale(rs.getBigDecimal("TERMINAL_BONUS")));
        m.setGrossBenefit(MoneyUtil.scale(rs.getBigDecimal("GROSS_BENEFIT")));
        m.setDeductions(MoneyUtil.scale(rs.getBigDecimal("DEDUCTIONS")));
        m.setNetBenefit(MoneyUtil.scale(rs.getBigDecimal("NET_BENEFIT")));
        m.setStatus(rs.getString("STATUS"));
        m.setProcessedBy(rs.getString("PROCESSED_BY"));
        m.setApprovedBy(rs.getString("APPROVED_BY"));
        m.setSettledTxnNo(rs.getString("SETTLED_TXN_NO"));
        m.setBranchId(rs.getLong("BRANCH_ID"));
        return m;
    }
}
