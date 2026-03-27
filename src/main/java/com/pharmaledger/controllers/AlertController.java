package com.pharmaledger.controllers;

import com.pharmaledger.dao.AlertDAO;
import com.pharmaledger.dto.AlertEventDTO;
import com.pharmaledger.dto.AlertRuleDTO;
import com.pharmaledger.dto.UserDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Controller quản lý cảnh báo: AlertRules + AlertEvents
 */
@WebServlet(name = "AlertController", urlPatterns = { "/controller/AlertController" })
public class AlertController extends HttpServlet {

    private final AlertDAO alertDAO = new AlertDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null)
            action = "AlertList";
        try {
            switch (action) {
                // --- Rule actions ---
                case Constants.ACTION_LIST:
                    showRuleList(req, resp);
                    break;
                case Constants.ACTION_CREATE:
                    req.getRequestDispatcher(Constants.PAGE_RULE_FORM).forward(req, resp);
                    break;
                case Constants.ACTION_UPDATE:
                    showRuleEditForm(req, resp);
                    break;
                // --- Event actions ---
                case "AlertList":
                    showAlertList(req, resp);
                    break;
                case "AlertDetail":
                    showAlertDetail(req, resp);
                    break;
                case "AlertExplain":
                    showAlertExplain(req, resp);
                    break;
                default:
                    showAlertList(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_ALERTS_LIST).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null)
            action = "";
        try {
            switch (action) {
                case Constants.ACTION_CREATE:
                    createRule(req, resp);
                    break;
                case Constants.ACTION_UPDATE:
                    updateRule(req, resp);
                    break;
                case "Acknowledge":
                    acknowledge(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath()
                            + MainController.buildRedirectUrl(Constants.CONTROLLER_ALERT, "AlertList"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_ALERTS_LIST).forward(req, resp);
        }
    }

    // ===================== RULE HANDLERS =====================

    private void showRuleList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<AlertRuleDTO> list = alertDAO.findAllRules();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_RULE_LIST).forward(req, resp);
    }

    private void showRuleEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int ruleId = Integer.parseInt(req.getParameter("ruleId"));
        req.setAttribute(Constants.ATTR_ITEM, alertDAO.findRuleById(ruleId));
        req.getRequestDispatcher(Constants.PAGE_RULE_FORM).forward(req, resp);
    }

    private void createRule(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        alertDAO.insertRule(buildRuleFromRequest(req));
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_ALERT, Constants.ACTION_LIST));
    }

    private void updateRule(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        AlertRuleDTO r = buildRuleFromRequest(req);
        r.setRuleId(Integer.parseInt(req.getParameter("ruleId")));
        alertDAO.updateRule(r);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_ALERT, Constants.ACTION_LIST));
    }

    private AlertRuleDTO buildRuleFromRequest(HttpServletRequest req) {
        AlertRuleDTO r = new AlertRuleDTO();
        r.setRuleName(req.getParameter("ruleName"));
        r.setRuleType(req.getParameter("ruleType"));
        String threshold = req.getParameter("threshold");
        if (threshold != null && !threshold.isEmpty())
            r.setThreshold(Integer.parseInt(threshold));
        r.setThresholdUnit(req.getParameter("thresholdUnit"));
        r.setSeverity(req.getParameter("severity"));
        r.setActive("on".equals(req.getParameter("isActive")) || "true".equals(req.getParameter("isActive")));
        return r;
    }

    // ===================== EVENT HANDLERS =====================

    private void showAlertList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String status = req.getParameter("status");
        List<AlertEventDTO> list = (status != null && !status.isEmpty())
                ? alertDAO.findEventsByStatus(status)
                : alertDAO.findAllEvents();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.setAttribute("filterStatus", status);
        req.getRequestDispatcher(Constants.PAGE_ALERTS_LIST).forward(req, resp);
    }

    private void showAlertDetail(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int eventId = Integer.parseInt(req.getParameter("eventId"));
        req.setAttribute(Constants.ATTR_ITEM, alertDAO.findEventById(eventId));
        req.getRequestDispatcher(Constants.PAGE_ALERT_DETAIL).forward(req, resp);
    }

    private void showAlertExplain(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int eventId = Integer.parseInt(req.getParameter("eventId"));
        req.setAttribute(Constants.ATTR_ITEM, alertDAO.findEventById(eventId));
        req.getRequestDispatcher(Constants.PAGE_ALERT_EXPLAIN).forward(req, resp);
    }

    private void acknowledge(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO loginUser = (UserDTO) req.getSession().getAttribute(Constants.SESSION_USER);
        int eventId = Integer.parseInt(req.getParameter("eventId"));
        alertDAO.acknowledge(eventId, loginUser.getUserId());
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_ALERT, "AlertDetail", "eventId=" + eventId));
    }
}
