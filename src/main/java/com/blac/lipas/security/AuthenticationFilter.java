package com.blac.lipas.security;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Enforces session authentication and first-login password change on protected *.do routes.
 */
public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        // Static assets and public entrypoints bypass auth
        if (path.equals("/") || path.equals("/index.jsp") || path.equals("/login.jsp")
                || path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/")
                || path.equals("/login.do") || path.equals("/logout.do")) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = request.getSession(false);
        UserSession user = session == null ? null : (UserSession) session.getAttribute(UserSession.SESSION_KEY);
        if (user == null) {
            response.sendRedirect(contextPath + "/login.do");
            return;
        }

        if (user.isForcePasswordChange() && !path.equals("/changePassword.do")) {
            response.sendRedirect(contextPath + "/changePassword.do?forced=1");
            return;
        }

        // Prevent caching of sensitive branch back-office screens
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        chain.doFilter(req, resp);
    }

    @Override
    public void destroy() {
    }
}
