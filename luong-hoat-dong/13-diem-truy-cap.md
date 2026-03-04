# 13 – Điểm truy cập và Front controller – chi tiết

- **Trang chủ / Welcome**: **index.jsp** (welcome-file trong web.xml) → hiện tại forward hoặc redirect tới **/AuthController** (form đăng nhập).
- **MainController** (`@WebServlet`): URL `/MainController?controller=<name>&action=<action>`. Đọc tham số **controller** (mặc định "Inventory") và **action**, redirect tới `/controller/<ControllerName>?action=<action>` (vd: controller=Drug → /controller/DrugController?action=List). Dùng như front controller tùy chọn (không khai báo trong web.xml).
- **404**: Error page trong web.xml: error-code 404 → **location /auth/login.jsp** (hoặc /AuthController tùy cấu hình).
- **Session timeout**: web.xml session-config session-timeout 30 (phút).

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[Request / hoặc /MainController] --> B{URL?}
  B -->|/ hoặc /context/| C[index.jsp]
  C --> D[forward/redirect AuthController]
  B -->|/MainController| E[MainController: đọc controller action]
  E --> F[redirect /controller/XxxController?action=...]
  B -->|404| G[error-page → auth/login.jsp]
```

- **index.jsp**: Nội dung có thể là `<jsp:forward page="/AuthController" />` hoặc redirect để user chưa đăng nhập thấy form login.  
- **MainController**: CONTROLLER_MAP ánh xạ tên (Drug, User, …) sang path /controller/DrugController, …; controller mặc định = Inventory → /controller/InventoryController.

### Lỗi / Log

- Không có log riêng cho welcome hay MainController.  
- 404: container gọi error-page; không qua RoleFilter cho error dispatch (tùy dispatcher cấu hình).

### Giải thích

- **Welcome file**: Chỉ định trong web.xml welcome-file-list (index.jsp).  
- **MainController**: Giúp gọi nhiều controller qua một URL chung; không thay thế servlet mapping trực tiếp từng controller.  
- **Session timeout**: 30 phút (AuthController cũng set setMaxInactiveInterval(30*60)).

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **Đăng nhập** | Trang đầu sau khi mở app thường là AuthController (từ index.jsp) |
| **RoleFilter** | Mọi request (trừ tĩnh, AuthController, login.jsp) đều qua RoleFilter trước khi tới servlet |
| **Inventory** | Controller mặc định của MainController → Dashboard |
