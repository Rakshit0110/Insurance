package com.blac.lipas.action;

import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.LoginForm;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.service.AuthService;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class LoginAction extends BaseAction {
    private final AuthService authService = new AuthService();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            HttpSession existing = request.getSession(false);
            if (existing != null && existing.getAttribute(UserSession.SESSION_KEY) != null) {
                return mapping.findForward("home");
            }
            return mapping.findForward("input");
        }

        LoginForm lf = (LoginForm) form;
        try {
            UserSession userSession = authService.authenticate(lf.getUsername(), lf.getPassword());
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(UserSession.SESSION_KEY, userSession);
            newSession.setMaxInactiveInterval(30 * 60);

            if (userSession.isForcePasswordChange()) {
                return mapping.findForward("changePassword");
            }
            return mapping.findForward("home");
        } catch (BusinessRuleException ex) {
            addError(request, ex.getMessage());
            lf.setPassword("");
            return mapping.findForward("input");
        }
    }
}
