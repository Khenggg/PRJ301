package com.pharmaledger.controllers;

import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Front Controller – điểm tiếp nhận duy nhất mọi request.
 * URL pattern: /MainController?controller=Xxx&action=Yyy
 */
@WebServlet(name = "MainController", urlPatterns = { "/MainController" })
public class MainController extends HttpServlet {

    // Map controller name -> servlet path (forward)
    private static final Map<String, String> CONTROLLER_MAP = new HashMap<>();

    @Override
    public void init() throws ServletException {
        // Auth
        CONTROLLER_MAP.put(Constants.CONTROLLER_LOGIN, "/controller/AuthController");

        // Master data
        CONTROLLER_MAP.put(Constants.CONTROLLER_DRUG, "/controller/DrugController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_BATCH, "/controller/BatchController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_SUPPLIER, "/controller/SupplierController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_LOCATION, "/controller/LocationController");

        // Inventory + Orders + Ledger
        CONTROLLER_MAP.put(Constants.CONTROLLER_INVENTORY, "/controller/InventoryController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_INBOUND, "/controller/InboundController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_OUTBOUND, "/controller/OutboundController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_LEDGER, "/controller/LedgerController");

        // Alerts + Case
        CONTROLLER_MAP.put(Constants.CONTROLLER_ALERT, "/controller/AlertController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_CASE, "/controller/CaseController");

        // AI + Reports
        CONTROLLER_MAP.put(Constants.CONTROLLER_FORECAST, "/controller/ForecastController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_REPORT, "/controller/ReportController");

        // Admin
        CONTROLLER_MAP.put(Constants.CONTROLLER_USER, "/controller/UserController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_NOTIFICATION_CHANNEL, "/controller/NotificationChannelController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_ROLE, "/controller/RoleController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_AUDIT_LOG, "/controller/AuditLogController");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    private void process(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String controller = req.getParameter("controller");

        if (controller == null || controller.isEmpty()) {
            controller = Constants.CONTROLLER_INVENTORY;
        }

        String forwardPath = CONTROLLER_MAP.get(controller);

        if (forwardPath == null) {
            System.out.println("[MainController] 404 - no mapping for controller=" + controller);
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Controller not found: " + controller);
            return;
        }

        System.out.println("[MainController] forward controller=" + controller + " -> " + forwardPath);
        try {
            RequestDispatcher rd = req.getRequestDispatcher(forwardPath);
            rd.forward(req, resp);
        } catch (Throwable t) {
            System.out.println("[MainController] FORWARD FAILED: " + t);
            t.printStackTrace();
            throw new ServletException("Forward to " + forwardPath + " failed", t);
        }
    }

    public static String buildRedirectUrl(String controller, String action) {
        return buildRedirectUrl(controller, action, null);
    }

    /**
     * Build a MainController URL for redirects.
     * extraQuery should be in the form "k1=v1&k2=v2" (already URL-encoded or raw; raw will be encoded).
     */
    public static String buildRedirectUrl(String controller, String action, String extraQuery) {
        StringBuilder sb = new StringBuilder();
        sb.append("/MainController?controller=").append(urlEncode(controller));
        if (action != null) {
            sb.append("&action=").append(urlEncode(action));
        }
        if (extraQuery != null && !extraQuery.trim().isEmpty()) {
            String q = extraQuery.trim();
            if (q.startsWith("&")) q = q.substring(1);
            sb.append("&").append(q);
        }
        return sb.toString();
    }

    private static String urlEncode(String v) {
        return URLEncoder.encode(v == null ? "" : v, StandardCharsets.UTF_8);
    }
}
