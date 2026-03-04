# 03 – Luồng dữ liệu Drug (chi tiết)

- **List**: GET **DrugController?action=List** → **DrugDAO.findAll()** (isActive=1) → JSP catalog/drugList.jsp.
- **Search**: GET **DrugController?action=Search&keyword=...** → **DrugDAO.search(keyword)** (drugName, drugCode, activeIngredient LIKE) → drugList.jsp.
- **Detail**: GET **DrugController?action=Detail&drugId=...** → **DrugDAO.findById** + **InventoryDAO.sumQuantityInStockByDrugId** → JSP catalog/drugDetail.jsp.
- **Create**: Action Create (GET/POST) → **redirect InboundController?action=Create** (tạo thuốc mới trong ngữ cảnh đơn nhập).
- **Update**: GET Update (drugId) → **DrugDAO.findById** → form; POST Update → **DrugDAO.update** → redirect List.
- **Delete**: POST **DrugController** (action=Delete, drugId) → **DrugDAO.delete** (soft: isActive=0) → redirect List.

---

## Chi tiết luồng Drug (lỗi, log, giải thích)

Phần này mô tả sâu luồng quản lý Drug: thứ tự xử lý, xử lý lỗi, log và liệt kê các luồng khác trong hệ thống có liên quan tới Drug.

### Luồng Drug CRUD – từng bước

```mermaid
flowchart TB
  subgraph request [Request]
    A[DrugController GET/POST]
  end
  subgraph actions [Actions]
    B[List: showList]
    C[Search: showSearch]
    D[Detail: showDetail + InventoryDAO sum]
    E[Create: redirect Inbound]
    F[Update: showEditForm then updateDrug]
    G[Delete: deleteDrug]
  end
  subgraph dao [DrugDAO]
    H[findAll / search / findById]
    I[update: full fields]
    J[delete: isActive=0]
  end
  subgraph outcome [Kết quả]
    K[forward drugList / drugDetail / drugForm]
    L[redirect InboundController hoặc DrugController List]
    M[Exception: printStackTrace + ERROR_MESSAGE]
  end
  A --> B --> H
  A --> C --> H
  A --> D --> H
  A --> E --> L
  A --> F --> I
  A --> G --> J
  H --> K
  I --> L
  J --> L
  B --> M
  F --> M
  G --> M
```

1. **List**  
   GET `/DrugController` (action mặc định List) → **showList**: **DrugDAO.findAll()** (SELECT * FROM Drugs WHERE isActive=1 ORDER BY drugName), set **ATTR_LIST**, forward [catalog/drugList.jsp](../src/main/webapp/catalog/drugList.jsp).

2. **Search**  
   GET `/DrugController?action=Search&keyword=...` → **showSearch**: nếu keyword có → **DrugDAO.search(keyword)** (LIKE drugName, drugCode, activeIngredient); không thì findAll. Set ATTR_LIST + "keyword", forward drugList.jsp.

3. **Detail**  
   GET `/DrugController?action=Detail&drugId=...` → **showDetail**: **DrugDAO.findById(drugId)** + **InventoryDAO.sumQuantityInStockByDrugId(drugId)** (tổng tồn theo thuốc, loại trừ hết hạn). Set ATTR_ITEM + "totalStockInDate", forward [catalog/drugDetail.jsp](../src/main/webapp/catalog/drugDetail.jsp).

4. **Create**  
   GET hoặc POST `/DrugController?action=Create` → **redirect** `/InboundController?action=Create`. Thuốc mới được tạo trong luồng **Inbound** khi thêm dòng đơn nhập: nếu chọn "thuốc mới" thì **DrugDAO.insertReturningId** (trong transaction Inbound) rồi gắn drugId vào Batch/InboundLine.

5. **Update (form)**  
   GET `/DrugController?action=Update&drugId=...` → **showEditForm**: **DrugDAO.findById(drugId)** → set **ATTR_ITEM** → forward [catalog/drugForm.jsp](../src/main/webapp/catalog/drugForm.jsp).

6. **Update (submit)**  
   POST `action=Update&drugId=...` + drugCode, drugName, activeIngredient, dosageForm, strength, unit, minStock, description → **buildFromRequest** → **DrugDAO.update(d)**. Redirect `/DrugController?action=List`.

7. **Delete**  
   POST `action=Delete&drugId=...` → **deleteDrug**: **DrugDAO.delete(drugId)** (UPDATE Drugs SET isActive=0). Redirect List.

### Các trường hợp lỗi / đặc điểm

| Tình huống | Xử lý trong code | Ghi chú |
|------------|-------------------|--------|
| Exception trong doGet (DB, parse drugId) | catch → e.printStackTrace(); ATTR_ERROR; forward PAGE_DRUG_LIST | Trang list hiển thị lỗi |
| Exception trong doPost (Update/Delete) | catch → e.printStackTrace(); ATTR_ERROR; forward PAGE_DRUG_FORM | Form hiển thị lỗi |
| drugId không hợp lệ (Detail, Update, Delete) | NumberFormatException → catch chung | "Lỗi: ..." |
| Trùng drugCode (Update) | Không kiểm tra trong code; DB unique → SQLException | Lỗi qua catch |
| minStock rỗng (buildFromRequest) | set 0 nếu null/empty | Integer.parseInt có thể ném Exception nếu giá trị lạ |
| Create thuốc | Không có form Create trong DrugController; chuyển sang Inbound | Tạo thuốc khi nhập đơn (InboundController + DrugDAO.insertReturningId) |

