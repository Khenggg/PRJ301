# 06 – Luồng xuất kho (Outbound) – chi tiết

- **List**: GET **OutboundController?action=List** → **OutboundDAO.findAll()** → JSP outboundList.
- **Detail**: GET **OutboundController?action=Detail&orderId=...** → **OutboundDAO.findById(orderId)** → JSP outboundForm (viewMode=detail).
- **Create (form)**: GET **OutboundController?action=Create** → **InventoryDAO.findBalancesWithStockOrderedByExpiry()** (tồn khả dụng theo lô, FIFO) → JSP outboundForm.
- **Create (submit)**: POST Create → order (orderCode, purpose, destinationDept, notes, createdBy) → **OutboundDAO.insert(order)**; dòng xuất (batchId, locationId, quantity) → **OutboundDAO** insert lines → redirect List.
- **Approve**: POST **action=Approve&orderId=...** → Kiểm tra FIFO (hasOlderBatchWithStock) nếu có lô cũ hơn còn tồn → lỗi; không thì **OutboundDAO.approve**: trừ InventoryBalances, BatchDAO.updateQuantity, Ledger (OUTBOUND), order status.
- **Cancel**: POST **action=Cancel&orderId=...** → **OutboundDAO** cập nhật status CANCELLED.

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[OutboundController] --> B{GET/POST action?}
  B -->|List| C[OutboundDAO.findAll]
  B -->|Detail| D[OutboundDAO.findById]
  B -->|Create GET| E[InventoryDAO.findBalancesWithStockOrderedByExpiry]
  B -->|Create POST| F[createOrder: OutboundDAO.insert order+lines]
  B -->|Approve| G[approveOrder: check FIFO then OutboundDAO.approve + Inventory + Batch + Ledger]
  B -->|Cancel| H[cancelOrder: OutboundDAO update status]
  E --> I[JSP outboundForm]
  F --> J[redirect List]
  G --> J
  H --> J
  B --> K[Exception: printStackTrace + forward list]
```

- **Create**: Session LOGIN_USER → createdBy; lines: batchId, locationId, quantity (từ form chọn tồn).
- **Approve**: Transaction: kiểm tra từng dòng hasOlderBatchWithStock(drugId, expiryDate); nếu có → redirect Detail?error=... (FIFO). Trừ InventoryBalances, updateQuantity (batch), LedgerDAO.insert OUTBOUND, OutboundDAO.approve.

### Lỗi / Log

| Tình huống | Xử lý | Log |
|------------|--------|-----|
| Exception doGet/doPost | ATTR_ERROR; forward outboundList | e.printStackTrace() |
| FIFO vi phạm (Approve) | redirect Detail với error param (thông báo lô cũ còn tồn) | |
| orderId/batchId/locationId không hợp lệ | NumberFormatException → catch | |

### Giải thích

- **Phân quyền**: Auditor bị chặn OutboundController.
- **FIFO**: Xuất ưu tiên lô hết hạn sớm hơn; nếu còn lô cũ có tồn thì không cho duyệt.

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **User** | createdBy, approvedBy |
| **Inventory** | findBalancesWithStockOrderedByExpiry; trừ tồn khi Approve |
| **Batch** | Dòng xuất theo batchId; updateQuantity giảm khi Approve |
| **Location** | Dòng xuất có locationId (xuất từ vị trí nào) |
| **Ledger** | Ghi OUTBOUND khi Approve (drugId, batchId, locationId, quantity, userId) |
| **Drug** | Kiểm tra FIFO theo drugId; Ledger gắn drugId |
