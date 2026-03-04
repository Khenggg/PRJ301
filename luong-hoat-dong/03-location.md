# 03 – Luồng dữ liệu Location / Vị trí kho (chi tiết)

- **List**: GET **LocationController?action=List** → **LocationDAO.findAll()** (isActive=1) → JSP catalog/locationList.jsp.
- **Create**: GET Create → forward **catalog/locationForm.jsp**. POST Create → **LocationDAO.insert** → redirect List.
- **Update**: GET Update (locationId) → **LocationDAO.findById** → form; POST Update → **LocationDAO.update** → redirect List.
- **Delete**: POST **LocationController** (action=Delete, locationId) → **LocationDAO.delete** (soft: isActive=0) → redirect List.

---

## Chi tiết luồng Location (lỗi, log, giải thích)

### Luồng Location CRUD – từng bước

```mermaid
flowchart TB
  subgraph request [Request]
    A[LocationController GET/POST]
  end
  subgraph actions [Actions]
    B[List: showList]
    C[Create: forward form then createLocation]
    D[Update: showEditForm then updateLocation]
    E[Delete: deleteLocation]
  end
  subgraph dao [LocationDAO]
    F[findAll / findById]
    G[insert]
    H[update]
    I[delete: isActive=0]
  end
  subgraph outcome [Kết quả]
    J[forward locationList / locationForm]
    K[redirect List]
    L[Exception: printStackTrace + ERROR_MESSAGE]
  end
  A --> B --> F
  A --> C --> G
  A --> D --> H
  A --> E --> I
  F --> J
  G --> K
  H --> K
  I --> K
  B --> L
  D --> L
  E --> L
```

1. **List**: GET `/LocationController` (action mặc định List) → **showList**: **LocationDAO.findAll()** (SELECT * FROM InventoryLocations WHERE isActive=1 ORDER BY locationName), set ATTR_LIST, forward [catalog/locationList.jsp](../src/main/webapp/catalog/locationList.jsp).
2. **Create (form)**: GET `/LocationController?action=Create` → forward [catalog/locationForm.jsp](../src/main/webapp/catalog/locationForm.jsp).
3. **Create (submit)**: POST action=Create + locationCode, locationName, locationType, description → **buildFromRequest** → **LocationDAO.insert(loc)**. Redirect List.
4. **Update (form)**: GET `/LocationController?action=Update&locationId=...` → **showEditForm**: **LocationDAO.findById(locationId)** → set ATTR_ITEM → forward locationForm.
5. **Update (submit)**: POST action=Update + locationId + các trường → **LocationDAO.update(loc)**. Redirect List.
6. **Delete**: POST action=Delete&locationId=... → **LocationDAO.delete(locationId)** (UPDATE InventoryLocations SET isActive=0). Redirect List.

### Các trường hợp lỗi / đặc điểm

| Tình huống | Xử lý trong code | Ghi chú |
|------------|------------------|--------|
| Exception trong doGet | catch → e.printStackTrace(); ATTR_ERROR; forward PAGE_LOCATION_LIST | |
| Exception trong doPost | catch → e.printStackTrace(); ATTR_ERROR; forward PAGE_LOCATION_FORM | |
| locationId không hợp lệ | NumberFormatException → catch chung | |
| Trùng locationCode | Không kiểm tra; DB unique → SQLException | |

### Log hiện tại

- **LocationController**: Exception → **e.printStackTrace()** (doGet dòng 43, doPost dòng 69). **LocationDAO**: không log.

### Giải thích ngắn gọn

- **Phân quyền**: Role **Auditor (AU)** bị RoleFilter chặn LocationController → redirect Dashboard.
- **Soft delete**: **LocationDAO.delete** set isActive=0; **findAll** chỉ lấy isActive=1.
- **Bảng InventoryLocations**: locationCode, locationName, locationType, description; không có updatedAt trong update (chỉ trong delete không dùng).

---

## Các luồng liên quan tới Location

| Luồng | Liên quan tới Location | File / thành phần |
|-------|------------------------|--------------------|
| **Tồn kho (Inventory)** | InventoryBalances (batchId, **locationId**, quantity); mọi truy vấn tồn JOIN InventoryLocations; updateBalance(balanceId, locationId, quantity); upsertBalance(batchId, locationId, delta) | [InventoryDAO](../src/main/java/com/pharmaledger/dao/InventoryDAO.java), [04-ton-kho](04-ton-kho.md) |
| **Nhập kho (Inbound)** | Khi Approve: ghi tồn vào batch + **locationId** (mặc định từ balance đầu dòng hoặc 1); Ledger.locationId | [InboundController](../src/main/java/com/pharmaledger/controllers/InboundController.java), [05-nhap-kho](05-nhap-kho.md) |
| **Xuất kho (Outbound)** | OutboundLines có **locationId** (xuất từ lô tại vị trí nào); OutboundDAO JOIN InventoryLocations | [OutboundDAO](../src/main/java/com/pharmaledger/dao/OutboundDAO.java), [06-xuat-kho](06-xuat-kho.md) |
| **Sổ cái (Ledger)** | StockLedger.**locationId**; LedgerDAO JOIN InventoryLocations | [LedgerDAO](../src/main/java/com/pharmaledger/dao/LedgerDAO.java), [07-so-cai](07-so-cai.md) |
| **Lô (Batch)** | Form Batch Detail/Update: hiển thị/sửa tồn theo từng **locationId** (batchBalances); LocationDAO.findAll() cho dropdown | [BatchController](../src/main/java/com/pharmaledger/controllers/BatchController.java), [03-batch](03-batch.md) |

Tóm tắt: **Location** là vị trí vật lý trong kho. Mỗi bản ghi tồn (InventoryBalances) là (batchId, locationId, quantity). Nhập/xuất và sổ cái đều gắn locationId; form Batch quản lý tồn theo từng location.
