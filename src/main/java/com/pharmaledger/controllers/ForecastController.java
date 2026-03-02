package com.pharmaledger.controllers;

import com.pharmaledger.dao.DrugDAO;
import com.pharmaledger.dao.ForecastDAO;
import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dto.ForecastPointDTO;
import com.pharmaledger.dto.ForecastSeriesDTO;
import com.pharmaledger.dto.InventoryBalanceDTO;
import com.pharmaledger.service.GeminiService;
import com.google.gson.Gson;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller xem dự báo nhu cầu và gợi ý nhập hàng
 */
@WebServlet(name = "ForecastController", urlPatterns = { "/ForecastController", "/controller/ForecastController" })
public class ForecastController extends HttpServlet {

    private final ForecastDAO forecastDAO = new ForecastDAO();
    private final DrugDAO drugDAO = new DrugDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final LedgerDAO ledgerDAO = new LedgerDAO();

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
                case "GenerateForecast":
                    generateForecast(req, resp);
                    return;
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
            // Chart data for forecast detail (labels = dates, data = predicted quantities)
            List<String> labels = new ArrayList<>();
            List<Number> data = new ArrayList<>();
            if (series != null && series.getPoints() != null && !series.getPoints().isEmpty()) {
                for (ForecastPointDTO pt : series.getPoints()) {
                    labels.add(pt.getForecastDate() != null ? pt.getForecastDate().toString() : "");
                    data.add(pt.getPredictedQuantity() != null ? pt.getPredictedQuantity().intValue() : 0);
                }
            }
            req.setAttribute("chartLabels", labels);
            req.setAttribute("chartData", data);
            req.setAttribute("chartLabelsJson", new Gson().toJson(labels));
            req.setAttribute("chartDataJson", new Gson().toJson(data));
        } else if (drugIdStr != null && !drugIdStr.isEmpty()) {
            int drugId = Integer.parseInt(drugIdStr);
            List<ForecastSeriesDTO> seriesList = forecastDAO.findSeriesByDrugId(drugId);
            req.setAttribute(Constants.ATTR_LIST, seriesList);
            if (!seriesList.isEmpty()) {
                ForecastSeriesDTO first = forecastDAO.findSeriesById(seriesList.get(0).getSeriesId());
                req.setAttribute(Constants.ATTR_ITEM, first);
                List<String> labels = new ArrayList<>();
                List<Number> data = new ArrayList<>();
                if (first != null && first.getPoints() != null && !first.getPoints().isEmpty()) {
                    for (ForecastPointDTO pt : first.getPoints()) {
                        labels.add(pt.getForecastDate() != null ? pt.getForecastDate().toString() : "");
                        data.add(pt.getPredictedQuantity() != null ? pt.getPredictedQuantity().intValue() : 0);
                    }
                }
                req.setAttribute("chartLabelsJson", new Gson().toJson(labels));
                req.setAttribute("chartDataJson", new Gson().toJson(data));
            } else {
                req.setAttribute("chartLabelsJson", "[]");
                req.setAttribute("chartDataJson", "[]");
            }
        } else {
            req.setAttribute("chartLabelsJson", "[]");
            req.setAttribute("chartDataJson", "[]");
        }
        req.setAttribute("drugList", drugDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_FORECAST_DETAIL).forward(req, resp);
    }

    private void showReorderSuggest(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<InventoryBalanceDTO> suggestions = forecastDAO.getReorderSuggestions();
        int needIn7Days = 0;
        BigDecimal totalEstimatedCost = BigDecimal.ZERO;
        for (InventoryBalanceDTO s : suggestions) {
            if ("CRITICAL".equals(s.getPriority()) || "HIGH".equals(s.getPriority()))
                needIn7Days++;
            if (s.getEstimatedCost() != null)
                totalEstimatedCost = totalEstimatedCost.add(s.getEstimatedCost());
        }
        totalEstimatedCost = totalEstimatedCost.setScale(0, RoundingMode.HALF_UP);
        req.setAttribute(Constants.ATTR_LIST, suggestions);
        req.setAttribute("needIn7Days", needIn7Days);
        req.setAttribute("totalEstimatedCost", totalEstimatedCost);
        req.getRequestDispatcher(Constants.PAGE_REORDER_SUGGEST).forward(req, resp);
    }

    private void showReorderExplain(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        String drugIdStr = req.getParameter("drugId");
        if (drugIdStr == null || drugIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/ForecastController?action=ReorderSuggest");
            return;
        }
        int drugId = Integer.parseInt(drugIdStr);
        List<InventoryBalanceDTO> suggestions = forecastDAO.getReorderSuggestions();
        InventoryBalanceDTO suggestion = null;
        for (InventoryBalanceDTO s : suggestions) {
            if (s.getDrugId() != null && s.getDrugId() == drugId) {
                suggestion = s;
                break;
            }
        }
        if (suggestion == null) {
            req.setAttribute(Constants.ATTR_ERROR, "Không tìm thấy gợi ý nhập hàng cho thuốc này.");
            req.getRequestDispatcher(Constants.PAGE_REORDER_SUGGEST).forward(req, resp);
            return;
        }
        int lastDays = 30;
        List<Map<String, Object>> dailyOut = ledgerDAO.getOutboundDailyByDrug(drugId, lastDays);
        int totalOut = 0;
        for (Map<String, Object> row : dailyOut) {
            Object q = row.get("quantity");
            if (q instanceof Number) totalOut += ((Number) q).intValue();
        }
        int avgDailyUsage = lastDays > 0 ? totalOut / lastDays : 0;
        int currentStock = suggestion.getQuantity();
        int daysOfStock = avgDailyUsage > 0 ? (currentStock / avgDailyUsage) : (currentStock > 0 ? 999 : 0);
        int leadTimeDays = 7;

        Map<String, Object> d = new LinkedHashMap<>();
        d.put("drugId", drugId);
        d.put("drugCode", suggestion.getDrugCode());
        d.put("drugName", suggestion.getDrugName());
        d.put("currentStock", currentStock);
        d.put("suggestedQty", suggestion.getSuggestedQty() != null ? suggestion.getSuggestedQty() : 0);
        d.put("unit", suggestion.getUnit() != null ? suggestion.getUnit() : "");
        d.put("avgDailyUsage", avgDailyUsage);
        d.put("daysOfStock", daysOfStock);
        d.put("leadTimeDays", leadTimeDays);
        d.put("unitPrice", suggestion.getUnitPrice());
        d.put("estimatedCost", suggestion.getEstimatedCost());

        req.setAttribute(Constants.ATTR_ITEM, d);
        req.setAttribute("forecastList", forecastDAO.findSeriesByDrugId(drugId));
        req.setAttribute("lowStockList", inventoryDAO.findLowStock());
        req.getRequestDispatcher(Constants.PAGE_REORDER_EXPLAIN).forward(req, resp);
    }

    /**
     * Tạo dự báo nhu cầu bằng Gemini AI từ lịch sử xuất kho (OUTBOUND) theo thuốc.
     * Bắt mọi lỗi và redirect về Dashboard với tham số error để tránh màn hình trắng.
     */
    private void generateForecast(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String ctx = req.getContextPath();
        String redirectError = ctx + "/ForecastController?action=Dashboard";
        try {
            String drugIdStr = req.getParameter("drugId");
            if (drugIdStr == null || drugIdStr.isEmpty()) {
                redirect(resp, redirectError + "&error=" + enc("Chọn thuốc để tạo dự báo."));
                return;
            }
            int drugId;
            try {
                drugId = Integer.parseInt(drugIdStr);
            } catch (NumberFormatException e) {
                redirect(resp, redirectError + "&error=" + enc("Mã thuốc không hợp lệ."));
                return;
            }
            int horizonDays = 7;
            String hStr = req.getParameter("horizonDays");
            if (hStr != null && !hStr.isEmpty()) {
                try {
                    horizonDays = Integer.parseInt(hStr);
                    if (horizonDays < 1) horizonDays = 7;
                    if (horizonDays > 30) horizonDays = 30;
                } catch (NumberFormatException ignored) { }
            }

            List<Map<String, Object>> history = ledgerDAO.getOutboundDailyByDrug(drugId, 60);
            if (history == null) history = new ArrayList<>();
            com.pharmaledger.dto.DrugDTO drug = drugDAO.findById(drugId);
            String drugName = drug != null ? drug.getDrugName() : ("Thuốc #" + drugId);

            StringBuilder dataLines = new StringBuilder();
            for (Map<String, Object> row : history) {
                Object d = row.get("date");
                Object q = row.get("quantity");
                dataLines.append(d != null ? d.toString() : "").append("\t").append(q != null ? q.toString() : "0").append("\n");
            }
            if (dataLines.length() == 0) {
                dataLines.append("(Chưa có dữ liệu xuất kho)\n");
            }

            String prompt = "You are a demand forecasting assistant for a pharmacy. For drug: " + drugName + ".\n"
                    + "Daily outbound quantities (date, quantity) in the last 60 days:\n"
                    + "date\tquantity\n" + dataLines.toString()
                    + "\nPredict the next " + horizonDays + " days. Return ONLY a JSON array of objects, each with keys: \"date\" (string YYYY-MM-DD), \"quantity\" (integer). No explanation, no markdown.";
            String apiKey = GeminiService.getApiKey(getServletContext());
            if (apiKey == null) {
                redirect(resp, redirectError + "&error=" + enc("Không cấu hình API key Gemini."));
                return;
            }
            String raw = GeminiService.generateText(getServletContext(), prompt);
            if (raw == null || raw.isEmpty()) {
                redirect(resp, redirectError + "&error=" + enc("Không thể tạo dự báo từ AI. Thử lại sau."));
                return;
            }
            List<Map<String, Object>> forecastList = GeminiService.parseForecastJson(raw);
            if (forecastList == null || forecastList.isEmpty()) {
                redirect(resp, redirectError + "&error=" + enc("AI không trả về dữ liệu dự báo hợp lệ."));
                return;
            }

            ForecastSeriesDTO series = new ForecastSeriesDTO();
            series.setDrugId(drugId);
            series.setForecastType("WEEKLY");
            series.setModelName("Gemini");
            series.setHorizonDays(horizonDays);
            int seriesId = forecastDAO.insertSeries(series);
            if (seriesId <= 0) {
                redirect(resp, redirectError + "&error=" + enc("Lỗi lưu chuỗi dự báo."));
                return;
            }
            BigDecimal confidence = new BigDecimal("0.85");
            for (Map<String, Object> row : forecastList) {
                Object dateObj = row.get("date");
                if (dateObj == null) continue;
                String dateStr = dateObj.toString().trim();
                if (dateStr.isEmpty()) continue;
                java.sql.Date fd;
                try {
                    fd = java.sql.Date.valueOf(dateStr);
                } catch (IllegalArgumentException e) {
                    continue;
                }
                Object qtyObj = row.get("quantity");
                Number qty = (qtyObj instanceof Number) ? (Number) qtyObj : null;
                ForecastPointDTO pt = new ForecastPointDTO();
                pt.setSeriesId(seriesId);
                pt.setForecastDate(new java.util.Date(fd.getTime()));
                pt.setPredictedQuantity(qty != null ? BigDecimal.valueOf(qty.intValue()) : BigDecimal.ZERO);
                pt.setLowerBound(null);
                pt.setUpperBound(null);
                pt.setConfidence(confidence);
                forecastDAO.insertPoint(pt);
            }
            redirect(resp, ctx + "/ForecastController?action=Detail&seriesId=" + seriesId + "&created=1");
        } catch (Exception e) {
            e.printStackTrace();
            try {
                redirect(resp, redirectError + "&error=" + enc("Lỗi: " + (e.getMessage() != null ? e.getMessage() : "Thử lại sau.")));
            } catch (Exception e2) {
                resp.sendRedirect(redirectError);
            }
        }
    }

    private static void redirect(HttpServletResponse resp, String url) throws IOException {
        resp.sendRedirect(url);
    }

    private static String enc(String s) {
        try {
            return URLEncoder.encode(s != null ? s : "", "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }
}
