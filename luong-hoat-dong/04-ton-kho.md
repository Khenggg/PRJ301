# 04 – Luồng tồn kho (Inventory) – chi tiết

- **Dashboard**: GET **InventoryController?action=Dashboard** → **InventoryDAO.getDashboardSummary()** + findNearExpiry(30).size() + findLowStock().size() → JSP inventoryDashboard (list, drugCount, nearExpiryCount, lowStockCount).
- **Search**: GET **InventoryController?action=Search&keyword=...** → **InventoryDAO.search(keyword)** hoặc getDashboardSummary → JSP stockSearch.
- **NearExpiry**: GET **InventoryController?action=NearExpiry&days=...** → **InventoryDAO.findNearExpiry(days)** (mặc định 30) → JSP nearExpirySearch.
- **LowStock**: GET **InventoryController?action=LowStock** → **InventoryDAO.findLowStock()** → JSP lowStockSearch.

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[InventoryController GET] --> B{action?}
  B -->|Dashboard| C[getDashboardSummary + findNearExpiry + findLowStock]
  B -->|Search| D[search keyword hoặc getDashboardSummary]
  B -->|NearExpiry| E[findNearExpiry days]
  B -->|LowStock| F[findLowStock]
  C --> G[forward inventoryDashboard]
  D --> H[forward stockSearch]
  E --> I[forward nearExpirySearch]
  F --> J[forward lowStockSearch]
  B --> K[Exception: printStackTrace + forward dashboard]
```

1. **Dashboard**: List tồn tổng hợp (getDashboardSummary), đếm số thuốc (drugCount), số lô gần hạn 30 ngày (nearExpiryCount), số mặt hàng tồn thấp (lowStockCount). Chỉ đọc; không ghi.
2. **Search**: keyword không rỗng → search(keyword); rỗng → getDashboardSummary. Hiển thị danh sách + keyword.
3. **NearExpiry**: Tham số days (mặc định 30) → findNearExpiry(days). Hiển thị list + days.
4. **LowStock**: findLowStock() (tồn dưới minStock). Chỉ đọc.

### Lỗi / Log

| Tình huống | Xử lý | Log |
|------------|--------|-----|
| Exception trong doGet | catch → ATTR_ERROR; forward PAGE_INVENTORY_DASHBOARD | e.printStackTrace() |
| days không hợp lệ (NearExpiry) | NumberFormatException → có thể dùng mặc định 30 | |

### Giải thích

- **doPost**: Gọi doGet (chỉ GET).
- **Phân quyền**: Auditor bị RoleFilter chặn InventoryController → redirect Dashboard (nhưng Dashboard vẫn là trang được redirect tới, nên AU vẫn xem được Dashboard tồn khi bị chặn các controller khác).

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **Inbound (Approve)** | Cập nhật InventoryBalances (upsertBalance); tồn tăng |
| **Outbound (Approve)** | Trừ InventoryBalances; tồn giảm |
| **Batch** | Tồn theo batchId + locationId; form Batch dùng findByBatchId |
| **Drug** | Dashboard/Search theo thuốc; sumQuantityInStockByDrugId |
| **Location** | Mỗi dòng tồn gắn locationId |
| **Ledger** | Sổ cái phản ánh biến động tồn (INBOUND/OUTBOUND) |
