# Luồng hoạt động riêng lẻ – PharmaLedger

Folder này chứa từng luồng hoạt động dưới dạng file riêng để tham chiếu hoặc mở rộng chi tiết.

| # | File | Mô tả |
|---|------|--------|
| 1 | [01-luong-xu-ly-request.md](01-luong-xu-ly-request.md) | Luồng xử lý request chung (Filter → Controller → DAO → View) |
| 2 | [02-dang-nhap-dang-xuat.md](02-dang-nhap-dang-xuat.md) | Đăng nhập / đăng xuất (chi tiết: lỗi, log, giải thích) |
| 3 | [03-du-lieu-goc.md](03-du-lieu-goc.md) | Dữ liệu gốc (User, Thuốc, NCC, Lô, Vị trí kho) |
| 3a | [03-user.md](03-user.md) | User (chi tiết: CRUD, lỗi, log, các luồng liên quan) |
| 3b | [03-drug.md](03-drug.md) | Drug (chi tiết: CRUD, lỗi, log, các luồng liên quan) |
| 3c | [03-supplier.md](03-supplier.md) | Supplier / Nhà cung cấp (chi tiết) |
| 3d | [03-batch.md](03-batch.md) | Batch / Lô (chi tiết) |
| 3e | [03-location.md](03-location.md) | Location / Vị trí kho (chi tiết) |
| 4 | [04-ton-kho.md](04-ton-kho.md) | Tồn kho (chi tiết: Dashboard, Search, NearExpiry, LowStock, lỗi, log, luồng liên quan) |
| 5 | [05-nhap-kho.md](05-nhap-kho.md) | Nhập kho (chi tiết: List, Create, Approve, Cancel, lỗi, log, luồng liên quan) |
| 6 | [06-xuat-kho.md](06-xuat-kho.md) | Xuất kho (chi tiết: List, Create, Approve, Cancel, FIFO, lỗi, log, luồng liên quan) |
| 7 | [07-so-cai.md](07-so-cai.md) | Sổ cái (chi tiết: List, Detail, Search, read-only, lỗi, log, luồng liên quan) |
| 8 | [08-canh-bao.md](08-canh-bao.md) | Cảnh báo (chi tiết: Rules + Events, Acknowledge, Resolve, lỗi, log, luồng liên quan) |
| 9 | [09-case.md](09-case.md) | Case (chi tiết: List, Create, Assign, Close, lỗi, log, luồng liên quan) |
| 10 | [10-du-bao.md](10-du-bao.md) | Dự báo (chi tiết: Dashboard, Detail, ReorderSuggest/Explain, GenerateForecast, Gemini, luồng liên quan) |
| 11 | [11-bao-cao.md](11-bao-cao.md) | Báo cáo (chi tiết: Stockout, ExpiryWaste, ForecastQuality, AlertQuality, OpsLatency, Gemini, luồng liên quan) |
| 12 | [12-phan-quyen-auditor.md](12-phan-quyen-auditor.md) | Phân quyền Auditor (chi tiết: RoleFilter, AU chặn URI, luồng liên quan) |
| 13 | [13-diem-truy-cap.md](13-diem-truy-cap.md) | Điểm truy cập và Front controller (chi tiết: index, MainController, 404, session) |

Tài liệu tổng hợp: [../LUONG_HOAT_DONG.md](../LUONG_HOAT_DONG.md)
