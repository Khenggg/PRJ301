# Tổng hợp luồng hoạt động dự án PharmaLedger

Tài liệu này mô tả **rõ và đầy đủ** các luồng hoạt động của hệ thống, phù hợp để ghi luồng (flow documentation) mà không đi sâu chi tiết code.

---

## 1. Luồng xử lý request (chung)

Mọi request đều đi qua thứ tự sau:

```mermaid
flowchart LR
  Request[Request] --> Enc[EncodingFilter]
  Enc --> Role[RoleFilter]
  Role --> Servlet[Controller/Servlet]
  Servlet --> DAO[DAO / GeminiService]
  DAO --> View[JSP forward hoặc redirect]
```

- **EncodingFilter**: Thiết lập UTF-8 cho request/response.
- **RoleFilter**: Cho qua tĩnh (css, js, images), AuthController, login.jsp; nếu chưa đăng nhập → redirect login; nếu role **Auditor (AU)** truy cập Drug/Supplier/Batch/Inventory/Inbound/Outbound/Alert/Case/User → redirect về Dashboard; còn lại cho qua.
- **Controller**: Đọc `action`, gọi DAO (và GeminiService nếu cần), forward JSP hoặc redirect.

Cấu hình: [src/main/webapp/WEB-INF/web.xml](src/main/webapp/WEB-INF/web.xml) (filters, servlet mappings, session 30 phút, geminiApiKey).

---

## 2. Luồng đăng nhập / đăng xuất

- **Đăng nhập**: User mở app → (RoleFilter chưa có session) → **AuthController** → form login → POST Login → **UserDAO** kiểm tra → tạo session (user, role AD/PH/AU) → redirect **InventoryController?action=Dashboard**.
- **Đăng xuất**: GET **AuthController?action=Logout** → invalidate session → redirect về màn hình login.

Chi tiết (lỗi, log, giải thích): xem [luong-hoat-dong/02-dang-nhap-dang-xuat.md](luong-hoat-dong/02-dang-nhap-dang-xuat.md).

---

## 3. Luồng dữ liệu gốc (Master data)

| Luồng            | Controller         | Hành động chính                              | Ghi chú                                   |
| ---------------- | ------------------ | -------------------------------------------- | ----------------------------------------- |
| **User**         | UserController     | List, Create, Update, Delete                 | Quản lý người dùng (admin)                |
| **Thuốc**        | DrugController     | List, Search, Detail, Create, Update, Delete | Create có thể chuyển sang Inbound         |
| **Nhà cung cấp** | SupplierController | List, Create, Update, Delete                 |                                           |
| **Lô**           | BatchController    | List, Detail, Create, Update                 | Gắn với thuốc, Create có thể sang Inbound |
| **Vị trí kho**   | LocationController | List, Create, Update, Delete                 |                                           |

Luồng chung: **Request (action)** → **Controller** → **DAO tương ứng** (UserDAO, DrugDAO, SupplierDAO, BatchDAO, LocationDAO) → forward/redirect JSP.

Chi tiết từng luồng (CRUD, lỗi, log, các luồng liên quan):  
[User](luong-hoat-dong/03-user.md), [Drug](luong-hoat-dong/03-drug.md), [Supplier](luong-hoat-dong/03-supplier.md), [Batch](luong-hoat-dong/03-batch.md), [Location](luong-hoat-dong/03-location.md).

---

## 4. Luồng tồn kho (Inventory)

- **Dashboard**: GET **InventoryController?action=Dashboard** → **InventoryDAO** (dashboard, near-expiry, low-stock) → JSP dashboard.
- **Search / NearExpiry / LowStock**: Cùng controller, action tương ứng → InventoryDAO → JSP.

---

## 5. Luồng nhập kho (Inbound)

- **Danh sách**: InboundController?action=List → **InboundDAO** → JSP list.
- **Tạo đơn**: Form Create (lấy Supplier, Batch, Drug từ DAO) → POST Create → **InboundDAO** insert đơn nhập.
- **Duyệt đơn**: Action **Approve** → **InboundDAO** + **BatchDAO** + **InventoryDAO** + **LedgerDAO** (cập nhật tồn kho và sổ cái).
- **Hủy đơn**: Action **Cancel** → InboundDAO (cập nhật trạng thái).

---

## 6. Luồng xuất kho (Outbound)

