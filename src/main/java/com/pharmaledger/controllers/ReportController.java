package com.pharmaledger.controllers;

import com.pharmaledger.dao.ReportDAO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.util.List;
import java.util.Map;

/**
 * Controller báo cáo thống kê tổng hợp.
 * Tất cả báo cáo đều được phục vụ bởi ReportDAO với các query SQL chuyên biệt.
 */
@WebServlet(name = "ReportController", urlPatterns = { "/ReportController", "/controller/ReportController" })
public class ReportController extends HttpServlet {

    private final ReportDAO reportDAO = new ReportDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null)
            action = "Stockout";
        try {
            switch (action) {
                case "Stockout":
                    showStockoutReport(req, resp);
                    break;
                case "ExpiryWaste":
                    showExpiryWasteReport(req, resp);
                    break;
                case "ForecastQuality":
                    showForecastQualityReport(req, resp);
                    break;
                case "AlertQuality":
                    showAlertQualityReport(req, resp);
                    break;
                case "OpsLatency":
                    showOpsLatencyReport(req, resp);
                    break;
                default:
                    showStockoutReport(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_REPORT_STOCKOUT).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }

    /**
     * BC1: Stockout Risk – thuốc sắp hết hàng (dưới ngưỡng minStock hoặc còn < 14
     * ngày tồn).
     */
    private void showStockoutReport(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {
        List<Map<String, Object>> data = reportDAO.getStockoutRisk();
        req.setAttribute(Constants.ATTR_LIST, data);
        req.getRequestDispatcher(Constants.PAGE_REPORT_STOCKOUT).forward(req, resp);
    }

    /**
     * BC2: Chi phí hủy thuốc hết hạn – lọc theo khoảng ngày nếu được truyền vào.
     */
    private void showExpiryWasteReport(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {
        String fromStr = req.getParameter("fromDate");
        String toStr = req.getParameter("toDate");
        Date from = (fromStr != null && !fromStr.isEmpty()) ? Date.valueOf(fromStr) : null;
        Date to = (toStr != null && !toStr.isEmpty()) ? Date.valueOf(toStr) : null;

        List<Map<String, Object>> data = reportDAO.getExpiryWaste(from, to);
        req.setAttribute(Constants.ATTR_LIST, data);
        req.setAttribute("fromDate", fromStr);
        req.setAttribute("toDate", toStr);
        req.getRequestDispatcher(Constants.PAGE_REPORT_EXPIRY_WASTE).forward(req, resp);
    }

    /**
     * BC3: Độ chính xác dự báo (MAE / MAPE theo từng thuốc + model).
     */
    private void showForecastQualityReport(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {
        List<Map<String, Object>> data = reportDAO.getForecastQuality();
        req.setAttribute(Constants.ATTR_LIST, data);
        req.getRequestDispatcher(Constants.PAGE_REPORT_FORECAST_QUALITY).forward(req, resp);
    }

    /**
     * BC4: Độ chính xác cảnh báo – tổng hợp theo loại rule, tỷ lệ giải quyết, thời
     * gian phản hồi.
     * Fix: load dữ liệu MỘT LẦN từ DB thay vì 4 query riêng biệt.
     */
    private void showAlertQualityReport(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {
        // Dùng ReportDAO.getAlertQuality() – kết quả đã tổng hợp sẵn trong SQL
        List<Map<String, Object>> summaryData = reportDAO.getAlertQuality();
        req.setAttribute(Constants.ATTR_LIST, summaryData);

        // Tổng đếm tổng hợp từ kết quả (không cần DB call thêm)
        int totalAlerts = 0;
        int resolvedAlerts = 0;
        for (Map<String, Object> row : summaryData) {
            Number total = (Number) row.get("total");
            Number resolved = (Number) row.get("resolved");
            if (total != null)
                totalAlerts += total.intValue();
            if (resolved != null)
                resolvedAlerts += resolved.intValue();
        }
        req.setAttribute("totalAlerts", totalAlerts);
        req.setAttribute("resolvedAlerts", resolvedAlerts);
        req.getRequestDispatcher(Constants.PAGE_REPORT_ALERT_QUALITY).forward(req, resp);
    }

    /**
     * BC5: Thời gian phản hồi vận hành – phiếu nhập + case tickets.
     */
    private void showOpsLatencyReport(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {
        req.setAttribute("inboundLatency", reportDAO.getInboundLatency());
        req.setAttribute("caseLatency", reportDAO.getCaseLatency());
        req.getRequestDispatcher(Constants.PAGE_REPORT_OPS_LATENCY).forward(req, resp);
    }
}
