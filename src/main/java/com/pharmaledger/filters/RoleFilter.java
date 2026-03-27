package com.pharmaledger.filters;

import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class RoleFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();

        // ===== Allow static assets =====
        if (uri.startsWith(contextPath + "/assets/") ||
                uri.endsWith(".css") || uri.endsWith(".js") ||
                uri.endsWith(".png") || uri.endsWith(".jpg") || uri.endsWith(".jpeg") ||
                uri.endsWith(".gif") || uri.endsWith(".svg") || uri.endsWith(".webp") ||
                uri.endsWith(".woff") || uri.endsWith(".woff2") || uri.endsWith(".ttf")) {
            chain.doFilter(request, response);
            return;
        }

        // ===== Enforce MVC2: block direct JSP access (except login.jsp) =====
        if (uri.endsWith(".jsp") && !uri.endsWith("/auth/login.jsp")) {
            res.sendRedirect(contextPath + MainRoute.toInventoryDashboard());
            return;
        }

        // ===== Enforce MVC2: browser must not hit /controller/* directly =====
        if (uri.startsWith(contextPath + "/controller/")) {
            // Only MainController forwards to /controller/*; if someone hits it directly -> bounce.
            res.sendRedirect(contextPath + MainRoute.toInventoryDashboard());
            return;
        }

        // ===== Allow login via MainController/AuthController only =====
        boolean isMainController = uri.equals(contextPath + "/MainController");
        String controllerParam = req.getParameter("controller");
        if (isMainController && Constants.CONTROLLER_LOGIN.equals(controllerParam)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute(Constants.SESSION_ROLE) == null) {
            String sid = (session == null) ? "null" : session.getId();
            Object roleAttr = (session == null) ? null : session.getAttribute(Constants.SESSION_ROLE);
            System.out.println("[RoleFilter] redirect to login (no session/role)"
                    + " uri=" + uri
                    + " controller=" + controllerParam
                    + " sessionId=" + sid
                    + " roleAttr=" + roleAttr
                    + " referer=" + req.getHeader("Referer")
                    + " userAgent=" + req.getHeader("User-Agent"));
            res.sendRedirect(contextPath + MainRoute.toLogin());
            return;
        }

        String role = (String) session.getAttribute(Constants.SESSION_ROLE);

        // ===== Role-based access (controller-param based) =====
        if (isMainController) {
            String requestedController = (controllerParam != null && !controllerParam.isEmpty())
                    ? controllerParam
                    : Constants.CONTROLLER_INVENTORY;

            if (Constants.ROLE_PHARMACIST.equals(role)) {
                // Pharmacist must not access admin-only controllers.
                if (AdminOnlyList.CONTROLLERS.contains(requestedController)) {
                    res.sendRedirect(contextPath + MainRoute.toInventoryDashboard());
                    return;
                }
            }

            if (Constants.ROLE_AUDITOR.equals(role)) {
                Set<String> allowed = AuditorAllowList.ALLOWED_CONTROLLERS;
                if (!allowed.contains(requestedController)) {
                    res.sendRedirect(contextPath + MainRoute.toInventoryDashboard());
                    return;
                }
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void destroy() {
    }

    private static final class MainRoute {
        private MainRoute() {
        }

        static String toLogin() {
            return "/MainController?controller=" + Constants.CONTROLLER_LOGIN
                    + "&" + Constants.ATTR_ERROR + "=Vui+long+dang+nhap+(kiem+tra+cookie)";
        }

        static String toInventoryDashboard() {
            return "/MainController?controller=" + Constants.CONTROLLER_INVENTORY + "&action=Dashboard";
        }
    }

    private static final class AuditorAllowList {
        private static final Set<String> ALLOWED_CONTROLLERS = new HashSet<>();

        static {
            // Auditor is read-only: can view inventory/search, ledger (audit trail), AI, reports, and audit log screen.
            ALLOWED_CONTROLLERS.add(Constants.CONTROLLER_INVENTORY);
            ALLOWED_CONTROLLERS.add(Constants.CONTROLLER_LEDGER);
            ALLOWED_CONTROLLERS.add(Constants.CONTROLLER_FORECAST);
            ALLOWED_CONTROLLERS.add(Constants.CONTROLLER_REPORT);
            ALLOWED_CONTROLLERS.add(Constants.CONTROLLER_AUDIT_LOG);
            ALLOWED_CONTROLLERS.add(Constants.CONTROLLER_LOGIN);
        }
    }

    private static final class AdminOnlyList {
        private static final Set<String> CONTROLLERS = new HashSet<>();

        static {
            CONTROLLERS.add(Constants.CONTROLLER_USER);
            CONTROLLERS.add(Constants.CONTROLLER_NOTIFICATION_CHANNEL);
            CONTROLLERS.add(Constants.CONTROLLER_ROLE);
        }
    }
}