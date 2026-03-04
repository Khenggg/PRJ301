# 10 – Luồng dự báo (Forecast) – chi tiết

- **Dashboard**: GET **ForecastController?action=Dashboard** → **ForecastDAO.findAllSeries()** + drugList → JSP forecastDashboard.
- **Detail**: GET action=Detail (+ seriesId hoặc drugId) → **ForecastDAO.findSeriesById** hoặc **findSeriesByDrugId**; points (forecast dates, predicted qty) → JSP forecastDetail.
- **ReorderSuggest**: GET action=ReorderSuggest&drugId=... → **ForecastDAO** (gợi ý nhập theo thuốc), **LedgerDAO.getOutboundDailyByDrug(drugId, days)**; tồn, minStock, suggestedQty → JSP reorderSuggest.
- **ReorderExplain**: GET action=ReorderExplain&drugId=... → Lịch sử xuất (getOutboundDailyByDrug), **GeminiService** (AI giải thích) → JSP reorderExplain.
- **GenerateForecast**: GET action=GenerateForecast&drugId=... → **ForecastDAO** + **GeminiService** (AI sinh dự báo); lưu ForecastSeries/Points → redirect hoặc forward.

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[ForecastController GET] --> B{action?}
  B -->|Dashboard| C[ForecastDAO.findAllSeries + drugList]
  B -->|Detail| D[findSeriesById hoặc findSeriesByDrugId]
  B -->|ReorderSuggest| E[ForecastDAO suggestions + LedgerDAO getOutboundDailyByDrug]
  B -->|ReorderExplain| F[LedgerDAO history + GeminiService]
  B -->|GenerateForecast| G[ForecastDAO + GeminiService lưu series]
  C --> H[JSP forecastDashboard/detail/reorderSuggest/reorderExplain]
  D --> H
  E --> H
  F --> H
  G --> I[redirect/forward]
  A --> J[Exception: printStackTrace forward forecastDashboard]
```

- **ReorderSuggest**: drugId bắt buộc; lastDays (mặc định); suggestedQty, reason, priority từ ForecastDAO; daily outbound từ LedgerDAO.
- **ReorderExplain**: drugId → lịch sử 60 ngày; gọi GeminiService để tạo đoạn giải thích (API key từ context-param).
- **GenerateForecast**: drugId → dữ liệu lịch sử; GeminiService sinh dự báo; ForecastDAO insert ForecastSeries + ForecastPoints.

### Lỗi / Log

| Tình huống | Xử lý | Log |
|------------|--------|-----|
| Exception doGet | ATTR_ERROR; forward PAGE_FORECAST_DASHBOARD | e.printStackTrace() |
| drugId/seriesId không hợp lệ | NumberFormatException → catch | |
| GeminiService lỗi (API, network) | Exception lan ra; có thể in stack trace | e.printStackTrace() |

### Giải thích

- **doPost**: Gọi doGet.  
- **Phân quyền**: Auditor không bị chặn ForecastController (chỉ chặn Drug, Supplier, Batch, Inventory, Inbound, Outbound, Alert, Case, User).  
- **GeminiService**: API key từ web.xml context-param (geminiApiKey); dùng cho ReorderExplain và GenerateForecast.

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **Drug** | ForecastSeries.drugId; ReorderSuggest/Detail/Explain/Generate theo drugId |
| **Ledger** | getOutboundDailyByDrug(drugId, days) cho lịch sử xuất |
| **Inventory** | Tồn, minStock trong gợi ý nhập |
| **Report** | ForecastQuality so sánh dự báo vs thực tế (ForecastDAO, Ledger) |
