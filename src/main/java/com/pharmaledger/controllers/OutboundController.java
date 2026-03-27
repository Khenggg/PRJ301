package com.pharmaledger.controllers;

import com.pharmaledger.dao.BatchDAO;
import com.pharmaledger.dao.BlockchainAnchorDAO;
import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dao.LocationDAO;
import com.pharmaledger.dao.OutboundDAO;
import com.pharmaledger.dto.*;
import com.pharmaledger.utils.Constants;
import com.pharmaledger.utils.HashUtils;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Controller quản lý phiếu xuất kho
 */
@WebServlet(name = "OutboundController", urlPatterns = { "/controller/OutboundController" })
public class OutboundController extends HttpServlet {

    private final OutboundDAO outboundDAO = new OutboundDAO();
    private final BatchDAO batchDAO = new BatchDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final LedgerDAO ledgerDAO = new LedgerDAO();
    private final BlockchainAnchorDAO blockchainAnchorDAO = new BlockchainAnchorDAO();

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
                    req.setAttribute("batchList", batchDAO.findAll());
                    req.setAttribute("locationList", locationDAO.findAll());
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
                default:
                    resp.sendRedirect(req.getContextPath()
                            + MainController.buildRedirectUrl(Constants.CONTROLLER_OUTBOUND, Constants.ACTION_LIST));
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
        req.setAttribute("viewMode", "detail"); // read-only indicator for JSP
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

        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_OUTBOUND, Constants.ACTION_LIST));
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
            resp.sendRedirect(req.getContextPath()
                    + MainController.buildRedirectUrl(Constants.CONTROLLER_OUTBOUND, Constants.ACTION_LIST));
            return;
        }

        java.sql.Connection txConn = null;
        try {
            txConn = com.pharmaledger.utils.DBUtils.getTransactionConnection();

            for (OutboundLineDTO line : order.getLines()) {
                // 1. Trừ tồn kho (delta âm)
                inventoryDAO.upsertBalance(line.getBatchId(), line.getLocationId(), -line.getQuantity(), txConn);
                // 2. Trừ currentQty trên Batch
                BatchDTO batch = batchDAO.findById(line.getBatchId(), txConn);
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
                int ledgerId = ledgerDAO.insert(ledger, txConn);
                if (ledgerId > 0) {
                    String payload = "StockLedger|" + ledgerId + "|" + ledger.getDrugId() + "|" + ledger.getBatchId()
                            + "|" + ledger.getLocationId() + "|" + ledger.getTransactionType() + "|" + ledger.getQuantity()
                            + "|" + ledger.getUserId() + "|" + ledger.getReferenceType() + "|" + orderId;
                    blockchainAnchorDAO.insert("StockLedger", ledgerId, HashUtils.sha256(payload), txConn);
                }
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

        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_OUTBOUND, Constants.ACTION_DETAIL, "orderId=" + orderId));
    }
}
