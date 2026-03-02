package com.pharmaledger.controllers;

import com.pharmaledger.dao.BatchDAO;
import com.pharmaledger.dao.DrugDAO;
import com.pharmaledger.dao.InboundDAO;
import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dao.SupplierDAO;
import com.pharmaledger.dto.*;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * Controller quản lý phiếu nhập kho
 */
@WebServlet(name = "InboundController", urlPatterns = { "/InboundController", "/controller/InboundController" })
public class InboundController extends HttpServlet {

    private final InboundDAO inboundDAO = new InboundDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final DrugDAO drugDAO = new DrugDAO();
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
                    req.setAttribute("supplierList", supplierDAO.findAll());
                    req.setAttribute("batchList", batchDAO.findAll());
                    req.setAttribute("drugList", drugDAO.findAll());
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
                case "Cancel":
                    cancelOrder(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/InboundController?action=List");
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
        req.getRequestDispatcher(Constants.PAGE_INBOUND_FORM).forward(req, resp);
    }

    private void createOrder(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO loginUser = (UserDTO) req.getSession().getAttribute(Constants.SESSION_USER);

        InboundOrderDTO order = new InboundOrderDTO();
        order.setOrderCode(req.getParameter("orderCode"));
        order.setNotes(req.getParameter("notes"));
        order.setCreatedBy(loginUser.getUserId());

        String supplierIdParam = req.getParameter("supplierId");
        if (supplierIdParam != null && !supplierIdParam.trim().isEmpty() && !"__NEW__".equals(supplierIdParam.trim())) {
            order.setSupplierId(Integer.parseInt(supplierIdParam.trim()));
        } else {
            order.setSupplierId(null);
            order.setDraftSupplierCode(emptyToNull(req.getParameter("draftSupplierCode")));
            order.setDraftSupplierName(emptyToNull(req.getParameter("draftSupplierName")));
            order.setDraftContactPerson(emptyToNull(req.getParameter("draftContactPerson")));
            order.setDraftPhone(emptyToNull(req.getParameter("draftPhone")));
            order.setDraftEmail(emptyToNull(req.getParameter("draftEmail")));
            order.setDraftAddress(emptyToNull(req.getParameter("draftAddress")));
            order.setDraftTaxCode(emptyToNull(req.getParameter("draftTaxCode")));
            String cp = req.getParameter("draftContractPrice");
            order.setDraftContractPrice(cp != null && !cp.trim().isEmpty() ? new BigDecimal(cp.trim()) : null);
        }

        String[] batchIds = req.getParameterValues("batchId");
        String[] quantities = req.getParameterValues("quantity");
        String[] unitPrices = req.getParameterValues("unitPrice");
        String[] draftDrugCodes = req.getParameterValues("draftDrugCode");
        String[] draftDrugNames = req.getParameterValues("draftDrugName");
        String[] draftBatchNumbers = req.getParameterValues("draftBatchNumber");
        String[] draftExpiryDates = req.getParameterValues("draftExpiryDate");

        int lineCount = (quantities != null && unitPrices != null) ? Math.min(quantities.length, unitPrices.length) : 0;
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < lineCount; i++) {
            BigDecimal qty = new BigDecimal(quantities[i]);
            BigDecimal price = new BigDecimal(unitPrices[i]);
            total = total.add(qty.multiply(price));
        }
        order.setTotalAmount(total);

        int orderId = inboundDAO.insert(order);

        if (orderId > 0 && lineCount > 0) {
            for (int i = 0; i < lineCount; i++) {
                InboundLineDTO line = new InboundLineDTO();
                line.setOrderId(orderId);
                line.setQuantity(Integer.parseInt(quantities[i]));
                line.setUnitPrice(new BigDecimal(unitPrices[i]));
                line.setTotalPrice(new BigDecimal(quantities[i]).multiply(new BigDecimal(unitPrices[i])));

                boolean isDraftLine = batchIds == null || i >= batchIds.length
                        || batchIds[i] == null || batchIds[i].trim().isEmpty() || "__DRAFT__".equals(batchIds[i].trim());
                if (!isDraftLine) {
                    line.setBatchId(Integer.parseInt(batchIds[i].trim()));
                } else {
                    line.setBatchId(null);
                    line.setDraftDrugCode(getAt(draftDrugCodes, i));
                    line.setDraftDrugName(getAt(draftDrugNames, i));
                    line.setDraftBatchNumber(getAt(draftBatchNumbers, i));
                    String exp = getAt(draftExpiryDates, i);
                    if (exp != null && !exp.trim().isEmpty())
                        line.setDraftExpiryDate(java.sql.Date.valueOf(exp.trim()));
                    line.setDraftActiveIngredient(getAt(req.getParameterValues("draftActiveIngredient"), i));
                    line.setDraftDosageForm(getAt(req.getParameterValues("draftDosageForm"), i));
                    line.setDraftStrength(getAt(req.getParameterValues("draftStrength"), i));
                    String u = getAt(req.getParameterValues("draftUnit"), i);
                    line.setDraftUnit(u != null && !u.isEmpty() ? u : "Hộp");
                    String ms = getAt(req.getParameterValues("draftMinStock"), i);
                    line.setDraftMinStock(ms != null && !ms.trim().isEmpty() ? Integer.parseInt(ms.trim()) : 0);
                    line.setDraftDescription(getAt(req.getParameterValues("draftDescription"), i));
                    String mfd = getAt(req.getParameterValues("draftManufactureDate"), i);
                    if (mfd != null && !mfd.trim().isEmpty())
                        line.setDraftManufactureDate(java.sql.Date.valueOf(mfd.trim()));
                }
                inboundDAO.insertLine(line);
            }
        }

