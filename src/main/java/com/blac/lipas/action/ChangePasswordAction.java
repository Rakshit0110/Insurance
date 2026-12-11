package com.blac.lipas.action;

import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.ChangePasswordForm;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.service.AuthService;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class ChangePasswordAction extends BaseAction {
    private final AuthService authService = new AuthService();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserSession user = requireUser(request);
        ChangePasswordForm cpf = (ChangePasswordForm) form;

        if ("1".equals(request.getParameter("forced")) || user.isForcePasswordChange()) {
            request.setAttribute("forcedNotice", Boolean.TRUE);
        }

        if ("GET".equalsIgnoreCase(request.getMethod())) {
            return mapping.findForward("input");
        }

        try {
            authService.changePassword(user, cpf.getCurrentPassword(), cpf.getNewPassword(), cpf.getConfirmPassword());
            addSuccess(request, "Your password has been updated successfully.");
            cpf.setCurrentPassword("");
            cpf.setNewPassword("");
            cpf.setConfirmPassword("");
            return mapping.findForward("success");
        } catch (BusinessRuleException ex) {
            addError(request, ex.getMessage());
            cpf.setCurrentPassword("");
            cpf.setNewPassword("");
            cpf.setConfirmPassword("");
            return mapping.findForward("input");
        }
    }
}
