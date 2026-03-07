package com.pharmaledger.controllers;

import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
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
        CONTROLLER_MAP.put(Constants.CONTROLLER_LOGIN, "/controller/AuthController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_DRUG, "/controller/DrugController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_BATCH, "/controller/BatchController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_SUPPLIER, "/controller/SupplierController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_LOCATION, "/controller/LocationController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_INVENTORY, "/controller/InventoryController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_INBOUND, "/controller/InboundController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_OUTBOUND, "/controller/OutboundController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_LEDGER, "/controller/LedgerController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_ALERT, "/controller/AlertController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_CASE, "/controller/CaseController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_FORECAST, "/controller/ForecastController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_REPORT, "/controller/ReportController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_USER, "/controller/UserController");
        CONTROLLER_MAP.put(Constants.CONTROLLER_NOTIFICATION_CHANNEL, "/controller/NotificationChannelController");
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

        // Default: Drug list for authenticated users
        if (controller == null || controller.isEmpty()) {
            controller = Constants.CONTROLLER_INVENTORY;
        }

        String forwardPath = CONTROLLER_MAP.get(controller);

        if (forwardPath == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Controller not found: " + controller);
            return;
        }

        // Keep action param for the sub-controller
        RequestDispatcher rd = req.getRequestDispatcher(forwardPath);
        rd.forward(req, resp);
    }
}