- **Danh sách**: OutboundController?action=List → **OutboundDAO** → JSP list.
- **Tạo đơn**: Form Create (lấy tồn kho từ **InventoryDAO** – balances) → POST Create → **OutboundDAO** tạo đơn.
- **Duyệt đơn**: Action **Approve** → **OutboundDAO**, **BatchDAO**, **InventoryDAO**, **LedgerDAO** (trừ tồn, ghi sổ cái).
- **Hủy đơn**: Action **Cancel** → OutboundDAO.

---

## 7. Luồng sổ cái (Ledger)

- **Chỉ đọc**: LedgerController — List, Detail, Search (theo thuốc/ngày) → **LedgerDAO**, **DrugDAO** → JSP. Dùng cho audit trail tồn kho.

---

## 8. Luồng cảnh báo (Alert)

- **Quy tắc**: AlertController — List/Create/Update (rules) → **AlertDAO**; POST **DeleteRule** xóa quy tắc.
- **Sự kiện cảnh báo**: AlertList, AlertDetail, AlertExplain → AlertDAO; POST **Acknowledge**, **ResolveAlert** → AlertDAO cập nhật trạng thái.

---

## 9. Luồng Case (ticket)

- **CaseController**: List, Create, Detail, Assign, Close → **CaseDAO**, **AlertDAO**, **UserDAO** (case gắn với alert và người xử lý).

---

## 10. Luồng dự báo (Forecast)

- **Xem**: Dashboard, Detail, ReorderSuggest, ReorderExplain → **ForecastDAO**, **DrugDAO**, **InventoryDAO**, **LedgerDAO** → JSP.
- **Sinh dự báo**: Action **GenerateForecast** → **ForecastDAO** + **GeminiService** (AI) → lưu/trả kết quả dự báo.

---

## 11. Luồng báo cáo (Report)

- **ReportController**: Các action **Stockout**, **ExpiryWaste**, **ForecastQuality**, **AlertQuality**, **OpsLatency** → **ReportDAO** (truy vấn theo từng báo cáo); có thể gọi **GeminiService** để tạo insight (API key từ context-param/web.xml).

---

## 12. Luồng phân quyền Auditor

- **RoleFilter**: Nếu role = **AU (Auditor)** và URI thuộc Drug, Supplier, Batch, Inventory, Inbound, Outbound, Alert, Case, User → redirect về **InventoryController?action=Dashboard**. Auditor thực tế chỉ dùng Dashboard, Ledger, Report.

---

## 13. Điểm truy cập và Front controller

- **Trang chủ**: `index.jsp` (welcome file).
- **MainController** (không khai báo trong web.xml): `/MainController?controller=<name>&action=<action>` chuyển tiếp tới controller tương ứng; mặc định controller = Inventory.
- **404**: Error page → `/auth/login.jsp`.

---

## Bảng tóm tắt Controller – URL – Action chính

| Controller          | URL                  | Action chính                                                                                      |
| ------------------- | -------------------- | ------------------------------------------------------------------------------------------------- |
| AuthController      | /AuthController      | (mặc định login), Login (POST), Logout                                                            |
| UserController      | /UserController      | List, Create, Update, Delete                                                                      |
| DrugController      | /DrugController      | List, Search, Detail, Create, Update, Delete                                                      |
| SupplierController  | /SupplierController  | List, Create, Update, Delete                                                                      |
| BatchController     | /BatchController     | List, Detail, Create, Update                                                                      |
| LocationController  | /LocationController  | List, Create, Update, Delete                                                                      |
| InventoryController | /InventoryController | Dashboard, Search, NearExpiry, LowStock                                                           |
| InboundController   | /InboundController   | List, Detail, Create; POST: Create, Approve, Cancel                                               |
| OutboundController  | /OutboundController  | List, Detail, Create; POST: Create, Approve, Cancel                                               |
| LedgerController    | /LedgerController    | List, Detail, Search                                                                              |
| AlertController     | /AlertController     | List, Create, Update; AlertList, AlertDetail, AlertExplain; Acknowledge, ResolveAlert, DeleteRule |
| CaseController      | /CaseController      | List, Create, Detail, Assign, Close                                                               |
| ForecastController  | /ForecastController  | Dashboard, Detail, ReorderSuggest, ReorderExplain, GenerateForecast                               |
| ReportController    | /ReportController    | Stockout, ExpiryWaste, ForecastQuality, AlertQuality, OpsLatency                                  |

---

Tài liệu này đủ để ghi luồng hoạt động: tên luồng, thứ tự bước, thành phần tham gia (Filter → Controller → DAO/Service → View), không cần chi tiết code.
