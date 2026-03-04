# 05 – Luồng nhập kho (Inbound)

- **Danh sách**: InboundController?action=List → **InboundDAO** → JSP list.
- **Tạo đơn**: Form Create (lấy Supplier, Batch, Drug từ DAO) → POST Create → **InboundDAO** insert đơn nhập.
- **Duyệt đơn**: Action **Approve** → **InboundDAO** + **BatchDAO** + **InventoryDAO** + **LedgerDAO** (cập nhật tồn kho và sổ cái).
- **Hủy đơn**: Action **Cancel** → InboundDAO (cập nhật trạng thái).
