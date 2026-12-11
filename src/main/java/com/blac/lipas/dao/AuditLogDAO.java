package com.blac.lipas.dao;

import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.AuditLog;
import com.blac.lipas.util.PaginatedResult;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAO {

    public void record(Connection conn, String eventType, String entityName, String entityId,
                       String businessRef, String oldValue, String newValue,
                       String changeReason, String username, Long branchId) throws SQLException {
        long auditId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_AUDIT_LOG");
        String sql = "INSERT INTO BL_AUDIT_LOG (AUDIT_ID, EVENT_TYPE, ENTITY_NAME, ENTITY_ID, BUSINESS_REF, "
                + "OLD_VALUE, NEW_VALUE, CHANGE_REASON, USERNAME, BRANCH_ID) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, auditId);
            ps.setString(2, eventType);
            ps.setString(3, entityName);
            ps.setString(4, entityId);
            ps.setString(5, businessRef);
            ps.setString(6, truncate(oldValue, 990));
            ps.setString(7, truncate(newValue, 990));
            ps.setString(8, truncate(changeReason, 390));
            ps.setString(9, username == null ? "SYSTEM" : username);
            if (branchId == null) {
                ps.setNull(10, java.sql.Types.NUMERIC);
            } else {
                ps.setLong(10, branchId.longValue());
            }
            ps.executeUpdate();
        }
    }

    public void recordStandalone(String eventType, String entityName, String entityId,
                                 String businessRef, String oldValue, String newValue,
                                 String changeReason, String username, Long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            record(conn, eventType, entityName, entityId, businessRef, oldValue, newValue, changeReason, username, branchId);
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to write audit log", ex);
        }
    }

    public PaginatedResult<AuditLog> search(String eventType, String username, String businessRef, int page, int pageSize) {
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (eventType != null && !eventType.trim().isEmpty()) {
            where.append(" AND EVENT_TYPE = ? ");
            params.add(eventType.trim());
        }
        if (username != null && !username.trim().isEmpty()) {
            where.append(" AND UPPER(USERNAME) LIKE ? ");
            params.add("%" + username.trim().toUpperCase() + "%");
        }
        if (businessRef != null && !businessRef.trim().isEmpty()) {
            where.append(" AND UPPER(BUSINESS_REF) LIKE ? ");
            params.add("%" + businessRef.trim().toUpperCase() + "%");
        }

        String countSql = "SELECT COUNT(*) FROM BL_AUDIT_LOG " + where;
        String dataSql = "SELECT * FROM (SELECT a.*, ROWNUM rn FROM ("
                + "SELECT AUDIT_ID, EVENT_TYPE, ENTITY_NAME, ENTITY_ID, BUSINESS_REF, OLD_VALUE, NEW_VALUE, "
                + "CHANGE_REASON, USERNAME, BRANCH_ID, EVENT_AT FROM BL_AUDIT_LOG " + where
                + " ORDER BY EVENT_AT DESC, AUDIT_ID DESC) a WHERE ROWNUM <= ?) WHERE rn > ?";

        try (Connection conn = DbConnectionManager.getConnection()) {
            int total = 0;
            try (PreparedStatement cps = conn.prepareStatement(countSql)) {
                bindParams(cps, params);
                try (ResultSet crs = cps.executeQuery()) {
                    if (crs.next()) {
                        total = crs.getInt(1);
                    }
                }
            }
            int offset = (Math.max(1, page) - 1) * pageSize;
            int maxRow = offset + pageSize;
            List<AuditLog> list = new ArrayList<>();
            try (PreparedStatement dps = conn.prepareStatement(dataSql)) {
                int idx = bindParams(dps, params);
                dps.setInt(idx++, maxRow);
                dps.setInt(idx, offset);
                try (ResultSet rs = dps.executeQuery()) {
                    while (rs.next()) {
                        AuditLog log = new AuditLog();
                        log.setAuditId(rs.getLong("AUDIT_ID"));
                        log.setEventType(rs.getString("EVENT_TYPE"));
                        log.setEntityName(rs.getString("ENTITY_NAME"));
                        log.setEntityId(rs.getString("ENTITY_ID"));
                        log.setBusinessRef(rs.getString("BUSINESS_REF"));
                        log.setOldValue(rs.getString("OLD_VALUE"));
                        log.setNewValue(rs.getString("NEW_VALUE"));
                        log.setChangeReason(rs.getString("CHANGE_REASON"));
                        log.setUsername(rs.getString("USERNAME"));
                        long b = rs.getLong("BRANCH_ID");
                        log.setBranchId(rs.wasNull() ? null : Long.valueOf(b));
                        log.setEventAt(rs.getTimestamp("EVENT_AT"));
                        list.add(log);
                    }
                }
            }
            return new PaginatedResult<>(list, page, pageSize, total);
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to search audit logs", ex);
        }
    }

    private int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int idx = 1;
        for (Object p : params) {
            ps.setObject(idx++, p);
        }
        return idx;
    }

    private String truncate(String val, int max) {
        if (val == null) return null;
        return val.length() <= max ? val : val.substring(0, max);
    }
}
