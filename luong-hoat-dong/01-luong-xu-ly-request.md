# 01 – Luồng xử lý request (chung)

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

Cấu hình: [src/main/webapp/WEB-INF/web.xml](../src/main/webapp/WEB-INF/web.xml) (filters, servlet mappings, session 30 phút, geminiApiKey).
