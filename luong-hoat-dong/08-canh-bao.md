# 08 – Luồng cảnh báo (Alert)

- **Quy tắc**: AlertController — List/Create/Update (rules) → **AlertDAO**; POST **DeleteRule** xóa quy tắc.
- **Sự kiện cảnh báo**: AlertList, AlertDetail, AlertExplain → AlertDAO; POST **Acknowledge**, **ResolveAlert** → AlertDAO cập nhật trạng thái.
