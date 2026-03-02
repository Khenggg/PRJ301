package com.pharmaledger.controllers;

import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dto.InventoryBalanceDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Controller dashboard tổng quan tồn kho, tra cứu, cận hạn, tồn thấp
 */
@WebServlet(name = "InventoryController", urlPatterns = { "/InventoryController", "/controller/InventoryController" })
public class InventoryController extends HttpServlet {

    private final InventoryDAO inventoryDAO = new InventoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null)
            action = "Dashboard";
        try {
            switch (action) {
                case "Dashboard":
                    showDashboard(req, resp);
                    break;
                case Constants.ACTION_SEARCH:
                    showSearch(req, resp);
                    break;
                case "NearExpiry":
                    showNearExpiry(req, resp);
                    break;
                case "LowStock":
                    showLowStock(req, resp);
                    break;
                default:
                    showDashboard(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_INVENTORY_DASHBOARD).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }

    private void showDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<InventoryBalanceDTO> list = inventoryDAO.getDashboardSummary();
        req.setAttribute(Constants.ATTR_LIST, list);
        int drugCount = (int) list.stream().map(InventoryBalanceDTO::getDrugCode).distinct().count();
        req.setAttribute("drugCount", drugCount);
        int nearExpiryCount = inventoryDAO.findNearExpiry(30).size();
        req.setAttribute("nearExpiryCount", nearExpiryCount);
        int lowStockCount = inventoryDAO.findLowStock().size();
        req.setAttribute("lowStockCount", lowStockCount);
        req.getRequestDispatcher(Constants.PAGE_INVENTORY_DASHBOARD).forward(req, resp);
    }

    private void showSearch(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String keyword = req.getParameter("keyword");
        List<InventoryBalanceDTO> list = (keyword != null && !keyword.isEmpty())
                ? inventoryDAO.search(keyword)
                : inventoryDAO.getDashboardSummary();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher(Constants.PAGE_STOCK_SEARCH).forward(req, resp);
    }

    private void showNearExpiry(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String daysStr = req.getParameter("days");
        int days = (daysStr != null && !daysStr.isEmpty()) ? Integer.parseInt(daysStr) : 30;
        List<InventoryBalanceDTO> list = inventoryDAO.findNearExpiry(days);
        req.setAttribute(Constants.ATTR_LIST, list);
        req.setAttribute("days", days);
        req.getRequestDispatcher(Constants.PAGE_NEAR_EXPIRY_SEARCH).forward(req, resp);
    }

    private void showLowStock(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<InventoryBalanceDTO> list = inventoryDAO.findLowStock();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_LOW_STOCK_SEARCH).forward(req, resp);
    }
}
