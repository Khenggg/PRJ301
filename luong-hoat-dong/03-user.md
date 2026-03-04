# 03 – Luồng dữ liệu User (chi tiết)

- **List**: GET **UserController?action=List** → **UserDAO.findAll()** → JSP admin/userList.jsp.
- **Create**: Form Create → POST **UserController** (action=Create) → **UserDAO.insert** (mật khẩu băm SHA-256) → redirect List + success.
- **Update**: GET Update (userId) → **UserDAO.findById** → form; POST Update → **UserDAO.update** (không đổi password trong form hiện tại) → redirect List.
- **Delete**: POST **UserController** (action=Delete, userId) → **UserDAO.deactivate** (soft delete) → redirect List.

---

## Chi tiết luồng User (lỗi, log, giải thích)

Phần này mô tả sâu luồng quản lý User: thứ tự xử lý, xử lý lỗi, log và liệt kê các luồng khác trong hệ thống có liên quan tới User.

### Luồng User CRUD – từng bước

```mermaid
flowchart TB
  subgraph request [Request]
    A[UserController GET/POST]
  end
  subgraph actions [Actions]
    B[List: showList]
    C[Create: form then createUser]
    D[Update: showEditForm then updateUser]
    E[Delete: deleteUser]
  end
  subgraph dao [UserDAO]
    F[findAll / findById]
    G[insert: PasswordUtils.hash]
    H[update: fullname email phone roleId]
    I[deactivate: isActive=0]
  end
  subgraph outcome [Kết quả]
    J[forward userList.jsp hoặc redirect List]
    K[Exception: printStackTrace + ERROR_MESSAGE]
  end
  A --> B --> F
  A --> C --> G
  A --> D --> H
  A --> E --> I
  F --> J
  G --> J
  H --> J
  I --> J
  B --> K
  C --> K
  D --> K
```

1. **List**  
   GET `/UserController` (action mặc định List) → **UserController.doGet** → **showList**: **UserDAO.findAll()** (SELECT * FROM Users ORDER BY userId), set **ATTR_LIST**, forward [admin/userList.jsp](../src/main/webapp/admin/userList.jsp).

2. **Create (form)**  
   GET `/UserController?action=Create` → forward thẳng **PAGE_USER_LIST** (form tạo mới trên cùng trang list).

3. **Create (submit)**  
   POST `action=Create` + username, password, fullname, email, phone, roleId → **createUser**: **buildFromRequest** → **UserDAO.insert(u)**. Trong DAO: password được băm **PasswordUtils.hash** rồi lưu; INSERT với isActive=1. Redirect `/UserController?action=List&SUCCESS_MESSAGE=Tạo người dùng thành công`.

4. **Update (form)**  
   GET `/UserController?action=Update&userId=...` → **showEditForm**: **UserDAO.findById(userId)** → set **ATTR_ITEM** → forward userList.jsp (form sửa).

5. **Update (submit)**  
   POST `action=Update&userId=...` + fullname, email, phone, roleId (username/password có thể không đổi trong form) → **UserDAO.update(u)**: chỉ cập nhật fullname, email, phone, roleId, updatedAt. **Không** cập nhật password (UserController.buildFromRequest có password nhưng UserDAO.update không dùng).

6. **Delete**  
   POST `action=Delete&userId=...` → **deleteUser**: **UserDAO.deactivate(userId)** (UPDATE Users SET isActive=0). Redirect List + SUCCESS_MESSAGE.

### Các trường hợp lỗi / đặc điểm

| Tình huống | Xử lý trong code | Ghi chú |
|------------|-------------------|--------|
| Exception trong doGet/doPost (DB, parse userId) | catch → e.printStackTrace(); set ATTR_ERROR = "Lỗi: " + e.getMessage(); forward PAGE_USER_LIST | Cùng một trang list, hiển thị lỗi |
| userId không hợp lệ (Update/Delete) | NumberFormatException → catch chung | Thông báo "Lỗi: ..." |
| Trùng username (Create) | Không kiểm tra trong code; DB unique → SQLException | Lỗi hiển thị qua catch |
| Password rỗng (Create) | Vẫn insert; hash("") lưu vào DB | User có thể không đăng nhập được nếu để trống |
| Update không đổi mật khẩu | UserDAO.update không có cột password | Đổi mật khẩu cần chức năng riêng (updatePassword) |

