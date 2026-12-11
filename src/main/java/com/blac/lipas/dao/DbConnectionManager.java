package com.blac.lipas.dao;

import com.blac.lipas.exception.DataAccessException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import org.apache.log4j.Logger;

/**
 * Central JDBC connection manager for Oracle 19c.
 * Reads configuration from:
 *  1) Tomcat JNDI DataSource (if db.jndi.name is configured), or
 *  2) System property -Dlipas.db.config=/path/to/database.properties, or
 *  3) Classpath resource /database.properties
 */
public final class DbConnectionManager {
    private static final Logger LOG = Logger.getLogger(DbConnectionManager.class);
    private static final Properties CONFIG = new Properties();
    private static DataSource jndiDataSource;
    private static boolean initialized = false;

    private DbConnectionManager() {
    }

    private static synchronized void initIfNeeded() {
        if (initialized) {
            return;
        }
        String externalPath = System.getProperty("lipas.db.config");
        try {
            if (externalPath != null && !externalPath.trim().isEmpty()) {
                try (InputStream in = new FileInputStream(externalPath.trim())) {
                    CONFIG.load(in);
                }
            } else {
                try (InputStream in = DbConnectionManager.class.getResourceAsStream("/database.properties")) {
                    if (in != null) {
                        CONFIG.load(in);
                    }
                }
            }
        } catch (IOException ex) {
            throw new DataAccessException("Failed to load database.properties configuration", ex);
        }

        String jndiName = CONFIG.getProperty("db.jndi.name", "").trim();
        if (!jndiName.isEmpty()) {
            try {
                Context ctx = new InitialContext();
                jndiDataSource = (DataSource) ctx.lookup(jndiName);
                LOG.info("Initialized JNDI DataSource: " + jndiName);
            } catch (NamingException ex) {
                throw new DataAccessException("Unable to lookup JNDI DataSource: " + jndiName, ex);
            }
        } else {
            String driver = CONFIG.getProperty("db.driver", "oracle.jdbc.OracleDriver").trim();
            try {
                Class.forName(driver);
            } catch (ClassNotFoundException ex) {
                LOG.warn("JDBC driver class not found on classpath during init: " + driver);
            }
        }
        initialized = true;
    }

    public static Connection getConnection() throws SQLException {
        initIfNeeded();
        if (jndiDataSource != null) {
            return jndiDataSource.getConnection();
        }
        String url = System.getProperty("lipas.db.url", CONFIG.getProperty("db.url", ""));
        String user = System.getProperty("lipas.db.username", CONFIG.getProperty("db.username", ""));
        String password = System.getProperty("lipas.db.password", CONFIG.getProperty("db.password", ""));
        if (url == null || url.trim().isEmpty()) {
            throw new SQLException("Database URL is not configured. Copy database.properties.example to database.properties or configure JNDI.");
        }
        return DriverManager.getConnection(url.trim(), user.trim(), password);
    }

    public static long nextSequenceVal(Connection conn, String sequenceName) throws SQLException {
        String sql = "SELECT " + sequenceName + ".NEXTVAL FROM DUAL";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
            throw new SQLException("Failed to fetch sequence value for " + sequenceName);
        }
    }

    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                LOG.warn("Rollback failed", ex);
            }
        }
    }

    public static void closeQuietly(ResultSet rs, Statement st, Connection conn) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException ignored) {}
        }
        if (st != null) {
            try { st.close(); } catch (SQLException ignored) {}
        }
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    public static void closeQuietly(Connection conn) {
        closeQuietly(null, null, conn);
    }
}
