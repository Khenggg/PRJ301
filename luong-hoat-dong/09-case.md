# 09 – Luồng Case (ticket) – chi tiết

- **List**: GET **CaseController?action=List** (+ status?) → **CaseDAO.findAll()** hoặc **findByStatus(status)** → JSP caseList.
- **Create (form)**: GET action=Create → **AlertDAO** (danh sách event/alert để chọn) → JSP caseCreate.
- **Create (submit)**: POST action=Create (eventId, caseCode, priority) → **CaseDAO.insert** → redirect List.
- **Detail**: GET action=Detail&caseId=... → **CaseDAO.findById(caseId)** → JSP caseDetail.
- **Assign (form)**: GET action=Assign&caseId=... → case + userList → JSP caseAssign.
- **Assign (submit)**: POST action=Assign&caseId=...&assigneeId=... → **CaseDAO.assign(caseId, assigneeId)** (assigneeId, status IN_PROGRESS) → redirect.
- **Close (form)**: GET action=Close&caseId=... → JSP caseClose.
- **Close (submit)**: POST action=Close (caseId, resolution, evidence) → **CaseDAO.close(caseId, resolution, evidence, loginUser.getUserId())** (closedBy, status CLOSED) → redirect.

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[CaseController] --> B{action?}
  B -->|List| C[CaseDAO.findAll hoặc findByStatus]
  B -->|Create GET| D[showCreateForm alert list]
  B -->|Create POST| E[CaseDAO.insert]
  B -->|Detail| F[CaseDAO.findById]
  B -->|Assign GET| G[case + UserDAO.findAll]
  B -->|Assign POST| H[CaseDAO.assign caseId assigneeId]
  B -->|Close GET| I[case close form]
  B -->|Close POST| J[CaseDAO.close resolution evidence closedBy]
  C --> K[JSP caseList/detail/assign/close]
  E --> L[redirect List]
  H --> L
  J --> L
  A --> M[Exception: printStackTrace forward caseList]
```

- **Case**: Gắn eventId (AlertEvent); assigneeId (User); closedBy (User). Status: OPEN → IN_PROGRESS (sau Assign) → CLOSED (sau Close).

### Lỗi / Log

| Tình huống | Xử lý | Log |
|------------|--------|-----|
| Exception doGet/doPost | ATTR_ERROR; forward PAGE_CASE_LIST | e.printStackTrace() |
| caseId/assigneeId không hợp lệ | NumberFormatException → catch | |

### Giải thích

- **Phân quyền**: Auditor bị chặn CaseController.  
- **User**: UserDAO.findAll() cho form Assign (chọn người xử lý); closedBy = loginUser.getUserId().

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **Alert** | Case gắn eventId (AlertEvent); tạo case từ alert |
| **User** | assigneeId (người được giao), closedBy (người đóng); UserDAO cho form Assign |
