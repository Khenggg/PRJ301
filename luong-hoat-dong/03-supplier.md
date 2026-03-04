# 03 – Luồng dữ liệu Supplier / Nhà cung cấp (chi tiết)

- **List**: GET **SupplierController?action=List** → **SupplierDAO.findAll()** (isActive=1) → JSP catalog/supplierList.jsp.
- **Create**: GET Create → redirect **InboundController?action=Create**. POST Create (từ form riêng hoặc từ Inbound với returnUrl) → **SupplierDAO.insert** → redirect List hoặc returnUrl.
- **Update**: GET Update (supplierId) → **SupplierDAO.findById** → form; POST Update → **SupplierDAO.update** → redirect List.
- **Delete**: POST **SupplierController** (action=Delete, supplierId) → **SupplierDAO.delete** (soft: isActive=0) → redirect List.

---

## Chi tiết luồng Supplier (lỗi, log, giải thích)

### Luồng Supplier CRUD – từng bước

```mermaid
flowchart TB
  subgraph request [Request]
    A[SupplierController GET/POST]
  end
  subgraph actions [Actions]
    B[List: showList]
    C[Create GET: redirect Inbound]
    D[Create POST: createSupplier]
    E[Update: showEditForm then updateSupplier]
    F[Delete: deleteSupplier]
  end
  subgraph dao [SupplierDAO]
    G[findAll / findById]
    H[insert]
    I[update]
    J[delete: isActive=0]
  end
  subgraph outcome [Kết quả]
    K[forward supplierList / supplierForm]
    L[redirect List hoặc returnUrl]
    M[Exception: printStackTrace + ERROR_MESSAGE]
  end
  A --> B --> G
  A --> C --> L
  A --> D --> H
  A --> E --> I
  A --> F --> J
  G --> K
  H --> L
  I --> L
  J --> L
  B --> M
  E --> M
  F --> M
```

1. **List**: GET `/SupplierController` (action mặc định List) → **showList**: **SupplierDAO.findAll()** (SELECT * FROM Suppliers WHERE isActive=1), set ATTR_LIST, forward [catalog/supplierList.jsp](../src/main/webapp/catalog/supplierList.jsp).
2. **Create (GET)**: GET `/SupplierController?action=Create` → **redirect** `/InboundController?action=Create` (tạo NCC trong ngữ cảnh đơn nhập).
3. **Create (POST)**: POST với action=Create + supplierCode, supplierName, contactPerson, phone, email, address, taxCode, contractPrice → **createSupplier**: **SupplierDAO.insert(buildFromRequest)**. Nếu có **returnUrl** (hợp lệ, cùng contextPath) → redirect returnUrl; không thì redirect List.
4. **Update (form)**: GET `/SupplierController?action=Update&supplierId=...` → **showEditForm**: **SupplierDAO.findById(supplierId)** → set ATTR_ITEM → forward [catalog/supplierForm.jsp](../src/main/webapp/catalog/supplierForm.jsp).
5. **Update (submit)**: POST action=Update + supplierId + các trường → **SupplierDAO.update(s)**. Redirect List.
6. **Delete**: POST action=Delete&supplierId=... → **SupplierDAO.delete(supplierId)** (UPDATE isActive=0). Redirect List.

### Các trường hợp lỗi / đặc điểm

| Tình huống | Xử lý trong code | Ghi chú |
|------------|------------------|--------|
| Exception trong doGet | catch → e.printStackTrace(); ATTR_ERROR; forward PAGE_SUPPLIER_LIST | |
| Exception trong doPost | catch → e.printStackTrace(); ATTR_ERROR; forward PAGE_SUPPLIER_FORM | |
| supplierId không hợp lệ | NumberFormatException → catch chung | |
| contractPrice rỗng | buildFromRequest: chỉ set khi cp != null && !isEmpty | BigDecimal có thể null |
| Trùng supplierCode | Không kiểm tra; DB unique → SQLException | |

### Log hiện tại

- **SupplierController**: Khi exception trong doGet (dòng 45) hoặc doPost (dòng 71) chỉ gọi **e.printStackTrace()**. **SupplierDAO**: không log.

### Giải thích ngắn gọn

- **Phân quyền**: Role **Auditor (AU)** bị RoleFilter chặn SupplierController → redirect Dashboard.
- **Soft delete**: **SupplierDAO.delete** set isActive=0; **findAll** chỉ lấy isActive=1.
- **Create từ Inbound**: Có thể tạo NCC mới trong đơn nhập (SupplierDAO.insertReturningId trong transaction Inbound); GET Create từ Supplier redirect sang Inbound.
- **returnUrl**: Create/Update không dùng returnUrl; chỉ Create POST hỗ trợ returnUrl để quay lại trang gọi (vd: form Inbound).

---

## Các luồng liên quan tới Supplier

| Luồng | Liên quan tới Supplier | File / thành phần |
|-------|-------------------------|--------------------|
| **Nhập kho (Inbound)** | Đơn nhập gắn supplierId; InboundOrders.supplierId; có thể tạo NCC mới (insertReturningId) trong transaction; updateOrderSupplierId khi tạo NCC từ draft | [InboundDAO](../src/main/java/com/pharmaledger/dao/InboundDAO.java), [InboundController](../src/main/java/com/pharmaledger/controllers/InboundController.java), [05-nhap-kho](05-nhap-kho.md) |

Tóm tắt: **Supplier** chủ yếu dùng trong **Inbound** (đơn nhập thuốc từ nhà cung cấp). Không dùng trong Outbound, Ledger, Alert, Forecast, Report.
