package com.blac.lipas.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Controlled human-readable business number generator backed by BL_SEQUENCE_CONTROL.
 * Must be invoked inside a JDBC transaction (row locked via FOR UPDATE).
 */
public class SequenceControlDAO {

    public String nextFormattedNumber(Connection conn, String seqKey) throws SQLException {
        String selectSql = "SELECT PREFIX, CURRENT_VAL, PAD_LENGTH FROM BL_SEQUENCE_CONTROL WHERE SEQ_KEY = ? FOR UPDATE";
        String updateSql = "UPDATE BL_SEQUENCE_CONTROL SET CURRENT_VAL = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE SEQ_KEY = ?";

        String prefix;
        long nextVal;
        int padLength;

        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, seqKey);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Missing BL_SEQUENCE_CONTROL row for key: " + seqKey);
                }
                prefix = rs.getString("PREFIX");
                nextVal = rs.getLong("CURRENT_VAL") + 1L;
                padLength = rs.getInt("PAD_LENGTH");
            }
        }

        try (PreparedStatement ups = conn.prepareStatement(updateSql)) {
            ups.setLong(1, nextVal);
            ups.setString(2, seqKey);
            ups.executeUpdate();
        }

        return formatNumber(prefix, nextVal, padLength);
    }

    public static String formatNumber(String prefix, long value, int padLength) {
        String numStr = Long.toString(value);
        StringBuilder sb = new StringBuilder(prefix);
        for (int i = numStr.length(); i < padLength; i++) {
            sb.append('0');
        }
        sb.append(numStr);
        return sb.toString();
    }
}
