package com.blac.lipas.dao;

import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.Agent;
import com.blac.lipas.model.Branch;
import com.blac.lipas.model.BusinessParameter;
import com.blac.lipas.model.DashboardSummary;
import com.blac.lipas.model.Role;
import com.blac.lipas.model.User;
import com.blac.lipas.model.WorkQueueItem;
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

public class SystemDAO {

    public User findUserByUsername(String username) {
        String sql = "SELECT u.USER_ID, u.USERNAME, u.FULL_NAME, u.EMPLOYEE_CODE, u.BRANCH_ID, "
                + "b.BRANCH_CODE, b.BRANCH_NAME, r.ROLE_ID, r.ROLE_CODE, r.ROLE_NAME, "
                + "u.PASSWORD_HASH, u.PASSWORD_SALT, u.FORCE_PWD_CHANGE, u.FAILED_ATTEMPTS, "
                + "u.LAST_LOGIN_AT, u.IS_ACTIVE "
                + "FROM BL_USER u "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = u.BRANCH_ID "
                + "JOIN BL_USER_ROLE ur ON ur.USER_ID = u.USER_ID AND ur.IS_PRIMARY = 'Y' "
                + "JOIN BL_ROLE r ON r.ROLE_ID = ur.ROLE_ID "
                + "WHERE UPPER(u.USERNAME) = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load user details", ex);
        }
    }

    public void recordLoginSuccess(long userId) {
        String sql = "UPDATE BL_USER SET FAILED_ATTEMPTS = 0, LAST_LOGIN_AT = CURRENT_TIMESTAMP, UPDATED_AT = CURRENT_TIMESTAMP WHERE USER_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update login timestamp", ex);
        }
    }

    public void recordLoginFailure(long userId) {
        String sql = "UPDATE BL_USER SET FAILED_ATTEMPTS = FAILED_ATTEMPTS + 1, UPDATED_AT = CURRENT_TIMESTAMP WHERE USER_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update failed attempt count", ex);
        }
    }

    public void updatePassword(long userId, String newHash, String newSalt, boolean forcePwdChange, String updatedBy) {
        String sql = "UPDATE BL_USER SET PASSWORD_HASH = ?, PASSWORD_SALT = ?, FORCE_PWD_CHANGE = ?, "
                + "UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE USER_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setString(2, newSalt);
            ps.setString(3, forcePwdChange ? "Y" : "N");
            ps.setString(4, updatedBy);
            ps.setLong(5, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update password", ex);
        }
    }

    public LocalDate getCurrentBusinessDate() {
        String val = getBusinessParameterValue("CURRENT_BUSINESS_DATE");
        if (val != null) {
            try {
                return LocalDate.parse(val.trim());
            } catch (Exception ignored) {
            }
        }
        return LocalDate.of(2005, 3, 15);
    }

    public String getBusinessParameterValue(String paramKey) {
        String sql = "SELECT PARAM_VALUE FROM BL_BUSINESS_PARAMETER WHERE PARAM_KEY = ? "
                + "AND EFFECTIVE_TO IS NULL ORDER BY EFFECTIVE_FROM DESC";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paramKey);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to read business parameter: " + paramKey, ex);
        }
    }

    public List<BusinessParameter> listBusinessParameters() {
        String sql = "SELECT PARAM_ID, PARAM_KEY, PARAM_VALUE, DESCRIPTION, EFFECTIVE_FROM, UPDATED_BY "
                + "FROM BL_BUSINESS_PARAMETER WHERE EFFECTIVE_TO IS NULL ORDER BY PARAM_KEY";
        List<BusinessParameter> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BusinessParameter p = new BusinessParameter();
                p.setParamId(rs.getLong("PARAM_ID"));
                p.setParamKey(rs.getString("PARAM_KEY"));
                p.setParamValue(rs.getString("PARAM_VALUE"));
                p.setDescription(rs.getString("DESCRIPTION"));
                p.setEffectiveFrom(DateUtil.fromSqlDate(rs.getDate("EFFECTIVE_FROM")));
                p.setUpdatedBy(rs.getString("UPDATED_BY"));
                list.add(p);
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list business parameters", ex);
        }
    }

    public void updateBusinessParameter(String paramKey, String newValue, String updatedBy) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String closeSql = "UPDATE BL_BUSINESS_PARAMETER SET EFFECTIVE_TO = CURRENT_DATE WHERE PARAM_KEY = ? AND EFFECTIVE_TO IS NULL";
                try (PreparedStatement ps = conn.prepareStatement(closeSql)) {
                    ps.setString(1, paramKey);
                    ps.executeUpdate();
                }
                long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_BUSINESS_PARAMETER");
                String insertSql = "INSERT INTO BL_BUSINESS_PARAMETER (PARAM_ID, PARAM_KEY, PARAM_VALUE, DESCRIPTION, EFFECTIVE_FROM, UPDATED_BY) "
                        + "VALUES (?, ?, ?, 'Updated via Administration Console', CURRENT_DATE, ?)";
                try (PreparedStatement ips = conn.prepareStatement(insertSql)) {
                    ips.setLong(1, id);
                    ips.setString(2, paramKey);
                    ips.setString(3, newValue);
                    ips.setString(4, updatedBy);
                    ips.executeUpdate();
                }
                new AuditLogDAO().record(conn, "CONFIG_CHANGE", "BL_BUSINESS_PARAMETER", String.valueOf(id),
                        paramKey, null, newValue, "Parameter effective-dated update", updatedBy, null);
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update business parameter", ex);
        }
    }

    public List<Branch> listBranches() {
        String sql = "SELECT BRANCH_ID, BRANCH_CODE, BRANCH_NAME, REGION_NAME, CITY, STATE, ADDRESS_LINE, PHONE, IS_ACTIVE FROM BL_BRANCH ORDER BY BRANCH_CODE";
        List<Branch> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Branch b = new Branch();
                b.setBranchId(rs.getLong("BRANCH_ID"));
                b.setBranchCode(rs.getString("BRANCH_CODE"));
                b.setBranchName(rs.getString("BRANCH_NAME"));
                b.setRegionName(rs.getString("REGION_NAME"));
                b.setCity(rs.getString("CITY"));
                b.setState(rs.getString("STATE"));
                b.setAddressLine(rs.getString("ADDRESS_LINE"));
                b.setPhone(rs.getString("PHONE"));
                b.setActive("Y".equals(rs.getString("IS_ACTIVE")));
                list.add(b);
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list branches", ex);
        }
    }

    public void createBranch(Branch b, String createdBy) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long id = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_BRANCH");
                String sql = "INSERT INTO BL_BRANCH (BRANCH_ID, BRANCH_CODE, BRANCH_NAME, REGION_NAME, CITY, STATE, ADDRESS_LINE, PHONE, IS_ACTIVE, CREATED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, id);
                    ps.setString(2, b.getBranchCode().trim().toUpperCase());
                    ps.setString(3, b.getBranchName().trim());
                    ps.setString(4, b.getRegionName().trim());
                    ps.setString(5, b.getCity().trim());
                    ps.setString(6, b.getState().trim());
                    ps.setString(7, b.getAddressLine().trim());
                    ps.setString(8, b.getPhone());
                    ps.setString(9, createdBy);
                    ps.executeUpdate();
                }
                new AuditLogDAO().record(conn, "CONFIG_CHANGE", "BL_BRANCH", String.valueOf(id), b.getBranchCode(),
                        null, b.getBranchName(), "Created new branch", createdBy, null);
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to create branch", ex);
        }
    }

    public List<Role> listRoles() {
        String sql = "SELECT ROLE_ID, ROLE_CODE, ROLE_NAME, DESCRIPTION, IS_ACTIVE FROM BL_ROLE ORDER BY ROLE_ID";
        List<Role> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Role r = new Role();
                r.setRoleId(rs.getLong("ROLE_ID"));
                r.setRoleCode(rs.getString("ROLE_CODE"));
                r.setRoleName(rs.getString("ROLE_NAME"));
                r.setDescription(rs.getString("DESCRIPTION"));
                r.setActive("Y".equals(rs.getString("IS_ACTIVE")));
                list.add(r);
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list roles", ex);
        }
    }

    public List<User> listUsers() {
        String sql = "SELECT u.USER_ID, u.USERNAME, u.FULL_NAME, u.EMPLOYEE_CODE, u.BRANCH_ID, "
                + "b.BRANCH_CODE, b.BRANCH_NAME, r.ROLE_ID, r.ROLE_CODE, r.ROLE_NAME, "
                + "u.PASSWORD_HASH, u.PASSWORD_SALT, u.FORCE_PWD_CHANGE, u.FAILED_ATTEMPTS, u.LAST_LOGIN_AT, u.IS_ACTIVE "
                + "FROM BL_USER u JOIN BL_BRANCH b ON b.BRANCH_ID = u.BRANCH_ID "
                + "JOIN BL_USER_ROLE ur ON ur.USER_ID = u.USER_ID AND ur.IS_PRIMARY = 'Y' "
                + "JOIN BL_ROLE r ON r.ROLE_ID = ur.ROLE_ID ORDER BY u.USERNAME";
        List<User> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list users", ex);
        }
    }

    public void createUser(User u, String pwdHash, String pwdSalt, String createdBy) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long userId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_USER");
                String uSql = "INSERT INTO BL_USER (USER_ID, USERNAME, FULL_NAME, EMPLOYEE_CODE, BRANCH_ID, PASSWORD_HASH, PASSWORD_SALT, FORCE_PWD_CHANGE, IS_ACTIVE, CREATED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Y', 'Y', ?)";
                try (PreparedStatement ps = conn.prepareStatement(uSql)) {
                    ps.setLong(1, userId);
                    ps.setString(2, u.getUsername().trim().toLowerCase());
                    ps.setString(3, u.getFullName().trim());
                    ps.setString(4, u.getEmployeeCode().trim().toUpperCase());
                    ps.setLong(5, u.getBranchId());
                    ps.setString(6, pwdHash);
                    ps.setString(7, pwdSalt);
                    ps.setString(8, createdBy);
                    ps.executeUpdate();
                }
                long urId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_USER_ROLE");
                String urSql = "INSERT INTO BL_USER_ROLE (USER_ROLE_ID, USER_ID, ROLE_ID, IS_PRIMARY, ASSIGNED_BY) VALUES (?, ?, ?, 'Y', ?)";
                try (PreparedStatement ps = conn.prepareStatement(urSql)) {
                    ps.setLong(1, urId);
                    ps.setLong(2, userId);
                    ps.setLong(3, u.getRoleId());
                    ps.setString(4, createdBy);
                    ps.executeUpdate();
                }
                new AuditLogDAO().record(conn, "CREATE", "BL_USER", String.valueOf(userId), u.getUsername(),
                        null, "ROLE_ID=" + u.getRoleId(), "New employee user provisioned", createdBy, null);
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to create user", ex);
        }
    }

    public void toggleUserActive(long userId, boolean active, String updatedBy) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE BL_USER SET IS_ACTIVE = ?, FAILED_ATTEMPTS = 0, UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE USER_ID = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, active ? "Y" : "N");
                    ps.setString(2, updatedBy);
                    ps.setLong(3, userId);
                    ps.executeUpdate();
                }
                new AuditLogDAO().record(conn, "CONFIG_CHANGE", "BL_USER", String.valueOf(userId), String.valueOf(userId),
                        null, active ? "ACTIVE" : "INACTIVE", "User status toggled", updatedBy, null);
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update user status", ex);
        }
    }

    public List<Agent> listActiveAgents() {
        String sql = "SELECT AGENT_ID, AGENT_CODE, AGENT_NAME, BRANCH_ID, LICENSE_REF, PHONE, IS_ACTIVE FROM BL_AGENT WHERE IS_ACTIVE = 'Y' ORDER BY AGENT_NAME";
        List<Agent> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Agent a = new Agent();
                a.setAgentId(rs.getLong("AGENT_ID"));
                a.setAgentCode(rs.getString("AGENT_CODE"));
                a.setAgentName(rs.getString("AGENT_NAME"));
                a.setBranchId(rs.getLong("BRANCH_ID"));
                a.setLicenseRef(rs.getString("LICENSE_REF"));
                a.setPhone(rs.getString("PHONE"));
                a.setActive(true);
                list.add(a);
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to list agents", ex);
        }
    }

    public DashboardSummary loadDashboardSummary(LocalDate businessDate) {
        DashboardSummary summary = new DashboardSummary();
        try (Connection conn = DbConnectionManager.getConnection()) {
            summary.setPendingProposals(queryCount(conn, "SELECT COUNT(*) FROM BL_PROPOSAL WHERE STATUS IN ('SUBMITTED','UNDER_REVIEW','ADDITIONAL_INFO_REQUIRED')"));
            summary.setPoliciesAwaitingIssue(queryCount(conn, "SELECT COUNT(*) FROM BL_PROPOSAL WHERE STATUS = 'READY_FOR_ISSUE'"));
            summary.setClaimsAwaitingAction(queryCount(conn, "SELECT COUNT(*) FROM BL_DEATH_CLAIM WHERE STATUS NOT IN ('SETTLED','REJECTED')"));
            summary.setLapsedPoliciesCount(queryCount(conn, "SELECT COUNT(*) FROM BL_POLICY WHERE STATUS = 'LAPSED'"));
            summary.setPendingSurrendersCount(queryCount(conn, "SELECT COUNT(*) FROM BL_SURRENDER_REQUEST WHERE STATUS IN ('QUOTED','PENDING_APPROVAL','APPROVED')"));

            String matSql = "SELECT COUNT(*) FROM BL_POLICY WHERE STATUS = 'IN_FORCE' AND MATURITY_DATE <= ?";
            try (PreparedStatement ps = conn.prepareStatement(matSql)) {
                ps.setDate(1, DateUtil.toSqlDate(businessDate.plusDays(60)));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) summary.setMaturityDueCount(rs.getInt(1));
                }
            }

            String collSql = "SELECT COUNT(*), NVL(SUM(AMOUNT_RECEIVED), 0) FROM BL_PREMIUM_RECEIPT WHERE COLLECTION_DATE = ? AND STATUS = 'POSTED'";
            try (PreparedStatement ps = conn.prepareStatement(collSql)) {
                ps.setDate(1, DateUtil.toSqlDate(businessDate));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        summary.setReceiptsIssuedToday(rs.getInt(1));
                        BigDecimal sum = rs.getBigDecimal(2);
                        summary.setPremiumsCollectedToday(sum == null ? MoneyUtil.ZERO : MoneyUtil.scale(sum));
                    }
                }
            }
            return summary;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load dashboard summary", ex);
        }
    }

    public List<WorkQueueItem> loadWorkQueue(String roleCode, String username) {
        List<WorkQueueItem> items = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection()) {
            if ("UNDERWRITER".equals(roleCode) || "BRANCH_MANAGER".equals(roleCode) || "SYS_ADMIN".equals(roleCode)) {
                String sql = "SELECT p.PROPOSAL_ID, p.PROPOSAL_NO, c.FULL_NAME, p.STATUS, p.PROPOSAL_DATE "
                        + "FROM BL_PROPOSAL p JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.PROPOSER_CUSTOMER_ID "
                        + "WHERE p.STATUS IN ('SUBMITTED','UNDER_REVIEW','ADDITIONAL_INFO_REQUIRED') ORDER BY p.PROPOSAL_DATE";
                try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        WorkQueueItem item = new WorkQueueItem();
                        item.setModule("Underwriting");
                        item.setReferenceNo(rs.getString("PROPOSAL_NO"));
                        item.setTitle("Proposal - " + rs.getString("FULL_NAME"));
                        item.setStatus(rs.getString("STATUS"));
                        item.setDueOrDate(DateUtil.formatDisplay(rs.getDate("PROPOSAL_DATE")));
                        item.setActionUrl("/underwritingReview.do?proposalId=" + rs.getLong("PROPOSAL_ID"));
                        items.add(item);
                    }
                }
            }
            if ("BRANCH_CLERK".equals(roleCode) || "AGENT_DESK".equals(roleCode) || "BRANCH_MANAGER".equals(roleCode) || "SYS_ADMIN".equals(roleCode)) {
                String sql = "SELECT p.PROPOSAL_ID, p.PROPOSAL_NO, c.FULL_NAME, p.STATUS, p.PROPOSAL_DATE "
                        + "FROM BL_PROPOSAL p JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.PROPOSER_CUSTOMER_ID "
                        + "WHERE p.STATUS IN ('DRAFT','READY_FOR_ISSUE') ORDER BY p.PROPOSAL_DATE";
                try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        WorkQueueItem item = new WorkQueueItem();
                        String st = rs.getString("STATUS");
                        item.setModule("READY_FOR_ISSUE".equals(st) ? "Policy Issuance" : "Proposal");
                        item.setReferenceNo(rs.getString("PROPOSAL_NO"));
                        item.setTitle(rs.getString("FULL_NAME"));
                        item.setStatus(st);
                        item.setDueOrDate(DateUtil.formatDisplay(rs.getDate("PROPOSAL_DATE")));
                        item.setActionUrl("READY_FOR_ISSUE".equals(st)
                                ? "/policyIssue.do?proposalId=" + rs.getLong("PROPOSAL_ID")
                                : "/proposalSummary.do?proposalId=" + rs.getLong("PROPOSAL_ID"));
                        items.add(item);
                    }
                }
            }
            if ("CASHIER".equals(roleCode) || "SERVICING_OFFICER".equals(roleCode) || "BRANCH_MANAGER".equals(roleCode)) {
                String sql = "SELECT p.POLICY_ID, p.POLICY_NO, c.FULL_NAME, p.STATUS, p.NEXT_DUE_DATE "
                        + "FROM BL_POLICY p JOIN BL_CUSTOMER c ON c.CUSTOMER_ID = p.CUSTOMER_ID "
                        + "WHERE p.STATUS IN ('PREMIUM_DUE','GRACE_PERIOD','LAPSED') ORDER BY p.NEXT_DUE_DATE";
                try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        WorkQueueItem item = new WorkQueueItem();
                        String st = rs.getString("STATUS");
                        item.setModule("LAPSED".equals(st) ? "Revival" : "Premium Due");
                        item.setReferenceNo(rs.getString("POLICY_NO"));
                        item.setTitle(rs.getString("FULL_NAME"));
                        item.setStatus(st);
                        item.setDueOrDate(DateUtil.formatDisplay(rs.getDate("NEXT_DUE_DATE")));
                        item.setActionUrl("LAPSED".equals(st)
                                ? "/revivalApplication.do?policyNo=" + rs.getString("POLICY_NO")
                                : "/premiumCollection.do?policyNo=" + rs.getString("POLICY_NO"));
                        items.add(item);
                    }
                }
            }
            if ("CLAIMS_OFFICER".equals(roleCode) || "BRANCH_MANAGER".equals(roleCode) || "SYS_ADMIN".equals(roleCode)) {
                String sql = "SELECT dc.CLAIM_ID, dc.CLAIM_NO, p.POLICY_NO, dc.CLAIMANT_NAME, dc.STATUS, dc.INTIMATION_DATE "
                        + "FROM BL_DEATH_CLAIM dc JOIN BL_POLICY p ON p.POLICY_ID = dc.POLICY_ID "
                        + "WHERE dc.STATUS NOT IN ('SETTLED','REJECTED') ORDER BY dc.INTIMATION_DATE";
                try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        WorkQueueItem item = new WorkQueueItem();
                        item.setModule("Death Claim");
                        item.setReferenceNo(rs.getString("CLAIM_NO"));
                        item.setTitle(rs.getString("POLICY_NO") + " - " + rs.getString("CLAIMANT_NAME"));
                        item.setStatus(rs.getString("STATUS"));
                        item.setDueOrDate(DateUtil.formatDisplay(rs.getDate("INTIMATION_DATE")));
                        item.setActionUrl("/deathClaimAssessment.do?claimId=" + rs.getLong("CLAIM_ID"));
                        items.add(item);
                    }
                }
            }
            return items;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load employee work queue", ex);
        }
    }

    private int queryCount(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getLong("USER_ID"));
        u.setUsername(rs.getString("USERNAME"));
        u.setFullName(rs.getString("FULL_NAME"));
        u.setEmployeeCode(rs.getString("EMPLOYEE_CODE"));
        u.setBranchId(rs.getLong("BRANCH_ID"));
        u.setBranchCode(rs.getString("BRANCH_CODE"));
        u.setBranchName(rs.getString("BRANCH_NAME"));
        u.setRoleId(rs.getLong("ROLE_ID"));
        u.setRoleCode(rs.getString("ROLE_CODE"));
        u.setRoleName(rs.getString("ROLE_NAME"));
        u.setPasswordHash(rs.getString("PASSWORD_HASH"));
        u.setPasswordSalt(rs.getString("PASSWORD_SALT"));
        u.setForcePwdChange("Y".equals(rs.getString("FORCE_PWD_CHANGE")));
        u.setFailedAttempts(rs.getInt("FAILED_ATTEMPTS"));
        u.setLastLoginAt(rs.getTimestamp("LAST_LOGIN_AT"));
        u.setActive("Y".equals(rs.getString("IS_ACTIVE")));
        return u;
    }
}