### Log hiện tại

- **DrugController**: Khi có exception trong doGet (dòng 51) hoặc doPost (dòng 79), chỉ gọi **e.printStackTrace()**. Stack trace ra console; không ghi file, không log level.
- **DrugDAO**: Không có log.

### Giải thích ngắn gọn

- **Phân quyền**: Role **Auditor (AU)** bị [RoleFilter](../src/main/java/com/pharmaledger/filters/RoleFilter.java) chặn truy cập DrugController → redirect Dashboard.
- **Soft delete**: **DrugDAO.delete** chỉ set isActive=0. **findAll** và **search** chỉ lấy isActive=1; **findById** vẫn trả về thuốc đã ẩn (theo drugId).
- **Create qua Inbound**: Thuốc mới được tạo trong đơn nhập ([InboundController](../src/main/java/com/pharmaledger/controllers/InboundController.java): dòng đơn có thể là thuốc có sẵn (drugId) hoặc thuốc draft → **DrugDAO.insertReturningId** trong transaction rồi gắn vào Batch.
- **Detail + tồn**: Trang chi tiết thuốc hiển thị thêm **totalStockInDate** (InventoryDAO.sumQuantityInStockByDrugId) – tổng số lượng còn hạn.

---

## Các luồng liên quan tới Drug

Các luồng khác trong hệ thống có sử dụng hoặc phụ thuộc vào Drug (bảng Drugs, drugId):

| Luồng | Liên quan tới Drug | File / thành phần |
|-------|--------------------|--------------------|
| **Lô (Batch)** | Mỗi lô thuộc một thuốc (drugId); BatchDAO JOIN Drugs; BatchController form chọn drugId | [BatchDAO](../src/main/java/com/pharmaledger/dao/BatchDAO.java), [BatchController](../src/main/java/com/pharmaledger/controllers/BatchController.java), [05-nhap-kho](05-nhap-kho.md) |
| **Nhập kho (Inbound)** | Dòng đơn nhập gắn thuốc (có sẵn hoặc tạo mới DrugDAO.insertReturningId); Batch.drugId; Ledger ghi drugId | InboundController, InboundDAO, DrugDAO.insertReturningId, [05-nhap-kho](05-nhap-kho.md) |
| **Xuất kho (Outbound)** | Dòng xuất theo lô → batch.drugId; kiểm tra FIFO hasOlderBatchWithStock(drugId); Ledger drugId | OutboundController, OutboundDAO, InventoryDAO.hasOlderBatchWithStock, [06-xuat-kho](06-xuat-kho.md) |
| **Tồn kho (Inventory)** | Balance theo batch → batch.drugId; Dashboard/ LowStock/ NearExpiry đều JOIN Drugs; sumQuantityInStockByDrugId | [InventoryDAO](../src/main/java/com/pharmaledger/dao/InventoryDAO.java), [04-ton-kho](04-ton-kho.md) |
| **Sổ cái (Ledger)** | Mỗi bút toán có drugId; LedgerDAO JOIN Drugs; Search theo drugId | [LedgerDAO](../src/main/java/com/pharmaledger/dao/LedgerDAO.java), LedgerController (drugId param), [07-so-cai](07-so-cai.md) |
| **Cảnh báo (Alert)** | AlertEvents có drugId (tùy rule); AlertRules có thể theo drugId; AlertDAO JOIN Drugs | [AlertDAO](../src/main/java/com/pharmaledger/dao/AlertDAO.java), AlertEventDTO.drugId, AlertRuleDTO.drugId, [08-canh-bao](08-canh-bao.md) |
| **Dự báo (Forecast)** | ForecastSeries.drugId; ReorderSuggest/Detail theo drugId; ForecastDAO JOIN Drugs; getOutboundDailyByDrug(drugId) | [ForecastDAO](../src/main/java/com/pharmaledger/dao/ForecastDAO.java), ForecastController (drugId param), [10-du-bao](10-du-bao.md) |
| **Báo cáo (Report)** | Stockout/Expiry theo drugId; ForecastQuality JOIN Drugs; ReportDAO theo từng thuốc | [ReportDAO](../src/main/java/com/pharmaledger/dao/ReportDAO.java), [11-bao-cao](11-bao-cao.md) |

Tóm tắt:

- **Batch**: thuộc một Drug; form Batch chọn drugId.
- **Inbound**: dòng đơn gắn thuốc (có sẵn hoặc tạo mới); tạo thuốc mới qua DrugDAO.insertReturningId trong transaction nhập.
- **Outbound**: xuất theo lô → drugId; kiểm tra FIFO theo drugId + expiry.
- **Inventory**: tồn theo batch/drug; sumQuantityInStockByDrugId; LowStock/NearExpiry theo thuốc.
- **Ledger**: mỗi giao dịch có drugId; tìm theo drugId.
- **Alert**: sự kiện/rule có thể gắn drugId.
- **Forecast**: chuỗi dự báo theo drugId; reorder suggest theo thuốc.
- **Report**: báo cáo stockout/expiry/forecast theo drug.
