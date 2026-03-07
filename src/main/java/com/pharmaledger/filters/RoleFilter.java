package com.pharmaledger.filters;

import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;

@WebFilter("/*")
public class RoleFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();

        // ===== Allow static =====
        if (uri.contains("css") || uri.contains("js") || uri.contains("images")) {
            chain.doFilter(request, response);
            return;
        }

        // ===== Allow login =====
        if (uri.contains("AuthController") || uri.contains("login.jsp")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute(Constants.SESSION_ROLE) == null) {
            res.sendRedirect(contextPath + "/AuthController");
            return;
        }

        String role = (String) session.getAttribute(Constants.SESSION_ROLE);

        // ===== Auditor restriction =====
        if (uri.contains("DrugController") ||
                uri.contains("SupplierController") ||
                uri.contains("BatchController") ||
                uri.contains("InventoryController") ||
                uri.contains("InboundController") ||
                uri.contains("OutboundController") ||
                uri.contains("AlertController") ||
                uri.contains("CaseController") ||
                uri.contains("UserController") ||
                uri.contains("NotificationChannelController")) {

            if ("AU".equals(role)) {
                res.sendRedirect(contextPath + "/InventoryController?action=Dashboard");
                return;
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
}