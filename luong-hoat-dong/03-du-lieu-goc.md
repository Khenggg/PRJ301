# 03 – Luồng dữ liệu gốc (Master data)

| Luồng            | Controller         | Hành động chính                              | Ghi chú                                   |
| ---------------- | ------------------ | -------------------------------------------- | ----------------------------------------- |
| **User**         | UserController     | List, Create, Update, Delete                 | Quản lý người dùng (admin)                |
| **Thuốc**        | DrugController     | List, Search, Detail, Create, Update, Delete | Create có thể chuyển sang Inbound         |
| **Nhà cung cấp** | SupplierController | List, Create, Update, Delete                 |                                           |
| **Lô**           | BatchController    | List, Detail, Create, Update                 | Gắn với thuốc, Create có thể sang Inbound |
| **Vị trí kho**   | LocationController | List, Create, Update, Delete                 |                                           |

Luồng chung: **Request (action)** → **Controller** → **DAO tương ứng** (UserDAO, DrugDAO, SupplierDAO, BatchDAO, LocationDAO) → forward/redirect JSP.
