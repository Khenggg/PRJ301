package com.pharmaledger.controllers;

import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dto.StockLedgerDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "AuditLogController", urlPatterns = {"/controller/AuditLogController"})
public class AuditLogController extends HttpServlet {

    private final LedgerDAO ledgerDAO = new LedgerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String role = session != null ? (String) session.getAttribute(Constants.SESSION_ROLE) : null;
        if (!Constants.ROLE_ADMIN.equals(role) && !Constants.ROLE_AUDITOR.equals(role)) {
            resp.sendRedirect(req.getContextPath()
                    + MainController.buildRedirectUrl(Constants.CONTROLLER_INVENTORY, "Dashboard"));
            return;
        }

        try {
            List<StockLedgerDTO> list = ledgerDAO.findAll();
            req.setAttribute(Constants.ATTR_LIST, list);
            req.getRequestDispatcher(Constants.PAGE_AUDIT_LOG).forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_AUDIT_LOG).forward(req, resp);
        }
    }
}

