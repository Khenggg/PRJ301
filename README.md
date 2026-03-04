# PharmaLedger

Hệ thống quản lý tồn kho dược phẩm, sổ cái giao dịch, cảnh báo tự động và gợi ý nhập hàng bằng AI. Ứng dụng web Java EE theo mô hình MVC, kết nối SQL Server.

---

## Công nghệ sử dụng

| Thành phần   | Công nghệ |
|-------------|-----------|
| Ngôn ngữ    | Java 8    |
| Build       | Maven (packaging: `war`) |
| Server      | Apache Tomcat 7+ (port 8080) |
| Web         | Servlet 3.1, JSP, JSTL 1.2 |
| Cơ sở dữ liệu | Microsoft SQL Server (JDBC `mssql-jdbc` 9.4.1.jre8) |
| AI / Báo cáo | Google Gemini API (REST, Gson), Chart.js (phía client) |

---

## Kiến trúc (MVC)

- **Controller:** Mỗi chức năng có servlet riêng, đăng ký trong `web.xml` (ví dụ `/DrugController`, `/InboundController`, `/ForecastController`). Request vào theo `?action=...`, controller gọi DAO, set attribute, forward sang JSP.
- **View:** JSP trong `src/main/webapp/` (common header/footer, từng module: auth, catalog, order, ai, report, alert...), dùng JSTL và EL.
- **Model:** DAO (truy xuất DB qua `DBUtils`) + DTO (đối tượng truyền dữ liệu).

---

## Tính năng chính

- **Đăng nhập / phân quyền:** Session, timeout 30 phút; vai trò: Admin (AD), Dược sĩ (PH), Kiểm toán (AU). Filter theo role (ví dụ kiểm toán bị giới hạn một số module).
- **Danh mục:** Thuốc (Drugs), Nhà cung cấp (Suppliers), Lô (Batches: ngày sản xuất/hết hạn), Vị trí kho (Locations).
- **Tồn kho:** Dashboard tồn, tìm theo thuốc/lô/vị trí, tồn cận hạn, tồn dưới mức tối thiểu; số dư theo lô và vị trí.
- **Phiếu nhập / xuất:**  
  - **Nhập:** Tạo phiếu, duyệt, nhận kho; hỗ trợ tạo nhanh thuốc/lô/nhà cung cấp từ phiếu nhập.  
  - **Xuất:** Tạo phiếu, duyệt (kiểm tra FIFO, loại trừ lô hết hạn), hủy phiếu pending.
- **Sổ cái (Stock Ledger):** Lịch sử biến động tồn (INBOUND, OUTBOUND, ADJUSTMENT, TRANSFER, EXPIRED); xem danh sách/chi tiết, lọc theo thuốc hoặc khoảng thời gian.
- **Cảnh báo:** Quy tắc cảnh báo (LOW_STOCK, NEAR_EXPIRY, NO_MOVEMENT, EXPIRED...), sự kiện cảnh báo (OPEN, ACKNOWLEDGED, RESOLVED, CLOSED), trang giải thích cảnh báo.
- **Case (ticket):** Case gắn với cảnh báo: tạo, phân công, đóng.
- **AI / Dự báo:** Gọi API Gemini 2.5 Flash để tạo dự báo nhu cầu từ lịch sử xuất kho; dashboard dự báo, chi tiết chuỗi dự báo (biểu đồ Chart.js).
- **Gợi ý nhập hàng:** Danh sách thuốc dưới mức tối thiểu, số lượng gợi ý nhập, ưu tiên, ước tính chi phí (làm tròn số nguyên); trang “AI Giải thích” theo từng thuốc (tồn hiện tại, tiêu thụ bình quân/ngày, ngày tồn ước tính, thời gian giao hàng, ước tính chi phí).
- **Báo cáo:** Rủi ro hết hàng, hết hạn/lãng phí, chất lượng dự báo, chất lượng cảnh báo, độ trễ vận hành; có thể kèm mô tả/insight do Gemini sinh ra và biểu đồ (Chart.js).
- **Blockchain (hạ tầng):** Bảng `BlockchainAnchors` và DTO tương ứng (referenceType, referenceId, dataHash, txHash, blockNumber, networkName, status) dùng cho neo dữ liệu; chưa có controller/DAO nghiệp vụ.

---

## Cấu trúc thư mục

