# PharmaLedger Auto Alert - What’s New (vs Baseline)

## Baseline (ban đầu)
Theo tài liệu `SCREEN_REQUIREMENTS.md`, UI JSP cho hệ thống được xem là còn thiếu (pending) và luồng ứng dụng (MVC2 + CRUD + cảnh báo/Case + báo cáo/AI) chưa được hoàn thiện đồng bộ.

Tài liệu này tổng hợp các điểm **mới/được hoàn thiện** trong nhánh hiện tại, tập trung vào:
- Luồng điều hướng theo **MVC2 Front Controller (`MainController`)**
- Hoàn thiện các module UI/Backend chính
- Bổ sung các nghiệp vụ cảnh báo tự động + case management
- Fix các lỗi liên quan redirect/session/đường dẫn JSP

## Các tính năng mới/được hoàn thiện

### 1. MVC2 + Front Controller hoạt động đúng
- Chuẩn hóa điều hướng qua `MainController` từ mọi URL dạng: `MainController?controller=X&action=Y`.
- Chuẩn hóa mapping controller constant (`Constants.CONTROLLER_*`) sang servlet path (`CONTROLLER_MAP`).

### 2. Xác thực + phân quyền (RBAC) theo role
- `RoleFilter` chặn truy cập không hợp lệ dựa trên `session` và tham số `controller`.
- Thiết lập danh sách controller cho từng role (ví dụ Auditor, Admin-only).
- Trang `login.jsp` hiển thị `ERROR_MESSAGE` cả từ `requestScope` lẫn `param` để bắt lỗi sau redirect.
- `AuthController` dùng `resp.encodeRedirectURL()` để hỗ trợ môi trường cookie-less (URL rewriting).

### 3. Nhật ký kiểm toán (Audit Log)
- Thêm `AuditLogController` và quyền truy cập cho cả `AD` và `AU`.
- Tạo menu điều hướng “Nhật ký kiểm toán” trong `header.jsp`.

### 4. Module Alert + Case Ticket
- `AlertDAO` bổ sung thông tin rule (ví dụ `ruleType`, `thresholdValue`) khi join để render đúng dữ liệu.
- `AlertEventDTO` thêm field tương ứng và các JSP (alerts/alert detail/explain) được chỉnh đúng biến hiển thị.
- `CaseController` thêm `action=Create` để tạo case từ một alert event (kèm check trùng bằng `CaseDAO.findByEventId`).
- Các JSP case (list/detail/close) được chỉnh để map đúng field (`alertTitle`, `alertType`, …).

### 5. Module Inventory: tìm kiếm nâng cao + Điều chuyển kho
- `InventoryController` hỗ trợ `action=Transfer` để điều chuyển stock giữa các location.
- Bổ sung UI `transferForm.jsp`.
- `InventoryDAO.transfer(...)` cập nhật stock theo transaction và ghi sổ ledger (`StockLedgerDTO`) để tạo audit trail.
- Gắn hash/blockchain anchoring cho các giao dịch ledger (qua `BlockchainAnchorDAO`).

### 6. AI/Forecast + Giải thích
- `ForecastController` cung cấp dashboard/detail cho forecast.
- Các trang AI (dashboard/detail/reorder suggest/explain) được chỉnh để hiển thị đúng dữ liệu theo DTO hiện có.

### 7. Cảnh báo tự động (Scheduler) + anomaly detection
- `AlertSchedulerService` có nhánh xử lý rule `ANOMALY_CONSUMPTION`.
- Bổ sung truy vấn phát hiện bất thường từ `LedgerDAO` (spike consumption theo thống kê).
- Scheduler tạo `AlertEventDTO`, lưu vào DB, và gửi notification/anchoring theo pipeline cảnh báo.

### 8. Reports/Analytics
- `ReportController` hỗ trợ các báo cáo: stockout rate, expiry waste, forecast quality, alert quality, ops latency.

## Các fix “quan trọng” để chạy mượt (nhất là khi deploy)
- Fix lỗi 404 “bị đẩy về login”: thay vì map `404 -> login.jsp`, chuyển sang trang `error/404.jsp` để lộ nguyên nhân thật.
- Fix lỗi forward JSP: đổi toàn bộ `Constants.PAGE_*` sang đường dẫn **absolute** (bắt đầu bằng `/`) để tránh `getRequestDispatcher()` resolve sai kiểu `relative path`.
- Bổ sung logging để truy vết luồng login + redirect/RoleFilter.

## Kiểm thử nhanh (recommended)
1. Truy cập `http://localhost:8084/PharmaLedger/` -> login.
2. Login và vào `InventoryController&action=Dashboard`.
3. Test một case: vào `AlertDetail` -> “Tạo Case”.
4. Test transfer: `InventoryController&action=Transfer` -> submit form.

