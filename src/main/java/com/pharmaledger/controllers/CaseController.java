package com.pharmaledger.controllers;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.pharmaledger.dao.AlertDAO;
import com.pharmaledger.dao.CaseDAO;
import com.pharmaledger.dao.UserDAO;
import com.pharmaledger.dto.CaseTicketDTO;
import com.pharmaledger.dto.UserDTO;
import com.pharmaledger.utils.Constants;

/**
 * Controller quản lý Case Tickets
 */
@WebServlet(name = "CaseController", urlPatterns = { "/CaseController", "/controller/CaseController" })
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
                case Constants.ACTION_CREATE:
                    showCreateForm(req, resp);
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
                    resp.sendRedirect(req.getContextPath() + "/CaseController?action=List");
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_CASE_LIST).forward(req, resp);
        }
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

    private void showCreateForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String eventIdParam = req.getParameter("eventId");
        if (eventIdParam != null && !eventIdParam.isEmpty()) {
            int eventId = Integer.parseInt(eventIdParam);
            req.setAttribute(Constants.ATTR_ITEM, alertDAO.findEventById(eventId));
            req.setAttribute("eventId", eventId);
        } else {
            req.setAttribute("eventsWithoutCase", alertDAO.findEventsWithoutCase());
        }
        req.getRequestDispatcher(Constants.PAGE_CASE_CREATE).forward(req, resp);
    }

    private void createCase(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        String evParam = req.getParameter("eventId");
        if (evParam == null || evParam.trim().isEmpty()) {
            req.setAttribute(Constants.ATTR_ERROR, "Thiếu cảnh báo. Vui lòng tạo case từ trang chi tiết cảnh báo.");
            showCreateForm(req, resp);
            return;
        }
        int eventId = Integer.parseInt(evParam.trim());
        String caseCodeParam = req.getParameter("caseCode");
        String caseCode = (caseCodeParam != null && !caseCodeParam.trim().isEmpty())
                ? caseCodeParam.trim()
                : "CASE-" + eventId;
        String priority = req.getParameter("priority");
        if (priority == null || priority.isEmpty())
            priority = "MEDIUM";
        CaseTicketDTO c = new CaseTicketDTO();
        c.setEventId(eventId);
        c.setCaseCode(caseCode);
        c.setPriority(priority);
        int newCaseId = caseDAO.insert(c);
        if (newCaseId > 0)
            resp.sendRedirect(req.getContextPath() + "/CaseController?action=Detail&caseId=" + newCaseId);
        else {
            req.setAttribute(Constants.ATTR_ERROR, "Không thể tạo case (cảnh báo này đã có case).");
            req.setAttribute("eventId", eventId);
            req.setAttribute(Constants.ATTR_ITEM, alertDAO.findEventById(eventId));
            req.getRequestDispatcher(Constants.PAGE_CASE_CREATE).forward(req, resp);
        }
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
        resp.sendRedirect(req.getContextPath() + "/CaseController?action=Detail&caseId=" + caseId);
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
        resp.sendRedirect(req.getContextPath() + "/CaseController?action=Detail&caseId=" + caseId);
    }
}
