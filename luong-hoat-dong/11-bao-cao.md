# 11 – Luồng báo cáo (Report) – chi tiết

- **Stockout**: GET **ReportController?action=Stockout** → **ReportDAO.getStockoutRisk()** (thuốc dưới minStock hoặc còn &lt; 14 ngày tồn) → build chart data; có thể **GeminiService** insight → JSP reportStockout.
- **ExpiryWaste**: GET action=ExpiryWaste (+ fromDate, toDate?) → **ReportDAO** chi phí hủy thuốc hết hạn trong khoảng ngày → JSP reportExpiryWaste.
- **ForecastQuality**: GET action=ForecastQuality → **ReportDAO** so sánh dự báo vs thực tế xuất (ForecastPoints vs StockLedger) → JSP reportForecastQuality.
- **AlertQuality**: GET action=AlertQuality → **ReportDAO** thống kê cảnh báo (số event, thời gian xử lý, …) → JSP reportAlertQuality.
- **OpsLatency**: GET action=OpsLatency → **ReportDAO** độ trễ nghiệp vụ (đơn nhập/xuất từ tạo đến duyệt) → JSP reportOpsLatency.

Tất cả báo cáo: ReportDAO query chuyên biệt; một số có gọi **GeminiService** để tạo insight (buildReportInsight).

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[ReportController GET] --> B{action?}
  B -->|Stockout| C[ReportDAO.getStockoutRisk + chart + Gemini insight]
  B -->|ExpiryWaste| D[ReportDAO expiry waste]
  B -->|ForecastQuality| E[ReportDAO forecast vs actual]
  B -->|AlertQuality| F[ReportDAO alert stats]
  B -->|OpsLatency| G[ReportDAO ops latency]
  C --> H[JSP report*]
  D --> H
  E --> H
  F --> H
  G --> H
  A --> I[Exception: printStackTrace forward reportStockout]
```

- **Stockout**: Số mặt hàng có nguy cơ hết hàng; buildStockoutChartData; buildReportInsight với mô tả + GeminiService (nếu có).
- **ExpiryWaste**: Tham số fromDate, toDate (optional); query chi phí hủy theo khoảng ngày.
- **ForecastQuality / AlertQuality / OpsLatency**: ReportDAO method tương ứng; có thể có insight từ Gemini.

### Lỗi / Log

| Tình huống | Xử lý | Log |
|------------|--------|-----|
| Exception doGet | ATTR_ERROR; forward PAGE_REPORT_STOCKOUT | e.printStackTrace() |
| ReportDAO/GeminiService lỗi | Exception lan ra | |

### Giải thích

- **doPost**: Gọi doGet.  
- **Phân quyền**: Auditor không bị chặn ReportController; Auditor thực tế chỉ dùng Dashboard, Ledger, Report.  
- **GeminiService**: buildReportInsight (context-param geminiApiKey).

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **Drug** | Stockout/Expiry theo thuốc; ForecastQuality theo drugId |
| **Inventory** | Stockout dùng tồn, minStock |
| **Ledger** | Xuất thực tế cho ForecastQuality; giao dịch cho Ops |
| **Forecast** | ForecastQuality so sánh ForecastPoints vs actual |
| **Alert** | AlertQuality thống kê AlertEvents |
| **Inbound/Outbound** | OpsLatency (thời gian từ tạo đến duyệt đơn) |
