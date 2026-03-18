package com.pharmaledger.controllers;

import com.pharmaledger.dao.DrugDAO;
import com.pharmaledger.dto.DrugDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Controller quản lý thuốc (Drug CRUD + Search)
 */
@WebServlet(name = "DrugController", urlPatterns = { "/controller/DrugController" })
public class DrugController extends HttpServlet {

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
                case Constants.ACTION_SEARCH:
                    showSearch(req, resp);
                    break;
                case Constants.ACTION_DETAIL:
                    showDetail(req, resp);
                    break;
                case Constants.ACTION_CREATE:
                    req.getRequestDispatcher(Constants.PAGE_DRUG_FORM).forward(req, resp);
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
            req.getRequestDispatcher(Constants.PAGE_DRUG_LIST).forward(req, resp);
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
                    createDrug(req, resp);
                    break;
                case Constants.ACTION_UPDATE:
                    updateDrug(req, resp);
                    break;
                case Constants.ACTION_DELETE:
                    deleteDrug(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath()
                            + MainController.buildRedirectUrl(Constants.CONTROLLER_DRUG, Constants.ACTION_LIST));
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_DRUG_FORM).forward(req, resp);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<DrugDTO> list = drugDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_DRUG_LIST).forward(req, resp);
    }

    private void showSearch(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String keyword = req.getParameter("keyword");
        List<DrugDTO> list = (keyword != null && !keyword.isEmpty())
                ? drugDAO.search(keyword)
                : drugDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher(Constants.PAGE_DRUG_LIST).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("drugId"));
        DrugDTO drug = drugDAO.findById(id);
        req.setAttribute(Constants.ATTR_ITEM, drug);
        req.getRequestDispatcher(Constants.PAGE_DRUG_DETAIL).forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("drugId"));
        DrugDTO drug = drugDAO.findById(id);
        req.setAttribute(Constants.ATTR_ITEM, drug);
        req.getRequestDispatcher(Constants.PAGE_DRUG_FORM).forward(req, resp);
    }

    private void createDrug(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        DrugDTO d = buildFromRequest(req);
        drugDAO.insert(d);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_DRUG, Constants.ACTION_LIST));
    }

    private void updateDrug(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        DrugDTO d = buildFromRequest(req);
        d.setDrugId(Integer.parseInt(req.getParameter("drugId")));
        drugDAO.update(d);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_DRUG, Constants.ACTION_LIST));
    }

    private void deleteDrug(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        int id = Integer.parseInt(req.getParameter("drugId"));
        drugDAO.delete(id);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_DRUG, Constants.ACTION_LIST));
    }

    private DrugDTO buildFromRequest(HttpServletRequest req) {
        DrugDTO d = new DrugDTO();
        d.setDrugCode(req.getParameter("drugCode"));
        d.setDrugName(req.getParameter("drugName"));
        d.setActiveIngredient(req.getParameter("activeIngredient"));
        d.setDosageForm(req.getParameter("dosageForm"));
        d.setStrength(req.getParameter("strength"));
        d.setUnit(req.getParameter("unit"));
        String minStock = req.getParameter("minStock");
        d.setMinStock(minStock != null && !minStock.isEmpty() ? Integer.parseInt(minStock) : 0);
        d.setDescription(req.getParameter("description"));
        return d;
    }
}
