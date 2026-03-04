# 12 – Luồng phân quyền Auditor

- **RoleFilter**: Nếu role = **AU (Auditor)** và URI thuộc Drug, Supplier, Batch, Inventory, Inbound, Outbound, Alert, Case, User → redirect về **InventoryController?action=Dashboard**. Auditor thực tế chỉ dùng Dashboard, Ledger, Report.
