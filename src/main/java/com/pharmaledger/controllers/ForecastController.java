package com.pharmaledger.controllers;

import com.pharmaledger.dao.DrugDAO;
import com.pharmaledger.dao.ForecastDAO;
import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dto.ForecastSeriesDTO;
import com.pharmaledger.dto.InventoryBalanceDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Controller xem dự báo nhu cầu và gợi ý nhập hàng
 */
@WebServlet(name = "ForecastController", urlPatterns = { "/ForecastController", "/controller/ForecastController" })
public class ForecastController extends HttpServlet {

    private final ForecastDAO forecastDAO = new ForecastDAO();
    private final DrugDAO drugDAO = new DrugDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();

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
                case "Detail":
                    showDetail(req, resp);
                    break;
                case "ReorderSuggest":
                    showReorderSuggest(req, resp);
                    break;
                case "ReorderExplain":
                    showReorderExplain(req, resp);
                    break;
                default:
                    showDashboard(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_FORECAST_DASHBOARD).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }

    private void showDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<ForecastSeriesDTO> seriesList = forecastDAO.findAllSeries();
        req.setAttribute(Constants.ATTR_LIST, seriesList);
        req.setAttribute("drugList", drugDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_FORECAST_DASHBOARD).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String seriesIdStr = req.getParameter("seriesId");
        String drugIdStr = req.getParameter("drugId");

        if (seriesIdStr != null && !seriesIdStr.isEmpty()) {
            ForecastSeriesDTO series = forecastDAO.findSeriesById(Integer.parseInt(seriesIdStr));
            req.setAttribute(Constants.ATTR_ITEM, series);
        } else if (drugIdStr != null && !drugIdStr.isEmpty()) {
            List<ForecastSeriesDTO> seriesList = forecastDAO.findSeriesByDrugId(Integer.parseInt(drugIdStr));
            req.setAttribute(Constants.ATTR_LIST, seriesList);
        }
        req.getRequestDispatcher(Constants.PAGE_FORECAST_DETAIL).forward(req, resp);
    }

    private void showReorderSuggest(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<InventoryBalanceDTO> suggestions = forecastDAO.getReorderSuggestions();
        req.setAttribute(Constants.ATTR_LIST, suggestions);
        req.getRequestDispatcher(Constants.PAGE_REORDER_SUGGEST).forward(req, resp);
    }

    private void showReorderExplain(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String drugIdStr = req.getParameter("drugId");
        if (drugIdStr != null && !drugIdStr.isEmpty()) {
            int drugId = Integer.parseInt(drugIdStr);
            req.setAttribute("drug", drugDAO.findById(drugId));
            req.setAttribute("forecastList", forecastDAO.findSeriesByDrugId(drugId));
            req.setAttribute("lowStockList", inventoryDAO.findLowStock());
        }
        req.getRequestDispatcher(Constants.PAGE_REORDER_EXPLAIN).forward(req, resp);
    }
}
