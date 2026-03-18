package com.pharmaledger.controllers;

import com.pharmaledger.dao.BatchDAO;
import com.pharmaledger.dao.BlockchainAnchorDAO;
import com.pharmaledger.dao.InboundDAO;
import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dao.LocationDAO;
import com.pharmaledger.dao.SupplierDAO;
import com.pharmaledger.dto.*;
import com.pharmaledger.utils.Constants;
import com.pharmaledger.utils.HashUtils;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * Controller quản lý phiếu nhập kho
 */
@WebServlet(name = "InboundController", urlPatterns = { "/controller/InboundController" })
public class InboundController extends HttpServlet {

    private final InboundDAO inboundDAO = new InboundDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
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
                    req.setAttribute("supplierList", supplierDAO.findAll());
                    req.setAttribute("batchList", batchDAO.findAll());
                    req.setAttribute("locationList", locationDAO.findAll());
                    req.getRequestDispatcher(Constants.PAGE_INBOUND_FORM).forward(req, resp);
                    break;
                default:
                    showList(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_INBOUND_LIST).forward(req, resp);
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
                            + MainController.buildRedirectUrl(Constants.CONTROLLER_INBOUND, Constants.ACTION_LIST));
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_INBOUND_LIST).forward(req, resp);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        req.setAttribute(Constants.ATTR_LIST, inboundDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_INBOUND_LIST).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("orderId"));
        req.setAttribute(Constants.ATTR_ITEM, inboundDAO.findById(id));
        req.setAttribute("viewMode", "detail"); // read-only indicator for JSP
        req.setAttribute("locationList", locationDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_INBOUND_FORM).forward(req, resp);
    }

    private void createOrder(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO loginUser = (UserDTO) req.getSession().getAttribute(Constants.SESSION_USER);

        InboundOrderDTO order = new InboundOrderDTO();
        order.setSupplierId(Integer.parseInt(req.getParameter("supplierId")));
        order.setOrderCode(req.getParameter("orderCode"));
        order.setNotes(req.getParameter("notes"));
        order.setCreatedBy(loginUser.getUserId());

        // Tính tổng tiền từ các dòng
        String[] batchIds = req.getParameterValues("batchId");
        String[] quantities = req.getParameterValues("quantity");
        String[] unitPrices = req.getParameterValues("unitPrice");

        BigDecimal total = BigDecimal.ZERO;
        if (batchIds != null) {
            for (int i = 0; i < batchIds.length; i++) {
                BigDecimal qty = new BigDecimal(quantities[i]);
                BigDecimal price = new BigDecimal(unitPrices[i]);
                total = total.add(qty.multiply(price));
            }
        }
        order.setTotalAmount(total);

        int orderId = inboundDAO.insert(order);

        // Thêm từng dòng
        if (batchIds != null && orderId > 0) {
            for (int i = 0; i < batchIds.length; i++) {
                InboundLineDTO line = new InboundLineDTO();
                line.setOrderId(orderId);
                line.setBatchId(Integer.parseInt(batchIds[i]));
                line.setQuantity(Integer.parseInt(quantities[i]));
                line.setUnitPrice(new BigDecimal(unitPrices[i]));
                line.setTotalPrice(new BigDecimal(quantities[i]).multiply(new BigDecimal(unitPrices[i])));
                inboundDAO.insertLine(line);
            }
        }

        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_INBOUND, Constants.ACTION_LIST));
    }

    /**
     * Duyệt phiếu nhập: cập nhật tồn kho + ghi sổ cái trong MỘT TRANSACTION.
     * Nếu bất kỳ bước nào thất bại → toàn bộ được ROLLBACK để tránh mất đồng bộ dữ
     * liệu.
     */
    private void approveOrder(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO loginUser = (UserDTO) req.getSession().getAttribute(Constants.SESSION_USER);
        int orderId = Integer.parseInt(req.getParameter("orderId"));
        String locationIdStr = req.getParameter("locationId");
        int locationId = (locationIdStr != null && !locationIdStr.isEmpty())
                ? Integer.parseInt(locationIdStr)
                : 1;

        InboundOrderDTO order = inboundDAO.findById(orderId);
        if (order == null || !Constants.STATUS_PENDING.equals(order.getStatus())) {
            resp.sendRedirect(req.getContextPath()
                    + MainController.buildRedirectUrl(Constants.CONTROLLER_INBOUND, Constants.ACTION_LIST));
            return;
        }

        java.sql.Connection txConn = null;
        try {
            txConn = com.pharmaledger.utils.DBUtils.getTransactionConnection();

            for (InboundLineDTO line : order.getLines()) {
                // 1. Cộng tồn kho
                inventoryDAO.upsertBalance(line.getBatchId(), locationId, line.getQuantity(), txConn);
                // 2. Cộng currentQty trên Batch
                BatchDTO batch = batchDAO.findById(line.getBatchId(), txConn);
                if (batch != null)
                    batchDAO.updateQuantity(line.getBatchId(), batch.getCurrentQuantity() + line.getQuantity(), txConn);
                // 3. Ghi sổ cái
                StockLedgerDTO ledger = new StockLedgerDTO();
                ledger.setDrugId(batch != null ? batch.getDrugId() : 0);
                ledger.setBatchId(line.getBatchId());
                ledger.setLocationId(locationId);
                ledger.setTransactionType(Constants.TXN_INBOUND);
                ledger.setQuantity(line.getQuantity());
                ledger.setReferenceType("InboundOrder");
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
            inboundDAO.approve(orderId, loginUser.getUserId(), txConn);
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
                + MainController.buildRedirectUrl(Constants.CONTROLLER_INBOUND, Constants.ACTION_DETAIL, "orderId=" + orderId));
    }
}
