package com.pharmaledger.controllers;

import com.pharmaledger.dao.BatchDAO;
import com.pharmaledger.dao.DrugDAO;
import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dao.LocationDAO;
import com.pharmaledger.dto.BatchDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Controller quản lý lô thuốc (Batch CRUD)
 */
@WebServlet(name = "BatchController", urlPatterns = { "/BatchController", "/controller/BatchController" })
public class BatchController extends HttpServlet {

    private final BatchDAO batchDAO = new BatchDAO();
    private final DrugDAO drugDAO = new DrugDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();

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
                    resp.sendRedirect(req.getContextPath() + "/InboundController?action=Create");
                    return;
                case Constants.ACTION_UPDATE:
                    showEditForm(req, resp);
                    break;
                default:
                    showList(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_BATCH_LIST).forward(req, resp);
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
                    createBatch(req, resp);
                    break;
                case Constants.ACTION_UPDATE:
                    updateBatch(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/BatchController?action=List");
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_BATCH_FORM).forward(req, resp);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        boolean expiredOnly = "1".equals(req.getParameter("expiredOnly"));
        List<BatchDTO> list = expiredOnly ? batchDAO.findAllExpired() : batchDAO.findAllNonExpired();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.setAttribute("expiredOnly", expiredOnly);
        req.getRequestDispatcher(Constants.PAGE_BATCH_LIST).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("batchId"));
        req.setAttribute(Constants.ATTR_ITEM, batchDAO.findById(id));
        req.setAttribute("drugList", drugDAO.findAll());
        req.setAttribute("batchBalances", inventoryDAO.findByBatchId(id));
        req.setAttribute("locationList", locationDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_BATCH_FORM).forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("batchId"));
        req.setAttribute(Constants.ATTR_ITEM, batchDAO.findById(id));
        req.setAttribute("drugList", drugDAO.findAll());
        req.setAttribute("batchBalances", inventoryDAO.findByBatchId(id));
        req.setAttribute("locationList", locationDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_BATCH_FORM).forward(req, resp);
    }

    private void createBatch(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        batchDAO.insert(buildFromRequest(req));
        String returnUrl = req.getParameter("returnUrl");
        if (returnUrl != null && !returnUrl.isEmpty()
                && returnUrl.startsWith(req.getContextPath()) && !returnUrl.contains("//")) {
            resp.sendRedirect(returnUrl);
        } else {
            resp.sendRedirect(req.getContextPath() + "/BatchController?action=List");
        }
    }

    private void updateBatch(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        BatchDTO b = buildFromRequest(req);
        b.setBatchId(Integer.parseInt(req.getParameter("batchId")));
        batchDAO.update(b);
        String[] balanceIds = req.getParameterValues("balanceId");
        String[] locationIds = req.getParameterValues("balanceLocationId");
        String[] quantities = req.getParameterValues("balanceQuantity");
        if (balanceIds != null && locationIds != null && quantities != null) {
            int n = Math.min(balanceIds.length, Math.min(locationIds.length, quantities.length));
            for (int i = 0; i < n; i++) {
                String bid = balanceIds[i];
                String lid = locationIds[i];
                String qty = quantities[i];
                if (bid != null && !bid.trim().isEmpty() && lid != null && !lid.trim().isEmpty() && qty != null && !qty.trim().isEmpty()) {
                    try {
                        int balanceId = Integer.parseInt(bid.trim());
                        int locationId = Integer.parseInt(lid.trim());
                        int quantity = Integer.parseInt(qty.trim());
                        if (quantity >= 0)
                            inventoryDAO.updateBalance(balanceId, locationId, quantity);
                    } catch (NumberFormatException ignored) { }
                }
            }
        }
        resp.sendRedirect(req.getContextPath() + "/BatchController?action=List");
    }

    private BatchDTO buildFromRequest(HttpServletRequest req) throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        BatchDTO b = new BatchDTO();
        b.setDrugId(Integer.parseInt(req.getParameter("drugId")));
        b.setBatchNumber(req.getParameter("batchNumber"));
        String mfdate = req.getParameter("manufactureDate");
        if (mfdate != null && !mfdate.isEmpty())
            b.setManufactureDate(sdf.parse(mfdate));
        b.setExpiryDate(sdf.parse(req.getParameter("expiryDate")));
        b.setInitialQuantity(Integer.parseInt(req.getParameter("initialQuantity")));
        String price = req.getParameter("unitPrice");
        if (price != null && !price.isEmpty())
            b.setUnitPrice(new BigDecimal(price));
        return b;
    }
}
