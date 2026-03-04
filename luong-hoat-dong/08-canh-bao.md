# 08 – Luồng cảnh báo (Alert) – chi tiết

**Quy tắc (Rules)**  
- **List**: GET **AlertController?action=List** → **AlertDAO.findAllRules()** → JSP ruleList.  
- **Create (form)**: GET action=Create → drugList → JSP ruleForm.  
- **Create (submit)**: POST action=Create → **AlertDAO.insertRule(buildRuleFromRequest)** → redirect List.  
- **Update (form)**: GET action=Update&ruleId=... → **AlertDAO.findRuleById(ruleId)** + drugList → ruleForm.  
- **Update (submit)**: POST action=Update → **AlertDAO.updateRule** → redirect List.  
- **DeleteRule**: POST action=DeleteRule&ruleId=... → **AlertDAO.deleteRule** → redirect.

**Sự kiện cảnh báo (Events)**  
- **AlertList**: GET action=AlertList (mặc định) → **AlertDAO.findAllEvents()** hoặc tương đương → JSP alertsList.  
- **AlertDetail**: GET action=AlertDetail&eventId=... → **AlertDAO** chi tiết sự kiện → JSP alertDetail.  
- **AlertExplain**: GET action=AlertExplain&eventId=... → JSP alertExplain.  
- **Acknowledge**: POST action=Acknowledge&eventId=... → **AlertDAO.acknowledge(eventId, loginUser.getUserId())** → redirect.  
- **ResolveAlert**: POST action=ResolveAlert → **AlertDAO** cập nhật status RESOLVED/CLOSED → redirect.

---

## Chi tiết luồng (lỗi, log, giải thích)

### Luồng từng bước

```mermaid
flowchart TB
  A[AlertController] --> B{action?}
  B -->|List| C[findAllRules ruleList]
  B -->|Create GET| D[drugList forward ruleForm]
  B -->|Create POST| E[insertRule redirect]
  B -->|Update GET/POST| F[findRuleById / updateRule]
  B -->|DeleteRule| G[deleteRule]
  B -->|AlertList| H[findAllEvents alertsList]
  B -->|AlertDetail| I[event detail]
  B -->|AlertExplain| J[explain JSP]
  B -->|Acknowledge| K[alertDAO.acknowledge eventId userId]
  B -->|ResolveAlert| L[resolve status]
  A --> M[Exception: printStackTrace forward alertsList]
```

- **Rule**: ruleId, drugId (tùy chọn), điều kiện (threshold, near-expiry days, …).  
- **Event**: Sinh từ rule (batch/drug); status OPEN → ACKNOWLEDGED → RESOLVED/CLOSED.  
- **Acknowledge**: Ghi acknowledgedBy = loginUser.getUserId().

### Lỗi / Log

| Tình huống | Xử lý | Log |
|------------|--------|-----|
| Exception doGet | ATTR_ERROR; forward PAGE_ALERTS_LIST | e.printStackTrace() |
| Exception doPost | ATTR_ERROR; forward PAGE_ALERTS_LIST | e.printStackTrace() |
| ruleId/eventId không hợp lệ | NumberFormatException → catch | |

### Giải thích

- **Phân quyền**: Auditor bị chặn AlertController.  
- **Drug**: Rule/Event có thể gắn drugId; form rule có drugList.

---

## Các luồng liên quan

| Luồng | Liên quan |
|-------|-----------|
| **User** | acknowledgedBy (AlertDAO.acknowledge) |
| **Drug** | AlertRule/AlertEvent drugId; DrugDAO.findAll cho form |
| **Batch** | AlertEvent batchId (gần hết hạn, v.v.) |
| **Case** | Case ticket gắn eventId (alert); tạo case từ alert |