        resp.sendRedirect(req.getContextPath() + "/InboundController?action=List");
    }

    private static String emptyToNull(String s) {
        return s != null && !s.trim().isEmpty() ? s.trim() : null;
    }

    private static String getAt(String[] arr, int i) {
        return (arr != null && i < arr.length && arr[i] != null) ? arr[i].trim() : null;
    }

    /**
     * Duyệt phiếu nhập: tạo NCC/Thuốc/Lô từ draft nếu cần, cập nhật tồn kho + sổ cái trong MỘT TRANSACTION.
     */
    private void approveOrder(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO loginUser = (UserDTO) req.getSession().getAttribute(Constants.SESSION_USER);
        int orderId = Integer.parseInt(req.getParameter("orderId"));

        InboundOrderDTO order = inboundDAO.findById(orderId);
        if (order == null || order.getLines() == null || !Constants.STATUS_PENDING.equals(order.getStatus())) {
            resp.sendRedirect(req.getContextPath() + "/InboundController?action=List");
            return;
        }

        java.sql.Connection txConn = null;
        try {
            txConn = com.pharmaledger.utils.DBUtils.getTransactionConnection();

            int effectiveSupplierId = order.getSupplierId() != null ? order.getSupplierId() : 0;
            if (order.getSupplierId() == null && order.getDraftSupplierCode() != null && order.getDraftSupplierName() != null) {
                SupplierDTO sup = new SupplierDTO();
                sup.setSupplierCode(order.getDraftSupplierCode());
                sup.setSupplierName(order.getDraftSupplierName());
                sup.setContactPerson(order.getDraftContactPerson());
                sup.setPhone(order.getDraftPhone());
                sup.setEmail(order.getDraftEmail());
                sup.setAddress(order.getDraftAddress());
                sup.setTaxCode(order.getDraftTaxCode());
                sup.setContractPrice(order.getDraftContractPrice());
                effectiveSupplierId = supplierDAO.insertReturningId(sup, txConn);
                inboundDAO.updateOrderSupplierId(orderId, effectiveSupplierId, txConn);
            }

            for (InboundLineDTO line : order.getLines()) {
                int lineBatchId = line.getBatchId() != null ? line.getBatchId() : 0;
                if (line.getBatchId() == null && line.getDraftDrugCode() != null && line.getDraftDrugName() != null
                        && line.getDraftBatchNumber() != null && line.getDraftExpiryDate() != null) {
                    DrugDTO drug = drugDAO.findByCode(line.getDraftDrugCode(), txConn);
                    int drugId;
                    if (drug != null) {
                        drugId = drug.getDrugId();
                    } else {
                        DrugDTO newDrug = new DrugDTO();
                        newDrug.setDrugCode(line.getDraftDrugCode());
                        newDrug.setDrugName(line.getDraftDrugName());
                        newDrug.setActiveIngredient(line.getDraftActiveIngredient());
                        newDrug.setDosageForm(line.getDraftDosageForm());
                        newDrug.setStrength(line.getDraftStrength());
                        newDrug.setUnit(line.getDraftUnit() != null ? line.getDraftUnit() : "Hộp");
                        newDrug.setMinStock(line.getDraftMinStock() != null ? line.getDraftMinStock() : 0);
                        newDrug.setDescription(line.getDraftDescription());
                        drugId = drugDAO.insertReturningId(newDrug, txConn);
                    }
                    BatchDTO newBatch = new BatchDTO();
                    newBatch.setDrugId(drugId);
                    newBatch.setBatchNumber(line.getDraftBatchNumber());
                    newBatch.setManufactureDate(line.getDraftManufactureDate());
                    newBatch.setExpiryDate(line.getDraftExpiryDate());
                    newBatch.setInitialQuantity(line.getQuantity());
                    newBatch.setUnitPrice(line.getUnitPrice());
                    lineBatchId = batchDAO.insertReturningId(newBatch, txConn);
                    inboundDAO.updateLineBatchId(line.getLineId(), lineBatchId, txConn);
                }

                java.util.List<InventoryBalanceDTO> balances = inventoryDAO.findByBatchId(lineBatchId, txConn);
                int locationId = (balances != null && !balances.isEmpty()) ? balances.get(0).getLocationId() : 1;

                inventoryDAO.upsertBalance(lineBatchId, locationId, line.getQuantity(), txConn);
                BatchDTO batch = batchDAO.findById(lineBatchId, txConn);
                if (batch != null)
                    batchDAO.updateQuantity(lineBatchId, batch.getCurrentQuantity() + line.getQuantity(), txConn);
                StockLedgerDTO ledger = new StockLedgerDTO();
                ledger.setDrugId(batch != null ? batch.getDrugId() : 0);
                ledger.setBatchId(lineBatchId);
                ledger.setLocationId(locationId);
                ledger.setTransactionType(Constants.TXN_INBOUND);
                ledger.setQuantity(line.getQuantity());
                ledger.setReferenceType("InboundOrder");
                ledger.setReferenceId(orderId);
                ledger.setUserId(loginUser.getUserId());
                ledgerDAO.insert(ledger, txConn);
            }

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

        resp.sendRedirect(req.getContextPath() + "/InboundController?action=Detail&orderId=" + orderId);
    }

    private void cancelOrder(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        int orderId = Integer.parseInt(req.getParameter("orderId"));
        inboundDAO.cancel(orderId);
        resp.sendRedirect(req.getContextPath() + "/InboundController?action=List");
    }
}
