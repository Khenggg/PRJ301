# 02 – Luồng đăng nhập / đăng xuất

- **Đăng nhập**: User mở app → (RoleFilter chưa có session) → **AuthController** → form login → POST Login → **UserDAO** kiểm tra → tạo session (user, role AD/PH/AU) → redirect **InventoryController?action=Dashboard**.
- **Đăng xuất**: GET **AuthController?action=Logout** → invalidate session → redirect về màn hình login.

---

## Chi tiết luồng đăng nhập và đăng xuất (lỗi, log, giải thích)

Phần này mô tả sâu luồng đăng nhập/đăng xuất: thứ tự xử lý, xử lý lỗi, cơ chế log hiện tại và giải thích từng bước.

### Luồng đăng nhập (Login) – từng bước

```mermaid
flowchart TB
  subgraph request [Request]
    A[User gửi GET/POST tới AuthController hoặc index]
  end
  subgraph filters [Filters]
    B[EncodingFilter: UTF-8]
    C[RoleFilter: URI AuthController/login.jsp cho qua]
  end
  subgraph auth [AuthController]
    D{action?}
    E[doGet: forward login.jsp]
    F[doPost: action=Login]
    G[handleLogin]
  end
  subgraph dao [UserDAO]
    H[findByUsernameAndPassword]
    I[PasswordUtils.hash so sánh với DB]
  end
  subgraph outcome [Kết quả]
    J[user != null: session + redirect Dashboard]
    K[user == null: ERROR_MESSAGE + forward login]
    L[Exception: printStackTrace + ERROR_MESSAGE + forward login]
  end
  A --> B --> C
  C --> D
  D -->|default| E
  D -->|Logout| M[handleLogout]
  F --> G
  G --> H --> I
  H --> J
  H --> K
  G -->|catch| L
```

1. **Vào ứng dụng (chưa đăng nhập)**  
   User truy cập `/` hoặc bất kỳ URL nào → **EncodingFilter** đặt request/response UTF-8 → **RoleFilter** kiểm tra URI: nếu là `AuthController` hoặc `login.jsp` thì cho qua; nếu không có session hoặc không có `USER_ROLE` thì redirect về `/AuthController`.

2. **Hiển thị form đăng nhập**  
   GET `/AuthController` (không có `action`) → [AuthController.doGet](../src/main/java/com/pharmaledger/controllers/AuthController.java): `action` rỗng → forward tới [auth/login.jsp](../src/main/webapp/auth/login.jsp). Trang login hiển thị form POST với `action=Login`, `username`, `password`; nếu có `ERROR_MESSAGE` trong request thì hiển thị trong `.alert-box.error`.

3. **Gửi form đăng nhập**  
   POST `/AuthController` với `action=Login`, `username`, `password` → **AuthController.doPost** gọi **handleLogin**.

4. **Xác thực trong handleLogin**  
   - Lấy `username`, `password` từ request.  
   - Gọi **UserDAO.findByUsernameAndPassword(username, password)**:
     - SQL: `SELECT * FROM Users WHERE username = ? AND password = ? AND isActive = 1`.
     - Mật khẩu nhập vào được băm bằng **PasswordUtils.hash** (SHA-256) rồi so sánh với cột `password` trong DB (xem [PasswordUtils](../src/main/java/com/pharmaledger/utils/PasswordUtils.java), [UserDAO](../src/main/java/com/pharmaledger/dao/UserDAO.java)).
   - Nếu **user != null**: tạo session (`req.getSession(true)`), set `LOGIN_USER` (UserDTO) và `USER_ROLE` (roleId: AD/PH/AU), `setMaxInactiveInterval(30*60)` (30 phút), redirect đến `/InventoryController?action=Dashboard`.
   - Nếu **user == null**: set request attribute `ERROR_MESSAGE = "Tên đăng nhập hoặc mật khẩu không đúng!"`, forward lại `auth/login.jsp` (form vẫn hiển thị, thông báo lỗi hiển thị trên trang).
   - Nếu có **Exception** (DB, hash, v.v.): `e.printStackTrace()` in stack trace ra console; set `ERROR_MESSAGE = "Lỗi hệ thống: " + e.getMessage()`; forward lại `auth/login.jsp`.

### Luồng đăng xuất (Logout)

```mermaid
flowchart LR
  A[GET AuthController?action=Logout] --> B[RoleFilter cho qua]
  B --> C[AuthController.doGet]
  C --> D[handleLogout]
  D --> E[session = getSession false]
  E --> F{session != null?}
  F -->|Có| G[session.invalidate]
  F -->|Không| H[redirect]
  G --> H
  H --> I[redirect /AuthController]
```

- GET `/AuthController?action=Logout` → **RoleFilter** vẫn cho qua vì URI chứa `AuthController`.  
- **handleLogout**: lấy session với `getSession(false)` (không tạo mới). Nếu session khác null thì `session.invalidate()`. Sau đó luôn redirect về `/AuthController` (trang login). Không có xử lý lỗi hay log riêng cho logout.

### Các trường hợp lỗi đăng nhập

| Tình huống | Xử lý trong code | Người dùng thấy |
|------------|-------------------|-----------------|
| Sai tên đăng nhập hoặc mật khẩu | `findByUsernameAndPassword` trả về null → set `ERROR_MESSAGE` → forward login.jsp | Thông báo: "Tên đăng nhập hoặc mật khẩu không đúng!" |
| Tài khoản bị vô hiệu hóa (isActive = 0) | Điều kiện SQL `isActive = 1` → không có bản ghi → null → giống sai mật khẩu | Cùng thông báo sai mật khẩu (không phân biệt) |
| Username/password null hoặc rỗng | Vẫn gọi DAO; hash("") so với DB thường không khớp → null | Thông báo sai mật khẩu |
| Lỗi kết nối DB (SQLException, ClassNotFoundException) | Catch Exception trong handleLogin → printStackTrace + set ERROR_MESSAGE với e.getMessage() | "Lỗi hệ thống: ..." (nội dung có thể lộ chi tiết kỹ thuật) |
| Lỗi khác (vd: SHA-256 không tồn tại) | Cùng catch → printStackTrace + ERROR_MESSAGE | "Lỗi hệ thống: ..." |
| POST không có action hoặc action khác Login | doPost redirect về `/AuthController` | Trang login (không có thông báo lỗi) |

### Log hiện tại

- **Đăng nhập**: Khi có exception trong **handleLogin**, hệ thống chỉ gọi **e.printStackTrace()** ([AuthController](../src/main/java/com/pharmaledger/controllers/AuthController.java) dòng 68). Stack trace in ra stdout/stderr của server (console), không ghi file log, không có log level, không có cấu trúc (vd: thời gian, user, IP).  
- **Đăng xuất**: Không có log nào.  
- **RoleFilter**: Không log khi redirect (chưa đăng nhập hoặc role Auditor).

### Giải thích ngắn gọn

- **EncodingFilter** chạy trước mọi request → đảm bảo UTF-8 cho form và response (tiếng Việt, ký tự đặc biệt).  
- **RoleFilter** cho phép truy cập AuthController và login.jsp không cần session; các URL khác bắt buộc session và `USER_ROLE`, nếu thiếu thì redirect về AuthController.  
- **Mật khẩu**: chỉ lưu và so sánh bản băm SHA-256 (PasswordUtils.hash); không lưu plain text.  
- **Session**: sau khi đăng nhập thành công, thông tin user và role lưu trong session; timeout 30 phút (trong code AuthController, web.xml cũng có thể cấu hình session timeout).  
- **Đăng xuất**: invalidate session khiến mọi request tiếp theo bị RoleFilter redirect về login.
