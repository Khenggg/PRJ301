package com.pharmaledger.controllers;

import com.pharmaledger.dao.BatchDAO;
import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dao.OutboundDAO;
import com.pharmaledger.dto.*;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * Controller quản lý phiếu xuất kho
 */
@WebServlet(name = "OutboundController", urlPatterns = { "/OutboundController", "/controller/OutboundController" })
public class OutboundController extends HttpServlet {

    private final OutboundDAO outboundDAO = new OutboundDAO();
    private final BatchDAO batchDAO = new BatchDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final LedgerDAO ledgerDAO = new LedgerDAO();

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
                case Constants.ACTION_CREATE:
                    req.setAttribute("balancesWithStock", inventoryDAO.findBalancesWithStockOrderedByExpiry());
                    req.getRequestDispatcher(Constants.PAGE_OUTBOUND_FORM).forward(req, resp);
                    break;
                default:
                    showList(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_OUTBOUND_LIST).forward(req, resp);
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
                    createOrder(req, resp);
                    break;
                case Constants.ACTION_APPROVE:
                    approveOrder(req, resp);
                    break;
                case "Cancel":
                    cancelOrder(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/OutboundController?action=List");
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_OUTBOUND_LIST).forward(req, resp);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        req.setAttribute(Constants.ATTR_LIST, outboundDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_OUTBOUND_LIST).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("orderId"));
        req.setAttribute(Constants.ATTR_ITEM, outboundDAO.findById(id));
        req.setAttribute("viewMode", "detail");
        if (req.getParameter("error") != null)
            req.setAttribute(Constants.ATTR_ERROR, req.getParameter("error"));
        req.getRequestDispatcher(Constants.PAGE_OUTBOUND_FORM).forward(req, resp);
    }

    private void createOrder(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO loginUser = (UserDTO) req.getSession().getAttribute(Constants.SESSION_USER);

        OutboundOrderDTO order = new OutboundOrderDTO();
        order.setOrderCode(req.getParameter("orderCode"));
        order.setPurpose(req.getParameter("purpose"));
        order.setDestinationDept(req.getParameter("destinationDept"));
        order.setNotes(req.getParameter("notes"));
        order.setCreatedBy(loginUser.getUserId());

        int orderId = outboundDAO.insert(order);

        String[] batchIds = req.getParameterValues("batchId");
        String[] locationIds = req.getParameterValues("locationId");
        String[] quantities = req.getParameterValues("quantity");

        if (batchIds != null && orderId > 0) {
            for (int i = 0; i < batchIds.length; i++) {
                OutboundLineDTO line = new OutboundLineDTO();
                line.setOrderId(orderId);
                line.setBatchId(Integer.parseInt(batchIds[i]));
                line.setLocationId(Integer.parseInt(locationIds[i]));
                line.setQuantity(Integer.parseInt(quantities[i]));
                outboundDAO.insertLine(line);
            }
        }

        resp.sendRedirect(req.getContextPath() + "/OutboundController?action=List");
    }

    /**
     * Duyệt phiếu xuất: trừ tồn kho + ghi sổ cái trong MỘT TRANSACTION.
     * Nếu bất kỳ bước nào thất bại → toàn bộ được ROLLBACK.
     */
    private void approveOrder(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO loginUser = (UserDTO) req.getSession().getAttribute(Constants.SESSION_USER);
        int orderId = Integer.parseInt(req.getParameter("orderId"));

        OutboundOrderDTO order = outboundDAO.findById(orderId);
        if (order == null || !Constants.STATUS_PENDING.equals(order.getStatus())) {
            resp.sendRedirect(req.getContextPath() + "/OutboundController?action=List");
            return;
        }

        java.sql.Connection txConn = null;
        try {
            txConn = com.pharmaledger.utils.DBUtils.getTransactionConnection();

            java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
            for (OutboundLineDTO line : order.getLines()) {
                BatchDTO batch = batchDAO.findById(line.getBatchId(), txConn);
                if (batch != null && batch.getExpiryDate() != null && batch.getExpiryDate().before(today)) {
                    txConn.rollback();
                    redirectWithError(req, resp, orderId, "Lô đã hết hạn (lô " + batch.getBatchNumber() + ") không được xuất.");
                    return;
                }
                if (batch != null && inventoryDAO.hasOlderBatchWithStock(batch.getDrugId(), batch.getExpiryDate())) {
                    txConn.rollback();
                    String msg = "Thuốc " + (batch.getDrugName() != null ? batch.getDrugName() : "") + " còn lô cũ (hạn sử dụng trước). Phải xuất lô cũ trước.";
                    redirectWithError(req, resp, orderId, msg);
                    return;
                }
                InventoryBalanceDTO cur = inventoryDAO.findByBatchAndLocation(line.getBatchId(), line.getLocationId(), txConn);
                if (cur == null || cur.getQuantity() < line.getQuantity()) {
                    txConn.rollback();
                    String msg = "Số lượng vượt tồn tại vị trí đã chọn (lô " + line.getBatchId() + ", vị trí " + line.getLocationId() + ").";
                    redirectWithError(req, resp, orderId, msg);
                    return;
                }
                // 1. Trừ tồn kho (delta âm)
                inventoryDAO.upsertBalance(line.getBatchId(), line.getLocationId(), -line.getQuantity(), txConn);
                // 2. Trừ currentQty trên Batch
                if (batch != null)
                    batchDAO.updateQuantity(line.getBatchId(), batch.getCurrentQuantity() - line.getQuantity(), txConn);
                // 3. Ghi sổ cái
                StockLedgerDTO ledger = new StockLedgerDTO();
                ledger.setDrugId(batch != null ? batch.getDrugId() : 0);
                ledger.setBatchId(line.getBatchId());
                ledger.setLocationId(line.getLocationId());
                ledger.setTransactionType(Constants.TXN_OUTBOUND);
                ledger.setQuantity(-line.getQuantity()); // Negative
                ledger.setReferenceType("OutboundOrder");
                ledger.setReferenceId(orderId);
                ledger.setUserId(loginUser.getUserId());
                ledgerDAO.insert(ledger, txConn);
            }
            // 4. Cập nhật trạng thái đơn
            outboundDAO.approve(orderId, loginUser.getUserId(), txConn);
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

        resp.sendRedirect(req.getContextPath() + "/OutboundController?action=Detail&orderId=" + orderId);
    }

    /** Hủy phiếu xuất (chỉ khi PENDING). */
    private void cancelOrder(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String orderIdStr = req.getParameter("orderId");
        if (orderIdStr == null || orderIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/OutboundController?action=List");
            return;
        }
        try {
            int orderId = Integer.parseInt(orderIdStr);
            if (outboundDAO.cancel(orderId))
                resp.sendRedirect(req.getContextPath() + "/OutboundController?action=List");
            else
                resp.sendRedirect(req.getContextPath() + "/OutboundController?action=Detail&orderId=" + orderId);
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/OutboundController?action=List");
        }
    }

    private void redirectWithError(HttpServletRequest req, HttpServletResponse resp, int orderId, String message) throws IOException {
        try {
            String ctx = req.getContextPath();
            resp.sendRedirect(ctx + "/OutboundController?action=Detail&orderId=" + orderId + "&error=" + URLEncoder.encode(message, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            resp.sendRedirect(req.getContextPath() + "/OutboundController?action=Detail&orderId=" + orderId);
        }
    }
}
