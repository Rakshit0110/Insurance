package com.blac.lipas.dao;

import com.blac.lipas.exception.DataAccessException;
import com.blac.lipas.model.Customer;
import com.blac.lipas.model.CustomerAddress;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import com.blac.lipas.util.PaginatedResult;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
    private final SequenceControlDAO seqDao = new SequenceControlDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();

    public PaginatedResult<Customer> search(String customerNo, String fullName, String phone, int page, int pageSize) {
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (customerNo != null && !customerNo.trim().isEmpty()) {
            where.append(" AND UPPER(c.CUSTOMER_NO) LIKE ? ");
            params.add("%" + customerNo.trim().toUpperCase() + "%");
        }
        if (fullName != null && !fullName.trim().isEmpty()) {
            where.append(" AND UPPER(c.FULL_NAME) LIKE ? ");
            params.add("%" + fullName.trim().toUpperCase() + "%");
        }
        if (phone != null && !phone.trim().isEmpty()) {
            where.append(" AND c.PHONE_PRIMARY LIKE ? ");
            params.add("%" + phone.trim() + "%");
        }

        String countSql = "SELECT COUNT(*) FROM BL_CUSTOMER c " + where;
        String dataSql = "SELECT * FROM (SELECT a.*, ROWNUM rn FROM ("
                + "SELECT c.*, b.BRANCH_NAME FROM BL_CUSTOMER c "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = c.BRANCH_ID " + where
                + " ORDER BY c.CUSTOMER_ID DESC) a WHERE ROWNUM <= ?) WHERE rn > ?";

        try (Connection conn = DbConnectionManager.getConnection()) {
            int total = 0;
            try (PreparedStatement cps = conn.prepareStatement(countSql)) {
                for (int i = 0; i < params.size(); i++) cps.setObject(i + 1, params.get(i));
                try (ResultSet crs = cps.executeQuery()) {
                    if (crs.next()) total = crs.getInt(1);
                }
            }
            int offset = (Math.max(1, page) - 1) * pageSize;
            int maxRow = offset + pageSize;
            List<Customer> items = new ArrayList<>();
            try (PreparedStatement dps = conn.prepareStatement(dataSql)) {
                int idx = 1;
                for (Object p : params) dps.setObject(idx++, p);
                dps.setInt(idx++, maxRow);
                dps.setInt(idx, offset);
                try (ResultSet rs = dps.executeQuery()) {
                    while (rs.next()) items.add(mapCustomer(rs));
                }
            }
            return new PaginatedResult<>(items, page, pageSize, total);
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to search customers", ex);
        }
    }

    public Customer findById(long customerId) {
        String sql = "SELECT c.*, b.BRANCH_NAME FROM BL_CUSTOMER c "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = c.BRANCH_ID WHERE c.CUSTOMER_ID = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCustomer(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load customer", ex);
        }
    }

    public Customer findByCustomerNo(String customerNo) {
        String sql = "SELECT c.*, b.BRANCH_NAME FROM BL_CUSTOMER c "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = c.BRANCH_ID WHERE UPPER(c.CUSTOMER_NO) = ?";
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerNo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCustomer(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to lookup customer by number", ex);
        }
    }

    public List<Customer> findPotentialDuplicates(String fullName, LocalDate dob, String phone) {
        String sql = "SELECT c.*, b.BRANCH_NAME FROM BL_CUSTOMER c "
                + "JOIN BL_BRANCH b ON b.BRANCH_ID = c.BRANCH_ID "
                + "WHERE (UPPER(c.FULL_NAME) = ? AND c.DATE_OF_BIRTH = ?) "
                + "OR (c.PHONE_PRIMARY = ? AND c.DATE_OF_BIRTH = ?)";
        List<Customer> matches = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName.trim().toUpperCase());
            ps.setDate(2, DateUtil.toSqlDate(dob));
            ps.setString(3, phone.trim());
            ps.setDate(4, DateUtil.toSqlDate(dob));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) matches.add(mapCustomer(rs));
            }
            return matches;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to run duplicate customer check", ex);
        }
    }

    public Customer createCustomer(Customer c, CustomerAddress resAddr, boolean duplicateConfirmed, String username) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long custId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_CUSTOMER");
                String custNo = seqDao.nextFormattedNumber(conn, "CUSTOMER");
                String sql = "INSERT INTO BL_CUSTOMER (CUSTOMER_ID, CUSTOMER_NO, FULL_NAME, DATE_OF_BIRTH, GENDER, "
                        + "MARITAL_STATUS, OCCUPATION, EMPLOYER_NAME, ANNUAL_INCOME, PHONE_PRIMARY, EMAIL, "
                        + "ID_DOC_TYPE, ID_DOC_REF, DUPLICATE_FLAG, STATUS, BRANCH_ID, CREATED_BY) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE', ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, custId);
                    ps.setString(2, custNo);
                    ps.setString(3, c.getFullName().trim());
                    ps.setDate(4, DateUtil.toSqlDate(c.getDateOfBirth()));
                    ps.setString(5, c.getGender());
                    ps.setString(6, c.getMaritalStatus());
                    ps.setString(7, c.getOccupation().trim());
                    ps.setString(8, c.getEmployerName());
                    ps.setBigDecimal(9, MoneyUtil.scale(c.getAnnualIncome()));
                    ps.setString(10, c.getPhonePrimary().trim());
                    ps.setString(11, c.getEmail());
                    ps.setString(12, c.getIdDocType());
                    ps.setString(13, c.getIdDocRef().trim());
                    ps.setString(14, duplicateConfirmed ? "Y" : "N");
                    ps.setLong(15, c.getBranchId());
                    ps.setString(16, username);
                    ps.executeUpdate();
                }

                if (resAddr != null) {
                    insertAddress(conn, custId, resAddr, username);
                }

                auditDao.record(conn, "CREATE", "BL_CUSTOMER", String.valueOf(custId), custNo,
                        null, c.getFullName() + " (DUP=" + duplicateConfirmed + ")",
                        "Customer registered", username, Long.valueOf(c.getBranchId()));
                conn.commit();
                c.setCustomerId(custId);
                c.setCustomerNo(custNo);
                return c;
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to create customer record", ex);
        }
    }

    public void updateCustomer(Customer oldCust, Customer updated, String changeReason, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE BL_CUSTOMER SET FULL_NAME=?, MARITAL_STATUS=?, OCCUPATION=?, EMPLOYER_NAME=?, "
                        + "ANNUAL_INCOME=?, PHONE_PRIMARY=?, EMAIL=?, ID_DOC_TYPE=?, ID_DOC_REF=?, STATUS=?, "
                        + "UPDATED_BY=?, UPDATED_AT=CURRENT_TIMESTAMP WHERE CUSTOMER_ID=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, updated.getFullName().trim());
                    ps.setString(2, updated.getMaritalStatus());
                    ps.setString(3, updated.getOccupation().trim());
                    ps.setString(4, updated.getEmployerName());
                    ps.setBigDecimal(5, MoneyUtil.scale(updated.getAnnualIncome()));
                    ps.setString(6, updated.getPhonePrimary().trim());
                    ps.setString(7, updated.getEmail());
                    ps.setString(8, updated.getIdDocType());
                    ps.setString(9, updated.getIdDocRef().trim());
                    ps.setString(10, updated.getStatus());
                    ps.setString(11, username);
                    ps.setLong(12, updated.getCustomerId());
                    ps.executeUpdate();
                }

                String oldVal = oldCust.getFullName() + "|" + oldCust.getOccupation() + "|" + oldCust.getPhonePrimary();
                String newVal = updated.getFullName() + "|" + updated.getOccupation() + "|" + updated.getPhonePrimary();
                auditDao.record(conn, "UPDATE", "BL_CUSTOMER", String.valueOf(updated.getCustomerId()),
                        oldCust.getCustomerNo(), oldVal, newVal, changeReason, username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to update customer", ex);
        }
    }

    public List<CustomerAddress> listAddresses(long customerId) {
        String sql = "SELECT * FROM BL_CUSTOMER_ADDRESS WHERE CUSTOMER_ID = ? ORDER BY IS_CURRENT DESC, ADDRESS_ID DESC";
        List<CustomerAddress> list = new ArrayList<>();
        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CustomerAddress a = new CustomerAddress();
                    a.setAddressId(rs.getLong("ADDRESS_ID"));
                    a.setCustomerId(rs.getLong("CUSTOMER_ID"));
                    a.setAddressType(rs.getString("ADDRESS_TYPE"));
                    a.setLine1(rs.getString("LINE1"));
                    a.setLine2(rs.getString("LINE2"));
                    a.setCity(rs.getString("CITY"));
                    a.setState(rs.getString("STATE"));
                    a.setPinCode(rs.getString("PIN_CODE"));
                    a.setCurrent("Y".equals(rs.getString("IS_CURRENT")));
                    list.add(a);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to load customer addresses", ex);
        }
    }

    public void saveAddress(long customerId, String customerNo, CustomerAddress addr, String reason, String username, long branchId) {
        try (Connection conn = DbConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String retireSql = "UPDATE BL_CUSTOMER_ADDRESS SET IS_CURRENT = 'N', UPDATED_BY = ?, UPDATED_AT = CURRENT_TIMESTAMP "
                        + "WHERE CUSTOMER_ID = ? AND ADDRESS_TYPE = ? AND IS_CURRENT = 'Y'";
                try (PreparedStatement rps = conn.prepareStatement(retireSql)) {
                    rps.setString(1, username);
                    rps.setLong(2, customerId);
                    rps.setString(3, addr.getAddressType());
                    rps.executeUpdate();
                }
                insertAddress(conn, customerId, addr, username);
                auditDao.record(conn, "UPDATE", "BL_CUSTOMER_ADDRESS", String.valueOf(customerId), customerNo,
                        null, addr.getAddressType() + ": " + addr.getSingleLine(),
                        reason == null ? "Address updated" : reason, username, Long.valueOf(branchId));
                conn.commit();
            } catch (SQLException ex) {
                DbConnectionManager.rollbackQuietly(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Unable to save customer address", ex);
        }
    }

    private void insertAddress(Connection conn, long customerId, CustomerAddress addr, String username) throws SQLException {
        long addrId = DbConnectionManager.nextSequenceVal(conn, "SEQ_BL_CUSTOMER_ADDRESS");
        String sql = "INSERT INTO BL_CUSTOMER_ADDRESS (ADDRESS_ID, CUSTOMER_ID, ADDRESS_TYPE, LINE1, LINE2, CITY, STATE, PIN_CODE, IS_CURRENT, CREATED_BY) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, addrId);
            ps.setLong(2, customerId);
            ps.setString(3, addr.getAddressType());
            ps.setString(4, addr.getLine1().trim());
            ps.setString(5, addr.getLine2());
            ps.setString(6, addr.getCity().trim());
            ps.setString(7, addr.getState().trim());
            ps.setString(8, addr.getPinCode().trim());
            ps.setString(9, username);
            ps.executeUpdate();
        }
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getLong("CUSTOMER_ID"));
        c.setCustomerNo(rs.getString("CUSTOMER_NO"));
        c.setFullName(rs.getString("FULL_NAME"));
        c.setDateOfBirth(DateUtil.fromSqlDate(rs.getDate("DATE_OF_BIRTH")));
        c.setGender(rs.getString("GENDER"));
        c.setMaritalStatus(rs.getString("MARITAL_STATUS"));
        c.setOccupation(rs.getString("OCCUPATION"));
        c.setEmployerName(rs.getString("EMPLOYER_NAME"));
        c.setAnnualIncome(MoneyUtil.scale(rs.getBigDecimal("ANNUAL_INCOME")));
        c.setPhonePrimary(rs.getString("PHONE_PRIMARY"));
        c.setEmail(rs.getString("EMAIL"));
        c.setIdDocType(rs.getString("ID_DOC_TYPE"));
        c.setIdDocRef(rs.getString("ID_DOC_REF"));
        c.setDuplicateFlag("Y".equals(rs.getString("DUPLICATE_FLAG")));
        c.setStatus(rs.getString("STATUS"));
        c.setBranchId(rs.getLong("BRANCH_ID"));
        c.setBranchName(rs.getString("BRANCH_NAME"));
        c.setCreatedBy(rs.getString("CREATED_BY"));
        return c;
    }
}
