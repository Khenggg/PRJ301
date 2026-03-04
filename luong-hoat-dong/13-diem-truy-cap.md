# 13 – Điểm truy cập và Front controller

- **Trang chủ**: `index.jsp` (welcome file).
- **MainController** (không khai báo trong web.xml): `/MainController?controller=<name>&action=<action>` chuyển tiếp tới controller tương ứng; mặc định controller = Inventory.
- **404**: Error page → `/auth/login.jsp`.
