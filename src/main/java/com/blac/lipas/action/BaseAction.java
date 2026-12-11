package com.blac.lipas.action;

import com.blac.lipas.dao.AuditLogDAO;
import com.blac.lipas.exception.AuthorizationException;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionMessage;
import org.apache.struts.action.ActionMessages;

/**
 * Base Struts 1 Action enforcing session retrieval, server-side RBAC,
 * and consistent ActionMessages error/success handling.
 */
public abstract class BaseAction extends Action {
    private final AuditLogDAO auditDao = new AuditLogDAO();

    protected UserSession requireUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        UserSession user = session == null ? null : (UserSession) session.getAttribute(UserSession.SESSION_KEY);
        if (user == null) {
            throw new AuthorizationException("Your session has expired. Please log in again.");
        }
        return user;
    }

    protected UserSession authorize(HttpServletRequest request, RoleCode... allowedRoles) {
        UserSession user = requireUser(request);
        if (allowedRoles != null && allowedRoles.length > 0 && !user.hasAnyRole(allowedRoles)) {
            auditDao.recordStandalone("AUTHZ_FAIL", "STRUTS_ACTION", request.getServletPath(),
                    user.getRoleCodeString(), null, "Denied",
                    "Unauthorized access attempt to " + request.getServletPath(),
                    user.getUsername(), Long.valueOf(user.getBranchId()));
            throw new AuthorizationException("Access Denied: Role '" + user.getRoleName()
                    + "' is not authorized to perform this operation.");
        }
        return user;
    }

    protected void addError(HttpServletRequest request, String messageText) {
        ActionMessages errors = getErrors(request);
        if (errors == null) {
            errors = new ActionMessages();
        }
        errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage("error.custom", messageText));
        saveErrors(request, errors);
        request.setAttribute("lipasErrorMessage", messageText);
    }

    protected void addSuccess(HttpServletRequest request, String messageText) {
        ActionMessages msgs = new ActionMessages();
        msgs.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage("msg.custom", messageText));
        saveMessages(request, msgs);
        request.setAttribute("lipasSuccessMessage", messageText);
    }

    protected long parseLongParam(HttpServletRequest request, String name, long defaultVal) {
        String raw = request.getParameter(name);
        if (raw == null || raw.trim().isEmpty()) {
            return defaultVal;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            return defaultVal;
        }
    }

    protected int parseIntParam(HttpServletRequest request, String name, int defaultVal) {
        String raw = request.getParameter(name);
        if (raw == null || raw.trim().isEmpty()) {
            return defaultVal;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return defaultVal;
        }
    }
}
