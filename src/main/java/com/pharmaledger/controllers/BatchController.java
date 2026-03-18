package com.pharmaledger.controllers;

import com.pharmaledger.dao.BatchDAO;
import com.pharmaledger.dao.DrugDAO;
import com.pharmaledger.dto.BatchDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Controller quản lý lô thuốc (Batch CRUD)
 */
@WebServlet(name = "BatchController", urlPatterns = { "/controller/BatchController" })
public class BatchController extends HttpServlet {

    private final BatchDAO batchDAO = new BatchDAO();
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
                case Constants.ACTION_CREATE:
                    req.setAttribute("drugList", drugDAO.findAll());
                    req.getRequestDispatcher(Constants.PAGE_BATCH_FORM).forward(req, resp);
                    break;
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
                case Constants.ACTION_DELETE:
                    deleteBatch(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath()
                            + MainController.buildRedirectUrl(Constants.CONTROLLER_BATCH, Constants.ACTION_LIST));
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_BATCH_FORM).forward(req, resp);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<BatchDTO> list = batchDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_BATCH_LIST).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("batchId"));
        req.setAttribute(Constants.ATTR_ITEM, batchDAO.findById(id));
        req.getRequestDispatcher(Constants.PAGE_BATCH_FORM).forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("batchId"));
        req.setAttribute(Constants.ATTR_ITEM, batchDAO.findById(id));
        req.setAttribute("drugList", drugDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_BATCH_FORM).forward(req, resp);
    }

    private void createBatch(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        batchDAO.insert(buildFromRequest(req));
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_BATCH, Constants.ACTION_LIST));
    }

    private void updateBatch(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        BatchDTO b = buildFromRequest(req);
        b.setBatchId(Integer.parseInt(req.getParameter("batchId")));
        batchDAO.update(b);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_BATCH, Constants.ACTION_LIST));
    }

    private void deleteBatch(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        int batchId = Integer.parseInt(req.getParameter("batchId"));
        String message;
        if (batchDAO.canHardDelete(batchId)) {
            boolean ok = batchDAO.hardDelete(batchId);
            message = ok ? "Xóa lô thành công" : "Không thể xóa lô";
        } else {
            message = "Không thể xóa: lô còn tồn hoặc đã phát sinh giao dịch/audit";
        }

        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_BATCH, Constants.ACTION_LIST,
                        Constants.ATTR_SUCCESS + "=" + urlEncode(message)));
    }

    private static String urlEncode(String v) {
        return URLEncoder.encode(v == null ? "" : v, StandardCharsets.UTF_8);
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
