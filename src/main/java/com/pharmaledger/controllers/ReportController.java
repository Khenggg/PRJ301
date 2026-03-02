package com.pharmaledger.controllers;

import com.google.gson.Gson;
import com.pharmaledger.dao.ReportDAO;
import com.pharmaledger.service.GeminiService;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.util.ArrayList;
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
        buildStockoutChartData(data, req);
        buildReportInsight(req, "Báo cáo nguy cơ hết hàng (Stockout). Số mặt hàng có nguy cơ: " + data.size() + ". Chi tiết: tồn hiện tại, tiêu thụ trung bình, số ngày còn tồn.", "aiInsight");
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
        buildExpiryWasteChartData(data, req);
        buildReportInsight(req, "Báo cáo thất thoát thuốc hết hạn. Số dòng: " + data.size() + ". Các khoản hủy theo lô và giá trị.", "aiInsight");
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
        buildAlertQualityChartData(summaryData, req);
        buildReportInsight(req, "Báo cáo chất lượng cảnh báo. Tổng cảnh báo: " + totalAlerts + ", đã giải quyết: " + resolvedAlerts + ". Theo từng loại rule.", "aiInsight");
        req.getRequestDispatcher(Constants.PAGE_REPORT_ALERT_QUALITY).forward(req, resp);
    }

    /**
     * BC5: Thời gian phản hồi vận hành – phiếu nhập + case tickets.
     */
    private void showOpsLatencyReport(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {
        List<Map<String, Object>> inbound = reportDAO.getInboundLatency();
        List<Map<String, Object>> caseLat = reportDAO.getCaseLatency();
        req.setAttribute("inboundLatency", inbound);
        req.setAttribute("caseLatency", caseLat);
        buildOpsLatencyChartData(inbound, caseLat, req);
        buildReportInsight(req, "Báo cáo độ trễ vận hành. Phiếu nhập: " + inbound.size() + " bản ghi; Case: " + caseLat.size() + " bản ghi. Thời gian từ tạo đến duyệt/đóng (giờ).", "aiInsight");
        req.getRequestDispatcher(Constants.PAGE_REPORT_OPS_LATENCY).forward(req, resp);
    }

    private void buildReportInsight(HttpServletRequest req, String summaryForPrompt, String attrName) {
        if (getServletContext() == null) return;
        String key = GeminiService.getApiKey(getServletContext());
        if (key == null) return;
        String prompt = "Dựa trên báo cáo sau, viết 1 đến 2 câu tóm tắt hoặc gợi ý hành động bằng tiếng Việt. Chỉ trả về văn bản, không JSON.\n\n" + summaryForPrompt;
        String insight = GeminiService.generateText(getServletContext(), prompt);
        if (insight != null && !insight.isEmpty())
            req.setAttribute(attrName, insight);
    }

    private static final Gson GSON = new Gson();

    private void buildStockoutChartData(List<Map<String, Object>> data, HttpServletRequest req) {
        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        for (Map<String, Object> row : data) {
            Object name = row.get("drugName");
            labels.add(name != null ? name.toString() : "");
            Object stock = row.get("currentStock");
            values.add(stock instanceof Number ? (Number) stock : 0);
        }
        req.setAttribute("chartLabels", labels);
        req.setAttribute("chartData", values);
        req.setAttribute("chartLabelsJson", GSON.toJson(labels));
        req.setAttribute("chartDataJson", GSON.toJson(values));
    }

    private void buildExpiryWasteChartData(List<Map<String, Object>> data, HttpServletRequest req) {
        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        for (Map<String, Object> row : data) {
            String lbl = row.get("drugName") + " " + (row.get("batchNumber") != null ? row.get("batchNumber") : "");
            labels.add(lbl.length() > 25 ? lbl.substring(0, 25) + "…" : lbl);
            Object v = row.get("totalValue");
            values.add(v != null && v instanceof Number ? (Number) v : 0);
        }
        req.setAttribute("chartLabels", labels);
        req.setAttribute("chartData", values);
        req.setAttribute("chartLabelsJson", GSON.toJson(labels));
        req.setAttribute("chartDataJson", GSON.toJson(values));
    }

    private void buildForecastQualityChartData(List<Map<String, Object>> data, HttpServletRequest req) {
        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        for (Map<String, Object> row : data) {
            String lbl = row.get("drugName") + " " + (row.get("forecastDate") != null ? row.get("forecastDate").toString() : "");
            labels.add(lbl.length() > 20 ? lbl.substring(0, 20) + "…" : lbl);
            Object mape = row.get("mapeVal");
            if (mape instanceof Number) values.add((Number) mape);
            else values.add(0);
        }
        req.setAttribute("chartLabels", labels);
        req.setAttribute("chartData", values);
        req.setAttribute("chartLabelsJson", GSON.toJson(labels));
        req.setAttribute("chartDataJson", GSON.toJson(values));
    }

    private void buildAlertQualityChartData(List<Map<String, Object>> data, HttpServletRequest req) {
        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        for (Map<String, Object> row : data) {
            labels.add(row.get("ruleType") != null ? row.get("ruleType").toString() : "");
            Object total = row.get("total");
            values.add(total instanceof Number ? (Number) total : 0);
        }
        req.setAttribute("chartLabels", labels);
        req.setAttribute("chartData", values);
    }

    private void buildOpsLatencyChartData(List<Map<String, Object>> inbound, List<Map<String, Object>> caseLat, HttpServletRequest req) {
        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        for (Map<String, Object> row : inbound) {
            labels.add("IO:" + (row.get("orderCode") != null ? row.get("orderCode").toString() : ""));
            Object h = row.get("latencyHours");
            values.add(h instanceof Number ? (Number) h : 0);
        }
        for (Map<String, Object> row : caseLat) {
            labels.add("C:" + (row.get("caseId") != null ? row.get("caseId").toString() : ""));
            Object h = row.get("latencyHours");
            values.add(h instanceof Number ? (Number) h : 0);
        }
        req.setAttribute("chartLabels", labels);
        req.setAttribute("chartData", values);
        req.setAttribute("chartLabelsJson", GSON.toJson(labels));
        req.setAttribute("chartDataJson", GSON.toJson(values));
    }
}
