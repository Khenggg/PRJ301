# 07 – Luồng sổ cái (Ledger) – chi tiết

- **List**: GET **LedgerController?action=List** → **LedgerDAO.findAll()** + **DrugDAO.findAll()** → JSP ledgerList.
- **Detail**: GET **LedgerController?action=Detail&ledgerId=...** → **LedgerDAO.findById(ledgerId)** → JSP ledgerDetail.
- **Search**: GET **LedgerController?action=Search** + drugId hoặc fromDate&toDate → **LedgerDAO.findByDrugId(drugId)** hoặc **findByDateRange(from, to)** hoặc findAll; drugList → JSP ledgerList.

Chỉ đọc (read-only audit trail). Không có Create/Update/Delete từ LedgerController; bút toán được ghi bởi Inbound/Outbound khi Approve.

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[LedgerController GET] --> B{action?}
  B -->|List| C[LedgerDAO.findAll + DrugDAO.findAll]
  B -->|Detail| D[LedgerDAO.findById ledgerId]
  B -->|Search| E{drugId? from/to?}
  E -->|drugId| F[findByDrugId]
  E -->|from+to| G[findByDateRange]
  E -->|else| H[findAll]
  C --> I[JSP ledgerList/detail]
  D --> I
  F --> I
  G --> I
  H --> I
  B --> J[Exception: printStackTrace + forward ledgerList]
```

- **showSearch**: drugId có → findByDrugId; fromDate và toDate có → findByDateRange (SimpleDateFormat parse); còn lại → findAll. Luôn set drugList cho dropdown.

### Lỗi / Log

| Tình huống | Xử lý | Log |
|------------|--------|-----|
| Exception doGet | ATTR_ERROR; forward PAGE_LEDGER_LIST | e.printStackTrace() |
| ledgerId/drugId không hợp lệ | NumberFormatException → catch | |
| fromDate/toDate parse lỗi | SimpleDateFormat.parse → Exception | |

### Giải thích

- **doPost**: Gọi doGet.
- **Phân quyền**: Auditor không bị chặn LedgerController (AU chỉ bị chặn Drug, Supplier, Batch, Inventory, Inbound, Outbound, Alert, Case, User) nên Auditor có thể xem sổ cái.

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **Inbound (Approve)** | LedgerDAO.insert bút toán INBOUND (drugId, batchId, locationId, quantity, userId) |
| **Outbound (Approve)** | LedgerDAO.insert bút toán OUTBOUND |
| **Drug** | Mỗi bút toán có drugId; Search theo drugId; JOIN Drugs |
| **Batch** | batchId trong StockLedger |
| **Location** | locationId trong StockLedger |
| **User** | userId (người thực hiện giao dịch) |
