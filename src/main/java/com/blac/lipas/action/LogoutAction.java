package com.blac.lipas.action;

import com.blac.lipas.dao.AuditLogDAO;
import com.blac.lipas.security.UserSession;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class LogoutAction extends BaseAction {
    private final AuditLogDAO auditDao = new AuditLogDAO();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null) {
            UserSession user = (UserSession) session.getAttribute(UserSession.SESSION_KEY);
            if (user != null) {
                auditDao.recordStandalone("LOGOUT", "BL_USER", String.valueOf(user.getUserId()),
                        user.getUsername(), null, "Session terminated", "Employee logout",
                        user.getUsername(), Long.valueOf(user.getBranchId()));
            }
            session.invalidate();
        }
        return mapping.findForward("success");
    }
}