```
PharmaLedger/
├── pom.xml
├── pharmaledger_schema.sql      # DDL (bảng, khóa, ...)
├── pharmaledger_testdata.sql    # Dữ liệu mẫu
├── migration_rollback_receiving_location.sql   # (tùy chọn)
│
└── src/main/
    ├── java/com/pharmaledger/
    │   ├── controllers/         # Auth, User, Drug, Supplier, Batch, Location,
    │   │                        # Inventory, Inbound, Outbound, Ledger,
    │   │                        # Alert, Case, Forecast, Report, Main
    │   ├── dao/                 # UserDAO, DrugDAO, ... LedgerDAO, ForecastDAO, ReportDAO
    │   ├── dto/                 # UserDTO, DrugDTO, ... ForecastSeriesDTO, BlockchainAnchorDTO
    │   ├── filters/             # EncodingFilter (UTF-8), RoleFilter
    │   ├── service/             # GeminiService (gọi Gemini API)
    │   └── utils/               # DBUtils, Constants, PasswordUtils
    │
    └── webapp/
        ├── index.jsp            # Welcome → chuyển hướng đăng nhập
        ├── WEB-INF/
        │   └── web.xml          # Filter, servlet mapping, context-param (geminiApiKey), session timeout
        ├── common/              # header.jsp, footer.jsp
        ├── assets/              # CSS, tài nguyên tĩnh
        ├── auth/                # login, logout
        ├── catalog/              # Thuốc, nhà cung cấp, lô, vị trí
        ├── order/               # Phiếu nhập, phiếu xuất
        ├── inventory/           # Tồn kho, tồn cận hạn, tồn thấp
        ├── ledger/               # Sổ cái
        ├── alert/               # Quy tắc cảnh báo, sự kiện, case
        ├── ai/                  # Dự báo, gợi ý nhập hàng, giải thích AI
        └── report/              # Các trang báo cáo
```

---

## Cài đặt và chạy

### Yêu cầu

- JDK 8
- Maven 3.x
- SQL Server (hoặc Azure SQL): đã tạo database, có user/password

### 1. Cơ sở dữ liệu

1. Tạo database (ví dụ tên `PharmaLedger`).
2. Chạy lần lượt:
   - `pharmaledger_schema.sql` (tạo bảng, khóa ngoại, ...)
   - `pharmaledger_testdata.sql` (dữ liệu mẫu)
3. (Tùy chọn) Nếu cần rollback thay đổi vị trí nhận hàng: `migration_rollback_receiving_location.sql`

### 2. Cấu hình kết nối DB

Sửa trong `src/main/java/com/pharmaledger/utils/DBUtils.java`:

- `SERVER`, `PORT`, `DB_NAME`, `USER_NAME`, `PASSWORD` cho đúng SQL Server của bạn.

**Lưu ý bảo mật:** Không commit mật khẩu thật lên repository; nên dùng biến môi trường hoặc file cấu hình ngoài cho môi trường production.

### 3. Cấu hình API Gemini (cho AI / báo cáo)

- Trong `WEB-INF/web.xml` có `<context-param>` `geminiApiKey`.
- Production: nên đọc key từ biến môi trường (ví dụ `GEMINI_API_KEY`) thay vì để trong `web.xml`; `GeminiService` có thể mở rộng để ưu tiên env.

### 4. Build và chạy

```bash
# Build
mvn clean package

# Tạo file: target/PharmaLedger-1.0-SNAPSHOT.war
# Deploy file WAR này lên Tomcat, hoặc chạy bằng plugin:

# Chạy bằng Tomcat 7 (Maven)
mvn tomcat7:run
```

- Ứng dụng chạy tại: **http://localhost:8080/**  
- Tài khoản mặc định (sau khi chạy testdata): thường `admin` / `admin123` (kiểm tra trong `pharmaledger_testdata.sql`).

---

## Luồng request ví dụ

Ví dụ: **Xem danh sách gợi ý nhập hàng**

1. Browser: `GET /ForecastController?action=ReorderSuggest`
2. `ForecastController`: nhận `action=ReorderSuggest`, gọi `ForecastDAO.getReorderSuggestions()`, tính `needIn7Days` và `totalEstimatedCost`, set attribute, forward sang `ai/reorderSuggest.jsp`.
3. `reorderSuggest.jsp`: hiển thị bảng gợi ý và các thẻ thống kê (số mặt hàng cần nhập, cần nhập trong 7 ngày, ước tính chi phí).

Ví dụ: **Tạo dự báo bằng AI**

1. User chọn thuốc và số ngày dự báo trên dashboard, gửi `GET /ForecastController?action=GenerateForecast&drugId=...&horizonDays=7`.
2. `ForecastController`: lấy lịch sử xuất theo thuốc từ `LedgerDAO`, gửi prompt + dữ liệu cho `GeminiService.generateText()`, parse JSON kết quả, lưu chuỗi dự báo và điểm dự báo vào DB, redirect sang trang chi tiết dự báo (có biểu đồ).

---

## Mở rộng tính năng (gợi ý)

- **Thêm module mới:** Tạo bảng DB → DTO → DAO → Controller (đăng ký servlet + url-pattern trong `web.xml`) → JSP, thêm link trong `common/header.jsp` (và kiểm tra `RoleFilter` nếu cần phân quyền).
- **AI:** Logic gọi Gemini nằm trong `GeminiService` và các controller (ForecastController, ReportController); có thể thêm model khác hoặc tham số hóa prompt trong Constants/config.

---

## Bảo mật và vận hành

- **Database:** Nên dùng tài khoản DB có quyền tối thiểu cần thiết; mật khẩu không nên để trong code khi đưa lên production.
- **Gemini API key:** Không nên để key thật trong `web.xml` khi public repo; dùng biến môi trường hoặc secret store.
- **Session:** Timeout 30 phút cấu hình trong `web.xml`; có thể điều chỉnh theo chính sách.

---

## Giấy phép / Liên hệ

Dự án môn học / đồ án PRJ301. Chi tiết giấy phép và liên hệ tùy theo quy định của trường hoặc nhóm phát triển.