### Log hiện tại

- **UserController**: Khi có exception trong doGet hoặc doPost, chỉ gọi **e.printStackTrace()** (dòng 43, 71). Stack trace ra console; không ghi file, không log level, không cấu trúc.
- **UserDAO**: Không có log.

### Giải thích ngắn gọn

- **Phân quyền**: Role **Auditor (AU)** bị [RoleFilter](../src/main/java/com/pharmaledger/filters/RoleFilter.java) chặn truy cập UserController → redirect Dashboard. Chỉ AD/PH quản lý User.
- **Mật khẩu**: Create dùng **PasswordUtils.hash** (SHA-256); Update hiện không đổi password. **UserDAO.updatePassword(userId, newPassword)** tồn tại nhưng không được gọi từ UserController.
- **Xóa**: Soft delete (**deactivate**): isActive=0. **UserDAO.findByUsername** và **findByUsernameAndPassword** chỉ lấy isActive=1 nên user bị vô hiệu hóa không đăng nhập được.
- **Session**: User đăng nhập lưu trong session (LOGIN_USER, USER_ROLE); UserController không đọc session để giới hạn thao tác (chỉ RoleFilter chặn AU).

---

## Các luồng liên quan tới User

Các luồng khác trong hệ thống có sử dụng hoặc phụ thuộc vào User (bảng Users, userId, session user):

| Luồng | Liên quan tới User | File / thành phần |
|-------|--------------------|--------------------|
| **Đăng nhập / Đăng xuất** | UserDAO.findByUsernameAndPassword; session set LOGIN_USER, USER_ROLE | [AuthController](../src/main/java/com/pharmaledger/controllers/AuthController.java), [02-dang-nhap-dang-xuat.md](02-dang-nhap-dang-xuat.md) |
| **Phân quyền** | RoleFilter đọc session USER_ROLE; chặn AU truy cập UserController | [RoleFilter](../src/main/java/com/pharmaledger/filters/RoleFilter.java), [12-phan-quyen-auditor.md](12-phan-quyen-auditor.md) |
| **Nhập kho (Inbound)** | createdBy (user tạo đơn); approvedBy (user duyệt); Ledger ghi userId | InboundController (loginUser.getUserId()), InboundDAO (createdBy, approvedBy), LedgerDAO (userId) |
| **Xuất kho (Outbound)** | createdBy, approvedBy; Ledger userId | OutboundController, OutboundDAO, LedgerDAO |
| **Sổ cái (Ledger)** | Mỗi bút toán có userId (người thực hiện) | [LedgerDAO](../src/main/java/com/pharmaledger/dao/LedgerDAO.java), StockLedgerDTO.userId |
| **Cảnh báo (Alert)** | acknowledgedBy (user xác nhận cảnh báo) | AlertController (loginUser.getUserId()), AlertDAO.acknowledge(eventId, userId) |
| **Case (ticket)** | assigneeId (user được giao); closedBy (user đóng case) | CaseController (Assign, Close), CaseDAO (assign, close), UserDAO dùng trong form gán (danh sách user) |
| **Session / Request chung** | Mọi request sau login có session LOGIN_USER (UserDTO), USER_ROLE | Constants.SESSION_USER, SESSION_ROLE |

Tóm tắt:

- **Auth**: đọc Users để xác thực, ghi session.
- **RoleFilter**: dùng role trong session để chặn AU khỏi User (và một số controller khác).
- **Inbound/Outbound**: đơn có createdBy, approvedBy; sổ cái có userId.
- **Ledger**: bút toán có userId.
- **Alert**: sự kiện có acknowledgedBy.
- **Case**: case có assigneeId, closedBy; form Assign dùng UserDAO (hoặc list user) để chọn người xử lý.
