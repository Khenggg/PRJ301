package com.pharmaledger.controllers;

import com.pharmaledger.dao.SupplierDAO;
import com.pharmaledger.dto.SupplierDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Controller quản lý nhà cung cấp (Supplier CRUD)
 */
@WebServlet(name = "SupplierController", urlPatterns = { "/SupplierController", "/controller/SupplierController" })
public class SupplierController extends HttpServlet {

    private final SupplierDAO supplierDAO = new SupplierDAO();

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
            req.getRequestDispatcher(Constants.PAGE_SUPPLIER_LIST).forward(req, resp);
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
                    createSupplier(req, resp);
                    break;
                case Constants.ACTION_UPDATE:
                    updateSupplier(req, resp);
                    break;
                case Constants.ACTION_DELETE:
                    deleteSupplier(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/SupplierController?action=List");
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_SUPPLIER_FORM).forward(req, resp);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<SupplierDTO> list = supplierDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_SUPPLIER_LIST).forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("supplierId"));
        req.setAttribute(Constants.ATTR_ITEM, supplierDAO.findById(id));
        req.getRequestDispatcher(Constants.PAGE_SUPPLIER_FORM).forward(req, resp);
    }

    private void createSupplier(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        supplierDAO.insert(buildFromRequest(req));
        String returnUrl = req.getParameter("returnUrl");
        if (returnUrl != null && !returnUrl.isEmpty()
                && returnUrl.startsWith(req.getContextPath()) && !returnUrl.contains("//")) {
            resp.sendRedirect(returnUrl);
        } else {
            resp.sendRedirect(req.getContextPath() + "/SupplierController?action=List");
        }
    }

    private void updateSupplier(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        SupplierDTO s = buildFromRequest(req);
        s.setSupplierId(Integer.parseInt(req.getParameter("supplierId")));
        supplierDAO.update(s);
        resp.sendRedirect(req.getContextPath() + "/SupplierController?action=List");
    }

    private void deleteSupplier(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        supplierDAO.delete(Integer.parseInt(req.getParameter("supplierId")));
        resp.sendRedirect(req.getContextPath() + "/SupplierController?action=List");
    }

    private SupplierDTO buildFromRequest(HttpServletRequest req) {
        SupplierDTO s = new SupplierDTO();
        s.setSupplierCode(req.getParameter("supplierCode"));
        s.setSupplierName(req.getParameter("supplierName"));
        s.setContactPerson(req.getParameter("contactPerson"));
        s.setPhone(req.getParameter("phone"));
        s.setEmail(req.getParameter("email"));
        s.setAddress(req.getParameter("address"));
        s.setTaxCode(req.getParameter("taxCode"));
        String cp = req.getParameter("contractPrice");
        if (cp != null && !cp.isEmpty())
            s.setContractPrice(new BigDecimal(cp));
        return s;
    }
}
