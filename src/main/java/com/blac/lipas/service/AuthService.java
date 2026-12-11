package com.blac.lipas.service;

import com.blac.lipas.dao.AuditLogDAO;
import com.blac.lipas.dao.SystemDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.model.User;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.SecurityUtil;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.validation.ValidationUtil;
import java.time.LocalDateTime;

public class AuthService {
    private final SystemDAO systemDao = new SystemDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();

    public UserSession authenticate(String username, String plainPassword) {
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(plainPassword)) {
            throw new BusinessRuleException("Employee User ID and Password are required.");
        }
        User user = systemDao.findUserByUsername(username);
        if (user == null) {
            auditDao.recordStandalone("LOGIN_FAIL", "BL_USER", null, username,
                    null, "Unknown username", "Invalid login attempt", username, null);
            throw new BusinessRuleException("Invalid employee user ID or password.");
        }
        if (!user.isActive() || user.getFailedAttempts() >= 5) {
            auditDao.recordStandalone("LOGIN_FAIL", "BL_USER", String.valueOf(user.getUserId()), user.getUsername(),
                    null, "Account inactive or locked", "Blocked login attempt", user.getUsername(), Long.valueOf(user.getBranchId()));
            throw new BusinessRuleException("Account is inactive or locked after failed attempts. Contact System Administrator.");
        }

        if (!SecurityUtil.verifyPassword(plainPassword, user.getPasswordSalt(), user.getPasswordHash())) {
            systemDao.recordLoginFailure(user.getUserId());
            auditDao.recordStandalone("LOGIN_FAIL", "BL_USER", String.valueOf(user.getUserId()), user.getUsername(),
                    null, "Bad password", "Invalid password", user.getUsername(), Long.valueOf(user.getBranchId()));
            throw new BusinessRuleException("Invalid employee user ID or password.");
        }

        systemDao.recordLoginSuccess(user.getUserId());
        auditDao.recordStandalone("LOGIN_OK", "BL_USER", String.valueOf(user.getUserId()), user.getUsername(),
                null, "Role=" + user.getRoleCode(), "Employee authenticated", user.getUsername(), Long.valueOf(user.getBranchId()));

        UserSession session = new UserSession();
        session.setUserId(user.getUserId());
        session.setUsername(user.getUsername());
        session.setFullName(user.getFullName());
        session.setEmployeeCode(user.getEmployeeCode());
        session.setRoleCode(RoleCode.fromCode(user.getRoleCode()));
        session.setRoleName(user.getRoleName());
        session.setBranchId(user.getBranchId());
        session.setBranchCode(user.getBranchCode());
        session.setBranchName(user.getBranchName());
        session.setLoginTimestamp(LocalDateTime.now());
        session.setForcePasswordChange(user.isForcePwdChange());
        session.setBusinessDate(systemDao.getCurrentBusinessDate());
        return session;
    }

    public void changePassword(UserSession session, String currentPassword, String newPassword, String confirmPassword) {
        if (ValidationUtil.isBlank(currentPassword) || ValidationUtil.isBlank(newPassword)) {
            throw new BusinessRuleException("Current password and new password are required.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BusinessRuleException("New password and confirmation do not match.");
        }
        if (newPassword.equals(currentPassword)) {
            throw new BusinessRuleException("New password must differ from current password.");
        }
        String strengthErr = SecurityUtil.validatePasswordStrength(newPassword);
        if (strengthErr != null) {
            throw new BusinessRuleException(strengthErr);
        }

        User user = systemDao.findUserByUsername(session.getUsername());
        if (user == null || !SecurityUtil.verifyPassword(currentPassword, user.getPasswordSalt(), user.getPasswordHash())) {
            throw new BusinessRuleException("Current password is incorrect.");
        }

        String newSalt = SecurityUtil.generateSaltBase64();
        String newHash = SecurityUtil.hashPassword(newPassword, newSalt);
        systemDao.updatePassword(user.getUserId(), newHash, newSalt, false, session.getUsername());
        session.setForcePasswordChange(false);

        auditDao.recordStandalone("UPDATE", "BL_USER", String.valueOf(user.getUserId()), user.getUsername(),
                null, "Password changed", "Employee password updated", session.getUsername(), Long.valueOf(session.getBranchId()));
    }
}
