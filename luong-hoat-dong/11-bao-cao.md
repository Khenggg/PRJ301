# 11 – Luồng báo cáo (Report)

- **ReportController**: Các action **Stockout**, **ExpiryWaste**, **ForecastQuality**, **AlertQuality**, **OpsLatency** → **ReportDAO** (truy vấn theo từng báo cáo); có thể gọi **GeminiService** để tạo insight (API key từ context-param/web.xml).
