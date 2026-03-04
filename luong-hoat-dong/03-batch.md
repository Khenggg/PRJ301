# 03 – Luồng dữ liệu Batch / Lô (chi tiết)

- **List**: GET **BatchController?action=List** → **BatchDAO.findAllNonExpired()** (mặc định) hoặc **findAllExpired()** (expiredOnly=1) → JSP catalog/batchList.jsp.
- **Detail**: GET **BatchController?action=Detail&batchId=...** → **BatchDAO.findById** + **InventoryDAO.findByBatchId** + drugList, locationList → JSP batchForm (xem chi tiết + tồn theo vị trí).
- **Create**: GET Create → redirect **InboundController?action=Create**. POST Create (form Batch hoặc returnUrl từ Inbound) → **BatchDAO.insert** → redirect List hoặc returnUrl.
- **Update**: GET Update (batchId) → findById + findByBatchId + drugList, locationList → form; POST Update → **BatchDAO.update** + cập nhật **InventoryDAO.updateBalance** (balanceId, locationId, quantity) từ mảng tham số → redirect List.
- **Delete**: Không có action Delete trong BatchController; lô không xóa (có thể ẩn qua logic khác tùy nghiệp vụ).

---

## Chi tiết luồng Batch (lỗi, log, giải thích)

### Luồng Batch CRUD – từng bước

```mermaid
flowchart TB
  subgraph request [Request]
    A[BatchController GET/POST]
  end
  subgraph actions [Actions]
    B[List: showList expiredOnly]
    C[Detail: showDetail]
    D[Create GET: redirect Inbound]
    E[Create POST: createBatch]
    F[Update: showEditForm then updateBatch + updateBalance]
  end
  subgraph dao [DAO]
    G[BatchDAO findAllNonExpired/findAllExpired/findById/insert/update]
    H[InventoryDAO findByBatchId/updateBalance]
    I[DrugDAO findAll]
    J[LocationDAO findAll]
  end
  subgraph outcome [Kết quả]
    K[forward batchList / batchForm]
    L[redirect List hoặc returnUrl]
    M[Exception: printStackTrace + ERROR_MESSAGE]
  end
  A --> B --> G
  A --> C --> G
  C --> H
  C --> I
  C --> J
  A --> D --> L
  A --> E --> G
  A --> F --> G
  G --> K
  G --> L
  F --> H
  B --> M
  F --> M
```

1. **List**: GET `/BatchController?action=List` hoặc `?action=List&expiredOnly=1` → **showList**: nếu expiredOnly=1 → **BatchDAO.findAllExpired()**; không → **findAllNonExpired()** (expiryDate >= GETDATE). Set ATTR_LIST + "expiredOnly", forward [catalog/batchList.jsp](../src/main/webapp/catalog/batchList.jsp).
2. **Detail**: GET `/BatchController?action=Detail&batchId=...` → **showDetail**: **BatchDAO.findById(batchId)**, **InventoryDAO.findByBatchId(batchId)** (số lượng theo từng location), **DrugDAO.findAll()**, **LocationDAO.findAll()** → forward batchForm (dùng chung với Edit).
3. **Create (GET)**: GET `/BatchController?action=Create` → **redirect** `/InboundController?action=Create`.
4. **Create (POST)**: POST action=Create + drugId, batchNumber, manufactureDate, expiryDate, initialQuantity, unitPrice (+ returnUrl) → **buildFromRequest** → **BatchDAO.insert(b)**. currentQuantity = initialQuantity khi insert. Redirect returnUrl nếu hợp lệ, không thì List.
5. **Update (form)**: GET `/BatchController?action=Update&batchId=...` → **showEditForm**: giống Detail (findById, findByBatchId, drugList, locationList) → forward batchForm.
6. **Update (submit)**: POST action=Update + batchId + thông tin lô + mảng balanceId, balanceLocationId, balanceQuantity → **BatchDAO.update(b)**; sau đó vòng lặp **InventoryDAO.updateBalance(balanceId, locationId, quantity)** cho từng dòng tồn. Redirect List.

### Các trường hợp lỗi / đặc điểm

