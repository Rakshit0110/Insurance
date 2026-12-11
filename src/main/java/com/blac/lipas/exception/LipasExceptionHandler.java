package com.blac.lipas.exception;

import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.log4j.Logger;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ExceptionHandler;
import org.apache.struts.config.ExceptionConfig;

/**
 * Centralized Struts 1 exception handler.
 * Ensures stack traces and SQL details are logged internally with a reference ID
 * and never leaked to end users in the browser.
 */
public class LipasExceptionHandler extends ExceptionHandler {
    private static final Logger LOG = Logger.getLogger(LipasExceptionHandler.class);

    @Override
    public ActionForward execute(Exception ex, ExceptionConfig ae, ActionMapping mapping,
            ActionForm formInstance, HttpServletRequest request, HttpServletResponse response)
            throws ServletException {

        String refId = "ERR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        if (ex instanceof AuthorizationException) {
            LOG.warn("Authorization violation [" + refId + "] path=" + mapping.getPath() + ": " + ex.getMessage());
            request.setAttribute("errorTitle", "Access Denied");
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("errorRefId", refId);
            return new ActionForward("/WEB-INF/jsp/common/error.jsp");
        }

        if (ex instanceof BusinessRuleException) {
            LOG.info("Business rule rejection [" + refId + "] path=" + mapping.getPath() + ": " + ex.getMessage());
            request.setAttribute("errorTitle", "Business Rule Validation");
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("errorRefId", refId);
            return new ActionForward("/WEB-INF/jsp/common/error.jsp");
        }

        LOG.error("Unhandled system exception [" + refId + "] path=" + mapping.getPath(), ex);
        request.setAttribute("errorTitle", "System Processing Error");
        request.setAttribute("errorMessage",
                "Unable to complete the requested operation due to a technical error. "
                + "Please quote reference ID " + refId + " when contacting System Support.");
        request.setAttribute("errorRefId", refId);
        return new ActionForward("/WEB-INF/jsp/common/error.jsp");
    }
}
