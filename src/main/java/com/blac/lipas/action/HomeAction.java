package com.blac.lipas.action;

import com.blac.lipas.dao.SystemDAO;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.util.DateUtil;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class HomeAction extends BaseAction {
    private final SystemDAO systemDao = new SystemDAO();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserSession user = requireUser(request);
        user.setBusinessDate(systemDao.getCurrentBusinessDate());
        request.setAttribute("businessDateDisplay", DateUtil.formatDisplay(user.getBusinessDate()));

        if ("workQueue".equals(mapping.getParameter())) {
            request.setAttribute("workQueueItems", systemDao.loadWorkQueue(user.getRoleCodeString(), user.getUsername()));
            return mapping.findForward("workQueue");
        }

        request.setAttribute("summary", systemDao.loadDashboardSummary(user.getBusinessDate()));
        request.setAttribute("workQueueItems", systemDao.loadWorkQueue(user.getRoleCodeString(), user.getUsername()));
        return mapping.findForward("home");
    }
}
