# 05 – Luồng nhập kho (Inbound) – chi tiết

- **List**: GET **InboundController?action=List** → **InboundDAO.findAll()** → JSP inboundList.
- **Detail**: GET **InboundController?action=Detail&orderId=...** → **InboundDAO.findById(orderId)** → JSP inboundForm (viewMode=detail).
- **Create (form)**: GET **InboundController?action=Create** → supplierList, batchList, drugList từ DAO → JSP inboundForm.
- **Create (submit)**: POST Create → build order (supplierId hoặc draft supplier), lines (batch/drug, quantity, …) → **InboundDAO** insert order + lines; có thể tạo Supplier/Drug/Batch mới trong transaction (insertReturningId) → redirect List.
- **Approve**: POST **action=Approve&orderId=...** → **InboundDAO.approve**: cập nhật tồn (InventoryDAO.upsertBalance), Batch.currentQuantity, Ledger (StockLedger), order status APPROVED/RECEIVED.
- **Cancel**: POST **action=Cancel&orderId=...** → **InboundDAO** cập nhật status CANCELLED.

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[InboundController] --> B{GET/POST action?}
  B -->|List| C[InboundDAO.findAll]
  B -->|Detail| D[InboundDAO.findById]
  B -->|Create GET| E[supplierList batchList drugList forward form]
  B -->|Create POST| F[createOrder: insert order+lines, có thể Supplier/Drug/Batch insertReturningId]
  B -->|Approve| G[approveOrder: InboundDAO.approve + InventoryDAO + BatchDAO + LedgerDAO]
  B -->|Cancel| H[cancelOrder: InboundDAO update status]
  C --> I[JSP list/detail/form]
  F --> J[redirect List]
  G --> J
  H --> J
  B --> K[Exception: printStackTrace + ATTR_ERROR forward list]
```

- **createOrder**: Session LOGIN_USER → createdBy; supplierId hoặc draft (__NEW__); dòng đơn: batch có sẵn hoặc thuốc mới + lô mới (DrugDAO.insertReturningId, BatchDAO.insertReturningId, SupplierDAO.insertReturningId nếu draft).
- **approveOrder**: Transaction: cập nhật InventoryBalances (upsertBalance batchId, locationId, +quantity), BatchDAO.updateQuantity, LedgerDAO.insert (INBOUND), InboundDAO.approve (status, approvedBy).

### Lỗi / Log

| Tình huống | Xử lý | Log |
|------------|--------|-----|
| Exception doGet | ATTR_ERROR; forward PAGE_INBOUND_LIST | e.printStackTrace() |
| Exception doPost (Create/Approve/Cancel) | ATTR_ERROR; forward PAGE_INBOUND_LIST | e.printStackTrace() |
| orderId không hợp lệ | NumberFormatException → catch chung | |
| Transaction Approve lỗi | rollback; exception lan ra | ex.printStackTrace() trong controller |

### Giải thích

- **Phân quyền**: Auditor bị chặn InboundController.
- **Tạo thuốc/lô/NCC mới**: Trong Create, nếu chọn draft → insert trong transaction Inbound, trả về ID gắn vào order/line.

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **User** | createdBy, approvedBy |
| **Supplier** | order.supplierId; draft supplier tạo trong Create |
| **Drug** | Dòng đơn gắn drug (có sẵn hoặc DrugDAO.insertReturningId) |
| **Batch** | Dòng đơn tạo lô (BatchDAO.insertReturningId); Batch.currentQuantity tăng khi Approve |
| **Inventory** | upsertBalance khi Approve; tồn tăng |
| **Ledger** | Ghi bút toán INBOUND khi Approve (drugId, batchId, locationId, quantity, userId) |
