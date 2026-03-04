# 04 – Luồng tồn kho (Inventory)

- **Dashboard**: GET **InventoryController?action=Dashboard** → **InventoryDAO** (dashboard, near-expiry, low-stock) → JSP dashboard.
- **Search / NearExpiry / LowStock**: Cùng controller, action tương ứng → InventoryDAO → JSP.
