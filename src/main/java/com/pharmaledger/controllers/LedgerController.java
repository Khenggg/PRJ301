package com.pharmaledger.controllers;

import com.pharmaledger.dao.DrugDAO;
import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dao.UserDAO;
import com.pharmaledger.dto.DrugDTO;
import com.pharmaledger.dto.UserDTO;
import com.pharmaledger.dto.StockLedgerDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Controller xem sổ cái tồn kho (read-only audit trail)
 */
@WebServlet(name = "LedgerController", urlPatterns = { "/LedgerController", "/controller/LedgerController" })
public class LedgerController extends HttpServlet {

    private final LedgerDAO ledgerDAO = new LedgerDAO();
    private final DrugDAO drugDAO = new DrugDAO();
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
                case Constants.ACTION_SEARCH:
                    showSearch(req, resp);
                    break;
                default:
                    showList(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_LEDGER_LIST).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<StockLedgerDTO> list = ledgerDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.setAttribute("drugList", drugDAO.findAll());
        req.setAttribute("userList", userDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_LEDGER_LIST).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("ledgerId"));
        req.setAttribute(Constants.ATTR_ITEM, ledgerDAO.findById(id));
        req.getRequestDispatcher(Constants.PAGE_LEDGER_DETAIL).forward(req, resp);
    }

    private void showSearch(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String drugIdStr = req.getParameter("drugId");
        String userIdStr = req.getParameter("userId");
        String transactionType = req.getParameter("transactionType");
        String fromStr = req.getParameter("fromDate");
        String toStr = req.getParameter("toDate");

        Integer drugId = (drugIdStr != null && !drugIdStr.isEmpty()) ? Integer.parseInt(drugIdStr) : null;
        Integer userId = (userIdStr != null && !userIdStr.isEmpty()) ? Integer.parseInt(userIdStr) : null;
        if (transactionType != null && transactionType.isEmpty()) transactionType = null;

        Date from = null, to = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        if (fromStr != null && !fromStr.isEmpty()) from = sdf.parse(fromStr);
        if (toStr != null && !toStr.isEmpty()) to = sdf.parse(toStr);

        List<StockLedgerDTO> list = ledgerDAO.search(drugId, userId, transactionType, from, to);
        req.setAttribute(Constants.ATTR_LIST, list);
        req.setAttribute("drugList", drugDAO.findAll());
        req.setAttribute("userList", userDAO.findAll());
        req.setAttribute("searchDrugId", drugId);
        req.setAttribute("searchUserId", userId);
        req.setAttribute("searchTransactionType", transactionType);
        req.setAttribute("searchFromDate", fromStr);
        req.setAttribute("searchToDate", toStr);
        req.getRequestDispatcher(Constants.PAGE_LEDGER_LIST).forward(req, resp);
    }
}
