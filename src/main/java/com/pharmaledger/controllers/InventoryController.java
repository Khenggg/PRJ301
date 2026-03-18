package com.pharmaledger.controllers;

import com.pharmaledger.dao.BlockchainAnchorDAO;
import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dao.LocationDAO;
import com.pharmaledger.dto.InventoryBalanceDTO;
import com.pharmaledger.dto.StockLedgerDTO;
import com.pharmaledger.dto.UserDTO;
import com.pharmaledger.utils.Constants;
import com.pharmaledger.utils.HashUtils;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controller dashboard tổng quan tồn kho, tra cứu, cận hạn, tồn thấp
 */
@WebServlet(name = "InventoryController", urlPatterns = { "/controller/InventoryController" })
public class InventoryController extends HttpServlet {

    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final LedgerDAO ledgerDAO = new LedgerDAO();
    private final BlockchainAnchorDAO blockchainAnchorDAO = new BlockchainAnchorDAO();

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
                case "Transfer":
                    showTransferForm(req, resp);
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
        String action = req.getParameter("action");
        if ("Transfer".equals(action)) {
            try {
                doTransfer(req, resp);
            } catch (Exception e) {
                e.printStackTrace();
                req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
                try {
                    showTransferForm(req, resp);
                } catch (Exception ex) {
                    throw new ServletException(ex);
                }
            }
            return;
        }
        doGet(req, resp);
    }

    private void showDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<InventoryBalanceDTO> list = inventoryDAO.getDashboardSummary();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_INVENTORY_DASHBOARD).forward(req, resp);
    }

    private void showSearch(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String keyword = req.getParameter("keyword");
        String locStr = req.getParameter("locationId");
        String daysStr = req.getParameter("maxDaysToExpiry");
        String belowMinStr = req.getParameter("belowMinStock");
        String pageStr = req.getParameter("page");
        int page = (pageStr != null && !pageStr.isEmpty()) ? Math.max(1, Integer.parseInt(pageStr)) : 1;
        int pageSize = 20;

        Integer locationId = (locStr != null && !locStr.isEmpty()) ? Integer.parseInt(locStr) : null;
        Integer maxDaysToExpiry = (daysStr != null && !daysStr.isEmpty()) ? Integer.parseInt(daysStr) : null;
        Boolean belowMinStock = "1".equals(belowMinStr) || "true".equalsIgnoreCase(belowMinStr) ? Boolean.TRUE : null;

        boolean hasFilters = (keyword != null && !keyword.isEmpty()) || (locationId != null && locationId > 0)
                || (maxDaysToExpiry != null && maxDaysToExpiry > 0) || Boolean.TRUE.equals(belowMinStock);

        Map<String, Object> result = inventoryDAO.searchAdvanced(
                (keyword != null && !keyword.isEmpty()) ? keyword : null,
                locationId, maxDaysToExpiry, belowMinStock, page, pageSize);
        @SuppressWarnings("unchecked")
        List<InventoryBalanceDTO> list = (List<InventoryBalanceDTO>) result.get("list");
        int totalCount = (Integer) result.get("totalCount");

        req.setAttribute(Constants.ATTR_LIST, list);
        req.setAttribute("keyword", keyword);
        req.setAttribute("locationId", locationId);
        req.setAttribute("maxDaysToExpiry", maxDaysToExpiry);
        req.setAttribute("belowMinStock", belowMinStock);
        req.setAttribute("locationList", locationDAO.findAll());
        req.setAttribute("totalCount", totalCount);
        req.setAttribute("page", page);
        req.setAttribute("pageSize", pageSize);
        req.setAttribute("totalPages", (int) Math.ceil((double) totalCount / pageSize));
        req.setAttribute("hasFilters", hasFilters);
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

    private void showTransferForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        // Reuse dashboard summary list as selectable sources (only qty>0 already filtered)
        req.setAttribute(Constants.ATTR_LIST, inventoryDAO.getDashboardSummary());
        req.setAttribute("locationList", locationDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_TRANSFER_FORM).forward(req, resp);
    }

    private void doTransfer(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO loginUser = (UserDTO) req.getSession().getAttribute(Constants.SESSION_USER);
        int sourceBalanceId = Integer.parseInt(req.getParameter("sourceBalanceId"));
        int targetLocationId = Integer.parseInt(req.getParameter("targetLocationId"));
        int quantity = Integer.parseInt(req.getParameter("quantity"));
        String reason = req.getParameter("reason");

        java.sql.Connection txConn = null;
        try {
            txConn = com.pharmaledger.utils.DBUtils.getTransactionConnection();
            boolean ok = inventoryDAO.transfer(sourceBalanceId, targetLocationId, quantity, txConn);
            if (!ok) {
                txConn.rollback();
                resp.sendRedirect(req.getContextPath()
                        + MainController.buildRedirectUrl(Constants.CONTROLLER_INVENTORY, "Transfer",
                                Constants.ATTR_ERROR + "=Invalid+transfer"));
                return;
            }

            StockLedgerDTO ledger = new StockLedgerDTO();
            ledger.setDrugId(0);
            ledger.setBatchId(null);
            ledger.setLocationId(targetLocationId);
            ledger.setTransactionType(Constants.TXN_TRANSFER);
            ledger.setQuantity(quantity);
            ledger.setReferenceType("InventoryTransfer");
            ledger.setReferenceId(sourceBalanceId);
            ledger.setReason(reason);
            ledger.setUserId(loginUser != null ? loginUser.getUserId() : 0);
            int ledgerId = ledgerDAO.insert(ledger, txConn);
            if (ledgerId > 0) {
                String payload = "StockLedger|" + ledgerId + "|TRANSFER|" + quantity + "|" + targetLocationId + "|" + sourceBalanceId;
                blockchainAnchorDAO.insert("StockLedger", ledgerId, HashUtils.sha256(payload), txConn);
            }

            txConn.commit();
        } catch (Exception e) {
            if (txConn != null) {
                try {
                    txConn.rollback();
                } catch (java.sql.SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            com.pharmaledger.utils.DBUtils.closeConnection(txConn);
        }

        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_INVENTORY, "Transfer",
                        Constants.ATTR_SUCCESS + "=Transfer+ok"));
    }
}
