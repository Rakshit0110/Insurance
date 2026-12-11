package com.blac.lipas.dao;

import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.Product;
import com.blac.lipas.model.ProductRate;
import com.blac.lipas.model.ProductRule;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductDAO {
    private final AuditLogDAO auditDao = new AuditLogDAO();

    public List<Product> listActiveProducts() {
        String sql = "SELECT * FROM BL_PRODUCT WHERE IS_ACTIVE = 'Y' ORDER BY PRODUCT_ID";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapProduct(rs));
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list active products", ex);
        }
    }

    public List<Product> listAllProducts() {
        String sql = "SELECT * FROM BL_PRODUCT ORDER BY PRODUCT_ID";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapProduct(rs));
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list products", ex);
        }
    }

    public Product findById(long productId) {
        String sql = "SELECT * FROM BL_PRODUCT WHERE PRODUCT_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProduct(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to find product", ex);
        }
    }

    public ProductRate findApplicableRate(long productId, int entryAge, int termYears, BigDecimal sumAssured, LocalDate asOfDate) {
        String sql = "SELECT r.*, p.PRODUCT_CODE FROM BL_PRODUCT_RATE r "
                + "JOIN BL_PRODUCT p ON p.PRODUCT_ID = r.PRODUCT_ID "
                + "WHERE r.PRODUCT_ID = ? AND r.IS_ACTIVE = 'Y' "
                + "AND ? BETWEEN r.MIN_AGE AND r.MAX_AGE "
                + "AND ? BETWEEN r.MIN_TERM AND r.MAX_TERM "
                + "AND ? BETWEEN r.MIN_SA AND r.MAX_SA "
                + "AND r.EFFECTIVE_FROM <= ? AND (r.EFFECTIVE_TO IS NULL OR r.EFFECTIVE_TO >= ?) "
                + "ORDER BY r.EFFECTIVE_FROM DESC";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ps.setInt(2, entryAge);
            ps.setInt(3, termYears);
            ps.setBigDecimal(4, sumAssured);
            ps.setDate(5, DateUtil.toSqlDate(asOfDate));
            ps.setDate(6, DateUtil.toSqlDate(asOfDate));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRate(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to lookup product premium rate", ex);
        }
    }

    public List<ProductRate> listRates(Long productId) {
        String sql = "SELECT r.*, p.PRODUCT_CODE FROM BL_PRODUCT_RATE r "
                + "JOIN BL_PRODUCT p ON p.PRODUCT_ID = r.PRODUCT_ID "
                + (productId != null ? " WHERE r.PRODUCT_ID = ? " : "")
                + " ORDER BY r.PRODUCT_ID, r.MIN_AGE, r.MIN_TERM";
        List<ProductRate> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (productId != null) ps.setLong(1, productId.longValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRate(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list product rates", ex);
        }
    }

    public void createProductRate(ProductRate rate, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long rateId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PRODUCT_RATE");
                String sql = "INSERT INTO BL_PRODUCT_RATE (RATE_ID, PRODUCT_ID, MIN_AGE, MAX_AGE, MIN_TERM, MAX_TERM, "
                        + "MIN_SA, MAX_SA, RATE_PER_THOUSAND, HALF_YEARLY_FACTOR, QUARTERLY_FACTOR, MONTHLY_FACTOR, "
                        + "RATE_VERSION, EFFECTIVE_FROM, IS_ACTIVE, CREATED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, rateId);
                    ps.setLong(2, rate.getProductId());
                    ps.setInt(3, rate.getMinAge());
                    ps.setInt(4, rate.getMaxAge());
                    ps.setInt(5, rate.getMinTerm());
                    ps.setInt(6, rate.getMaxTerm());
                    ps.setBigDecimal(7, MoneyUtil.scale(rate.getMinSa()));
                    ps.setBigDecimal(8, MoneyUtil.scale(rate.getMaxSa()));
                    ps.setBigDecimal(9, MoneyUtil.scaleRate(rate.getRatePerThousand()));
                    ps.setBigDecimal(10, MoneyUtil.scaleRate(rate.getHalfYearlyFactor()));
                    ps.setBigDecimal(11, MoneyUtil.scaleRate(rate.getQuarterlyFactor()));
                    ps.setBigDecimal(12, MoneyUtil.scaleRate(rate.getMonthlyFactor()));
                    ps.setString(13, rate.getRateVersion().trim());
                    ps.setDate(14, DateUtil.toSqlDate(rate.getEffectiveFrom()));
                    ps.setString(15, username);
                    ps.executeUpdate();
                }
                auditDao.record(conn, "CONFIG_CHANGE", "BL_PRODUCT_RATE", String.valueOf(rateId),
                        rate.getRateVersion(), null, "Rate=" + rate.getRatePerThousand(),
                        "Added effective-dated premium rate", username, null);
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to create product rate", ex);
        }
    }

    public Map<String, String> getRuleMap(long productId) {
        String sql = "SELECT RULE_CODE, RULE_VALUE FROM BL_PRODUCT_RULE WHERE PRODUCT_ID = ? AND IS_ACTIVE = 'Y' AND EFFECTIVE_TO IS NULL";
        Map<String, String> map = new HashMap<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString("RULE_CODE"), rs.getString("RULE_VALUE"));
            }
            return map;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load product rules", ex);
        }
    }

    public List<ProductRule> listRules(long productId) {
        String sql = "SELECT * FROM BL_PRODUCT_RULE WHERE PRODUCT_ID = ? AND IS_ACTIVE = 'Y' AND EFFECTIVE_TO IS NULL ORDER BY RULE_CODE";
        List<ProductRule> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductRule r = new ProductRule();
                    r.setRuleId(rs.getLong("RULE_ID"));
                    r.setProductId(rs.getLong("PRODUCT_ID"));
                    r.setRuleCode(rs.getString("RULE_CODE"));
                    r.setRuleValue(rs.getString("RULE_VALUE"));
                    r.setDescription(rs.getString("DESCRIPTION"));
                    r.setEffectiveFrom(DateUtil.fromSqlDate(rs.getDate("EFFECTIVE_FROM")));
                    r.setActive(true);
                    list.add(r);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list product rules", ex);
        }
    }

    public void createProduct(Product p, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_PRODUCT");
                String sql = "INSERT INTO BL_PRODUCT (PRODUCT_ID, PRODUCT_CODE, PRODUCT_NAME, PLAN_TYPE, MIN_ENTRY_AGE, MAX_ENTRY_AGE, "
                        + "MIN_TERM_YEARS, MAX_TERM_YEARS, MIN_SUM_ASSURED, MAX_SUM_ASSURED, PARTIAL_PAYMENT_YN, TAX_LEVY_PCT, EFFECTIVE_FROM, IS_ACTIVE, CREATED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, id);
                    ps.setString(2, p.getProductCode().trim().toUpperCase());
                    ps.setString(3, p.getProductName().trim());
                    ps.setString(4, p.getPlanType());
                    ps.setInt(5, p.getMinEntryAge());
                    ps.setInt(6, p.getMaxEntryAge());
                    ps.setInt(7, p.getMinTermYears());
                    ps.setInt(8, p.getMaxTermYears());
                    ps.setBigDecimal(9, MoneyUtil.scale(p.getMinSumAssured()));
                    ps.setBigDecimal(10, MoneyUtil.scale(p.getMaxSumAssured()));
                    ps.setString(11, p.isPartialPaymentAllowed() ? "Y" : "N");
                    ps.setBigDecimal(12, MoneyUtil.scale(p.getTaxLevyPct()));
                    ps.setDate(13, DateUtil.toSqlDate(p.getEffectiveFrom()));
                    ps.setString(14, username);
                    ps.executeUpdate();
                }
                auditDao.record(conn, "CONFIG_CHANGE", "BL_PRODUCT", String.valueOf(id), p.getProductCode(),
                        null, p.getProductName(), "Created product master", username, null);
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to create product", ex);
        }
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getLong("PRODUCT_ID"));
        p.setProductCode(rs.getString("PRODUCT_CODE"));
        p.setProductName(rs.getString("PRODUCT_NAME"));
        p.setPlanType(rs.getString("PLAN_TYPE"));
        p.setMinEntryAge(rs.getInt("MIN_ENTRY_AGE"));
        p.setMaxEntryAge(rs.getInt("MAX_ENTRY_AGE"));
        p.setMinTermYears(rs.getInt("MIN_TERM_YEARS"));
        p.setMaxTermYears(rs.getInt("MAX_TERM_YEARS"));
        p.setMinSumAssured(MoneyUtil.scale(rs.getBigDecimal("MIN_SUM_ASSURED")));
        p.setMaxSumAssured(MoneyUtil.scale(rs.getBigDecimal("MAX_SUM_ASSURED")));
        p.setPartialPaymentAllowed("Y".equals(rs.getString("PARTIAL_PAYMENT_YN")));
        p.setTaxLevyPct(MoneyUtil.scale(rs.getBigDecimal("TAX_LEVY_PCT")));
        p.setEffectiveFrom(DateUtil.fromSqlDate(rs.getDate("EFFECTIVE_FROM")));
        p.setEffectiveTo(DateUtil.fromSqlDate(rs.getDate("EFFECTIVE_TO")));
        p.setActive("Y".equals(rs.getString("IS_ACTIVE")));
        return p;
    }

    private ProductRate mapRate(ResultSet rs) throws SQLException {
        ProductRate r = new ProductRate();
        r.setRateId(rs.getLong("RATE_ID"));
        r.setProductId(rs.getLong("PRODUCT_ID"));
        r.setProductCode(rs.getString("PRODUCT_CODE"));
        r.setMinAge(rs.getInt("MIN_AGE"));
        r.setMaxAge(rs.getInt("MAX_AGE"));
        r.setMinTerm(rs.getInt("MIN_TERM"));
        r.setMaxTerm(rs.getInt("MAX_TERM"));
        r.setMinSa(MoneyUtil.scale(rs.getBigDecimal("MIN_SA")));
        r.setMaxSa(MoneyUtil.scale(rs.getBigDecimal("MAX_SA")));
        r.setRatePerThousand(MoneyUtil.scaleRate(rs.getBigDecimal("RATE_PER_THOUSAND")));
        r.setHalfYearlyFactor(MoneyUtil.scaleRate(rs.getBigDecimal("HALF_YEARLY_FACTOR")));
        r.setQuarterlyFactor(MoneyUtil.scaleRate(rs.getBigDecimal("QUARTERLY_FACTOR")));
        r.setMonthlyFactor(MoneyUtil.scaleRate(rs.getBigDecimal("MONTHLY_FACTOR")));
        r.setRateVersion(rs.getString("RATE_VERSION"));
        r.setEffectiveFrom(DateUtil.fromSqlDate(rs.getDate("EFFECTIVE_FROM")));
        r.setEffectiveTo(DateUtil.fromSqlDate(rs.getDate("EFFECTIVE_TO")));
        r.setActive("Y".equals(rs.getString("IS_ACTIVE")));
        return r;
    }
}
