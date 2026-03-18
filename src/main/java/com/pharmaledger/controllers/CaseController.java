package com.pharmaledger.controllers;

import com.pharmaledger.dao.AlertDAO;
import com.pharmaledger.dao.CaseDAO;
import com.pharmaledger.dao.UserDAO;
import com.pharmaledger.dto.CaseTicketDTO;
import com.pharmaledger.dto.UserDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Controller quản lý Case Tickets
 */
@WebServlet(name = "CaseController", urlPatterns = { "/controller/CaseController" })
public class CaseController extends HttpServlet {

    private final CaseDAO caseDAO = new CaseDAO();
    private final AlertDAO alertDAO = new AlertDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null)
            action = Constants.ACTION_LIST;
        try {
            switch (action) {
                case Constants.ACTION_LIST:
                    showList(req, resp);
                    break;
                case Constants.ACTION_DETAIL:
                    showDetail(req, resp);
                    break;
                case Constants.ACTION_ASSIGN:
                    showAssignForm(req, resp);
                    break;
                case Constants.ACTION_CLOSE:
                    showCloseForm(req, resp);
                    break;
                default:
                    showList(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_CASE_LIST).forward(req, resp);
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
                    createCase(req, resp);
                    break;
                case Constants.ACTION_ASSIGN:
                    assignCase(req, resp);
                    break;
                case Constants.ACTION_CLOSE:
                    closeCase(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath()
                            + MainController.buildRedirectUrl(Constants.CONTROLLER_CASE, Constants.ACTION_LIST));
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_CASE_LIST).forward(req, resp);
        }
    }

    private void createCase(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        String eventIdStr = req.getParameter("eventId");
        if (eventIdStr == null || eventIdStr.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath()
                    + MainController.buildRedirectUrl(Constants.CONTROLLER_ALERT, "AlertList"));
            return;
        }

        int eventId = Integer.parseInt(eventIdStr.trim());
        // Prevent duplicates
        CaseTicketDTO existing = caseDAO.findByEventId(eventId);
        if (existing != null) {
            resp.sendRedirect(req.getContextPath()
                    + MainController.buildRedirectUrl(Constants.CONTROLLER_CASE, Constants.ACTION_DETAIL,
                            "caseId=" + existing.getCaseId()));
            return;
        }

        CaseTicketDTO c = new CaseTicketDTO();
        c.setEventId(eventId);
        c.setCaseCode("CASE-" + eventId);
        c.setPriority("MEDIUM");
        int caseId = caseDAO.insert(c);
        if (caseId > 0) {
            resp.sendRedirect(req.getContextPath()
                    + MainController.buildRedirectUrl(Constants.CONTROLLER_CASE, Constants.ACTION_DETAIL, "caseId=" + caseId));
            return;
        }

        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_CASE, Constants.ACTION_LIST,
                        Constants.ATTR_ERROR + "=Could+not+create+case"));
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String status = req.getParameter("status");
        List<CaseTicketDTO> list = (status != null && !status.isEmpty())
                ? caseDAO.findByStatus(status)
                : caseDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_CASE_LIST).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int caseId = Integer.parseInt(req.getParameter("caseId"));
        req.setAttribute(Constants.ATTR_ITEM, caseDAO.findById(caseId));
        req.getRequestDispatcher(Constants.PAGE_CASE_DETAIL).forward(req, resp);
    }

    private void showAssignForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int caseId = Integer.parseInt(req.getParameter("caseId"));
        req.setAttribute(Constants.ATTR_ITEM, caseDAO.findById(caseId));
        req.setAttribute("userList", userDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_CASE_ASSIGN).forward(req, resp);
    }

    private void showCloseForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int caseId = Integer.parseInt(req.getParameter("caseId"));
        req.setAttribute(Constants.ATTR_ITEM, caseDAO.findById(caseId));
        req.getRequestDispatcher(Constants.PAGE_CASE_CLOSE).forward(req, resp);
    }

    private void assignCase(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        int caseId = Integer.parseInt(req.getParameter("caseId"));
        int assigneeId = Integer.parseInt(req.getParameter("assigneeId"));
        caseDAO.assign(caseId, assigneeId);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_CASE, Constants.ACTION_DETAIL, "caseId=" + caseId));
    }

    private void closeCase(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO loginUser = (UserDTO) req.getSession().getAttribute(Constants.SESSION_USER);
        int caseId = Integer.parseInt(req.getParameter("caseId"));
        String resolution = req.getParameter("resolution");
        String evidence = req.getParameter("evidence");
        caseDAO.close(caseId, resolution, evidence, loginUser.getUserId());
        // Resolve linked alert
        CaseTicketDTO ticket = caseDAO.findById(caseId);
        if (ticket != null) {
            alertDAO.resolve(ticket.getEventId());
        }
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_CASE, Constants.ACTION_DETAIL, "caseId=" + caseId));
    }
}
