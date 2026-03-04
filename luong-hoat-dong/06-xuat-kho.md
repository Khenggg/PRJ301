# 06 – Luồng xuất kho (Outbound)

- **Danh sách**: OutboundController?action=List → **OutboundDAO** → JSP list.
- **Tạo đơn**: Form Create (lấy tồn kho từ **InventoryDAO** – balances) → POST Create → **OutboundDAO** tạo đơn.
- **Duyệt đơn**: Action **Approve** → **OutboundDAO**, **BatchDAO**, **InventoryDAO**, **LedgerDAO** (trừ tồn, ghi sổ cái).
- **Hủy đơn**: Action **Cancel** → OutboundDAO.
