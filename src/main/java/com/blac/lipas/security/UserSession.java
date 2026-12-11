package com.blac.lipas.security;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Authenticated employee session context stored in HttpSession.
 */
public class UserSession implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String SESSION_KEY = "LIPAS_USER_SESSION";

    private long userId;
    private String username;
    private String fullName;
    private String employeeCode;
    private RoleCode roleCode;
    private String roleName;
    private long branchId;
    private String branchCode;
    private String branchName;
    private LocalDateTime loginTimestamp;
    private boolean forcePasswordChange;
    private LocalDate businessDate;

    public boolean hasAnyRole(RoleCode... allowedRoles) {
        if (roleCode == null || allowedRoles == null) {
            return false;
        }
        for (RoleCode allowed : allowedRoles) {
            if (roleCode == allowed) {
                return true;
            }
        }
        return false;
    }

    public String getRoleCodeString() {
        return roleCode == null ? "" : roleCode.name();
    }

    public String getFormattedLoginTimestamp() {
        if (loginTimestamp == null) {
            return "";
        }
        return loginTimestamp.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm"));
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public RoleCode getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(RoleCode roleCode) {
        this.roleCode = roleCode;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public long getBranchId() {
        return branchId;
    }

    public void setBranchId(long branchId) {
        this.branchId = branchId;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public LocalDateTime getLoginTimestamp() {
        return loginTimestamp;
    }

    public void setLoginTimestamp(LocalDateTime loginTimestamp) {
        this.loginTimestamp = loginTimestamp;
    }

    public boolean isForcePasswordChange() {
        return forcePasswordChange;
    }

    public void setForcePasswordChange(boolean forcePasswordChange) {
        this.forcePasswordChange = forcePasswordChange;
    }

    public LocalDate getBusinessDate() {
        return businessDate;
    }

    public void setBusinessDate(LocalDate businessDate) {
        this.businessDate = businessDate;
    }
}
