package com.pharmaledger.controllers;

import com.pharmaledger.dao.DrugDAO;
import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dto.DrugDTO;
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
        String fromStr = req.getParameter("fromDate");
        String toStr = req.getParameter("toDate");

        List<StockLedgerDTO> list;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        if (drugIdStr != null && !drugIdStr.isEmpty()) {
            list = ledgerDAO.findByDrugId(Integer.parseInt(drugIdStr));
        } else if (fromStr != null && !fromStr.isEmpty() && toStr != null && !toStr.isEmpty()) {
            Date from = sdf.parse(fromStr);
            Date to = sdf.parse(toStr);
            list = ledgerDAO.findByDateRange(from, to);
        } else {
            list = ledgerDAO.findAll();
        }

        List<DrugDTO> drugList = drugDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.setAttribute("drugList", drugList);
        req.getRequestDispatcher(Constants.PAGE_LEDGER_LIST).forward(req, resp);
    }
}
