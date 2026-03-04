# 12 – Luồng phân quyền Auditor – chi tiết

- **RoleFilter** (`@WebFilter("/*")`): Với mọi request không phải tĩnh (css, js, images) và không phải AuthController/login.jsp, kiểm tra session. Nếu không có session hoặc không có **USER_ROLE** → redirect `/AuthController`. Nếu có session và **role = "AU" (Auditor)** và URI chứa một trong: DrugController, SupplierController, BatchController, InventoryController, InboundController, OutboundController, AlertController, CaseController, UserController → redirect **/InventoryController?action=Dashboard**. Còn lại → chain.doFilter (cho qua).

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[Request] --> B{URI tĩnh?}
  B -->|css,js,images| C[chain.doFilter]
  B -->|AuthController, login.jsp| C
  B -->|khác| D{session + USER_ROLE?}
  D -->|không| E[redirect /AuthController]
  D -->|có| F{role == AU và URI bị chặn?}
  F -->|đúng| G[redirect /InventoryController?action=Dashboard]
  F -->|không| C
```

- **URI bị chặn với AU**: DrugController, SupplierController, BatchController, InventoryController, InboundController, OutboundController, AlertController, CaseController, UserController.  
- **AU được phép**: LedgerController, ForecastController, ReportController, MainController (nếu dùng controller=… không thuộc danh sách chặn), và InventoryController khi redirect (Dashboard là trang đích).

### Lỗi / Log

- **RoleFilter**: Không log khi redirect; không set ATTR_ERROR (chỉ redirect).  
- **Thứ tự filter**: EncodingFilter (web.xml) chạy trước; RoleFilter (@WebFilter) chạy theo thứ tự đăng ký (sau EncodingFilter).

### Giải thích

- **Auditor**: Chỉ xem được Dashboard tồn kho, Sổ cái (Ledger), Dự báo (Forecast), Báo cáo (Report). Không vào được quản lý User, Drug, Supplier, Batch, Location, Inventory (form quản lý), Inbound, Outbound, Alert, Case.  
- **Constants.ROLE_AUDITOR**: "AU". Session attribute **USER_ROLE** lấy từ AuthController khi đăng nhập.

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **Đăng nhập** | Session set USER_ROLE (AD/PH/AU); RoleFilter đọc USER_ROLE |
| **InventoryController** | Trang đích khi AU bị chặn (Dashboard) |
| **Ledger, Forecast, Report** | AU không bị chặn → có thể truy cập |