| Tình huống | Xử lý trong code | Ghi chú |
|------------|------------------|--------|
| Exception trong doGet | catch → e.printStackTrace(); ATTR_ERROR; forward PAGE_BATCH_LIST | |
| Exception trong doPost | catch → e.printStackTrace(); ATTR_ERROR; forward PAGE_BATCH_FORM | |
| batchId không hợp lệ | NumberFormatException → catch chung | |
| manufactureDate/expiryDate parse | SimpleDateFormat.parse; lỗi format → Exception | |
| Update balance: balanceId/locationId/quantity lỗi | NumberFormatException ignored trong vòng lặp | Chỉ cập nhật dòng hợp lệ |
| Không có Delete | Batch không có soft delete trong controller | Lô tồn tại lịch sử; có thể chỉ ẩn hoặc không dùng |

### Log hiện tại

- **BatchController**: Exception → **e.printStackTrace()** (doGet dòng 52, doPost dòng 77). **BatchDAO**, **InventoryDAO**: không log.

### Giải thích ngắn gọn

- **Phân quyền**: Role **Auditor (AU)** bị RoleFilter chặn BatchController → redirect Dashboard.
- **Create qua Inbound**: Lô mới thường được tạo trong đơn nhập (**BatchDAO.insertReturningId** trong transaction Inbound); GET Create từ Batch redirect sang Inbound.
- **Update kèm tồn**: Form sửa lô cho phép sửa cả số lượng theo từng vị trí kho (InventoryBalances) qua **updateBalance**.
- **List theo hạn**: List mặc định chỉ lô chưa hết hạn; expiredOnly=1 chỉ lô đã hết hạn.

---

## Các luồng liên quan tới Batch

| Luồng | Liên quan tới Batch | File / thành phần |
|-------|----------------------|--------------------|
| **Thuốc (Drug)** | Mỗi lô thuộc một drugId; BatchDAO JOIN Drugs | [03-drug](03-drug.md), [BatchDAO](../src/main/java/com/pharmaledger/dao/BatchDAO.java) |
| **Nhập kho (Inbound)** | Dòng đơn nhập tạo lô (insertReturningId); InboundLines/Batches; cập nhật InventoryBalances theo batchId + locationId | [InboundController](../src/main/java/com/pharmaledger/controllers/InboundController.java), [05-nhap-kho](05-nhap-kho.md) |
| **Xuất kho (Outbound)** | Dòng xuất theo batchId + locationId; OutboundLines; kiểm tra FIFO (hasOlderBatchWithStock); BatchDAO.updateQuantity khi Approve | [OutboundDAO](../src/main/java/com/pharmaledger/dao/OutboundDAO.java), [06-xuat-kho](06-xuat-kho.md) |
| **Tồn kho (Inventory)** | InventoryBalances (batchId, locationId, quantity); findByBatchId; Dashboard/LowStock/NearExpiry dùng Batch; findNearExpiry(days) | [InventoryDAO](../src/main/java/com/pharmaledger/dao/InventoryDAO.java), [04-ton-kho](04-ton-kho.md) |
| **Sổ cái (Ledger)** | StockLedger.batchId; mỗi bút toán gắn batch | [LedgerDAO](../src/main/java/com/pharmaledger/dao/LedgerDAO.java), [07-so-cai](07-so-cai.md) |
| **Cảnh báo (Alert)** | AlertEvents có batchId (gần hết hạn, v.v.); AlertDAO JOIN Batches | [AlertDAO](../src/main/java/com/pharmaledger/dao/AlertDAO.java), [08-canh-bao](08-canh-bao.md) |
| **Dự báo (Forecast)** | ReorderSuggest/Report dùng tồn theo batch/drug | [ForecastDAO](../src/main/java/com/pharmaledger/dao/ForecastDAO.java), [10-du-bao](10-du-bao.md) |
| **Vị trí kho (Location)** | Tồn lô theo locationId (InventoryBalances); form Batch hiển thị/sửa balance theo location | [LocationDAO](../src/main/java/com/pharmaledger/dao/LocationDAO.java), [03-location](03-location.md) |
