package com.pharmaledger.controllers;

import com.pharmaledger.dao.LocationDAO;
import com.pharmaledger.dto.InventoryLocationDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Controller quản lý vị trí kho (Location CRUD)
 */
@WebServlet(name = "LocationController", urlPatterns = { "/controller/LocationController" })
public class LocationController extends HttpServlet {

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
                case Constants.ACTION_CREATE:
                    req.getRequestDispatcher(Constants.PAGE_LOCATION_FORM).forward(req, resp);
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
            req.getRequestDispatcher(Constants.PAGE_LOCATION_LIST).forward(req, resp);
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
                    createLocation(req, resp);
                    break;
                case Constants.ACTION_UPDATE:
                    updateLocation(req, resp);
                    break;
                case Constants.ACTION_DELETE:
                    deleteLocation(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath()
                            + MainController.buildRedirectUrl(Constants.CONTROLLER_LOCATION, Constants.ACTION_LIST));
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_LOCATION_FORM).forward(req, resp);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<InventoryLocationDTO> list = locationDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_LOCATION_LIST).forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("locationId"));
        req.setAttribute(Constants.ATTR_ITEM, locationDAO.findById(id));
        req.getRequestDispatcher(Constants.PAGE_LOCATION_FORM).forward(req, resp);
    }

    private void createLocation(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        locationDAO.insert(buildFromRequest(req));
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_LOCATION, Constants.ACTION_LIST));
    }

    private void updateLocation(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        InventoryLocationDTO loc = buildFromRequest(req);
        loc.setLocationId(Integer.parseInt(req.getParameter("locationId")));
        locationDAO.update(loc);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_LOCATION, Constants.ACTION_LIST));
    }

    private void deleteLocation(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        locationDAO.delete(Integer.parseInt(req.getParameter("locationId")));
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_LOCATION, Constants.ACTION_LIST));
    }

    private InventoryLocationDTO buildFromRequest(HttpServletRequest req) {
        InventoryLocationDTO loc = new InventoryLocationDTO();
        loc.setLocationCode(req.getParameter("locationCode"));
        loc.setLocationName(req.getParameter("locationName"));
        loc.setLocationType(req.getParameter("locationType"));
        loc.setDescription(req.getParameter("description"));
        return loc;
    }
}
