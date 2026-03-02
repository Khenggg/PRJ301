package com.pharmaledger.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.pharmaledger.dto.AlertEventDTO;
import com.pharmaledger.dto.AlertRuleDTO;
import com.pharmaledger.utils.DBUtils;

/**
 * Data Access Object for AlertRules and AlertEvents tables
 */
public class AlertDAO {

    // ===================== RULE MAPPING =====================
    private AlertRuleDTO mapRule(ResultSet rs) throws SQLException {
        AlertRuleDTO r = new AlertRuleDTO();
        r.setRuleId(rs.getInt("ruleId"));
        r.setRuleName(rs.getString("ruleName"));
        r.setRuleType(rs.getString("ruleType"));
        int threshold = rs.getInt("threshold");
        if (!rs.wasNull())
            r.setThreshold(threshold);
        r.setThresholdUnit(rs.getString("thresholdUnit"));
        r.setSeverity(rs.getString("severity"));
        r.setActive(rs.getBoolean("isActive"));
        r.setCreatedAt(rs.getTimestamp("createdAt"));
        r.setUpdatedAt(rs.getTimestamp("updatedAt"));
        return r;
    }

    // ===================== EVENT MAPPING =====================
    private AlertEventDTO mapEvent(ResultSet rs) throws SQLException {
        AlertEventDTO e = new AlertEventDTO();
        e.setEventId(rs.getInt("eventId"));
        e.setRuleId(rs.getInt("ruleId"));
        int drugId = rs.getInt("drugId");
        if (!rs.wasNull())
            e.setDrugId(drugId);
        int batchId = rs.getInt("batchId");
        if (!rs.wasNull())
            e.setBatchId(batchId);
        e.setAlertType(rs.getString("alertType"));
        e.setSeverity(rs.getString("severity"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setStatus(rs.getString("status"));
        e.setTriggeredAt(rs.getTimestamp("triggeredAt"));
        e.setAcknowledgedAt(rs.getTimestamp("acknowledgedAt"));
        e.setResolvedAt(rs.getTimestamp("resolvedAt"));
        int ackBy = rs.getInt("acknowledgedBy");
        if (!rs.wasNull())
            e.setAcknowledgedBy(ackBy);
        try {
            e.setRuleName(rs.getString("ruleName"));
        } catch (SQLException ignored) {
        }
        try {
            e.setDrugName(rs.getString("drugName"));
        } catch (SQLException ignored) {
        }
        try {
            e.setBatchNumber(rs.getString("batchNumber"));
        } catch (SQLException ignored) {
        }
        try {
            e.setAcknowledgedByName(rs.getString("acknowledgedByName"));
        } catch (SQLException ignored) {
        }
        return e;
    }

    // ===================== RULE CRUD =====================

    public List<AlertRuleDTO> findAllRules() throws ClassNotFoundException, SQLException {
        List<AlertRuleDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM AlertRules ORDER BY severity, ruleName";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next())
                list.add(mapRule(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    /** Chỉ lấy quy tắc đang bật (dùng cho đánh giá). */
    public List<AlertRuleDTO> findActiveRules() throws ClassNotFoundException, SQLException {
        List<AlertRuleDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM AlertRules WHERE isActive = 1 ORDER BY severity, ruleName";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next())
                list.add(mapRule(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public AlertRuleDTO findRuleById(int ruleId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM AlertRules WHERE ruleId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, ruleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRule(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public boolean insertRule(AlertRuleDTO r) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO AlertRules (ruleName, ruleType, threshold, thresholdUnit, severity, isActive) "
                + "VALUES (?,?,?,?,?,1)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, r.getRuleName());
            ps.setString(2, r.getRuleType());
            if (r.getThreshold() != null)
                ps.setInt(3, r.getThreshold());
            else
                ps.setNull(3, Types.INTEGER);
            ps.setString(4, r.getThresholdUnit());
            ps.setString(5, r.getSeverity());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean updateRule(AlertRuleDTO r) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE AlertRules SET ruleName=?, ruleType=?, threshold=?, thresholdUnit=?, severity=?, isActive=?, updatedAt=GETDATE() WHERE ruleId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, r.getRuleName());
            ps.setString(2, r.getRuleType());
            if (r.getThreshold() != null)
                ps.setInt(3, r.getThreshold());
            else
                ps.setNull(3, Types.INTEGER);
            ps.setString(4, r.getThresholdUnit());
            ps.setString(5, r.getSeverity());
            ps.setBoolean(6, r.isActive());
            ps.setInt(7, r.getRuleId());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean deleteRule(int ruleId) throws ClassNotFoundException, SQLException {
        String sql = "DELETE FROM AlertRules WHERE ruleId = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ruleId);
            return ps.executeUpdate() > 0;
        }
    }

    // ===================== EVENT READ =====================

    private static final String EVENT_JOIN = "SELECT ae.*, ar.ruleName, d.drugName, b.batchNumber, u.fullname AS acknowledgedByName "
            + "FROM AlertEvents ae "
            + "JOIN AlertRules ar ON ae.ruleId = ar.ruleId "
            + "LEFT JOIN Drugs d ON ae.drugId = d.drugId "
            + "LEFT JOIN Batches b ON ae.batchId = b.batchId "
            + "LEFT JOIN Users u ON ae.acknowledgedBy = u.userId ";

    public List<AlertEventDTO> findAllEvents() throws ClassNotFoundException, SQLException {
        List<AlertEventDTO> list = new ArrayList<>();
        String sql = EVENT_JOIN + "ORDER BY ae.triggeredAt DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(mapEvent(rs));
        }
        return list;
    }

    public AlertEventDTO findEventById(int eventId) throws ClassNotFoundException, SQLException {
        String sql = EVENT_JOIN + "WHERE ae.eventId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapEvent(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public List<AlertEventDTO> findEventsByStatus(String status) throws ClassNotFoundException, SQLException {
        List<AlertEventDTO> list = new ArrayList<>();
        String sql = EVENT_JOIN + "WHERE ae.status = ? ORDER BY ae.triggeredAt DESC";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapEvent(rs));
            }
        }
        return list;
    }

    /** Cảnh báo chưa có case (để chọn khi tạo case từ trang Case). */
    public List<AlertEventDTO> findEventsWithoutCase() throws ClassNotFoundException, SQLException {
        List<AlertEventDTO> list = new ArrayList<>();
        String sql = EVENT_JOIN
                + "LEFT JOIN CaseTickets ct ON ae.eventId = ct.eventId "
                + "WHERE ct.caseId IS NULL AND ae.status IN ('OPEN','ACKNOWLEDGED') ORDER BY ae.triggeredAt DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next())
                list.add(mapEvent(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    // ===================== EVENT CREATE/UPDATE =====================

    public int insertEvent(AlertEventDTO e) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO AlertEvents (ruleId, drugId, batchId, alertType, severity, title, description, status) "
                + "VALUES (?,?,?,?,?,?,?,'OPEN')";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, e.getRuleId());
            if (e.getDrugId() != null)
                ps.setInt(2, e.getDrugId());
            else
                ps.setNull(2, Types.INTEGER);
            if (e.getBatchId() != null)
                ps.setInt(3, e.getBatchId());
            else
                ps.setNull(3, Types.INTEGER);
            ps.setString(4, e.getAlertType());
            ps.setString(5, e.getSeverity());
            ps.setString(6, e.getTitle());
            ps.setString(7, e.getDescription());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next())
                return keys.getInt(1);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return -1;
    }

    public boolean acknowledge(int eventId, int userId) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE AlertEvents SET status='ACKNOWLEDGED', acknowledgedBy=?, acknowledgedAt=GETDATE() WHERE eventId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, eventId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean resolve(int eventId) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE AlertEvents SET status='RESOLVED', resolvedAt=GETDATE() WHERE eventId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, eventId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    // ===================== RULE EVALUATION (tạo sự kiện cảnh báo theo quy tắc) =====================

    private boolean existsOpenEventForRuleBatch(int ruleId, int batchId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT 1 FROM AlertEvents WHERE ruleId = ? AND batchId = ? AND status IN ('OPEN','ACKNOWLEDGED')";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ruleId);
            ps.setInt(2, batchId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existsOpenEventForRuleDrug(int ruleId, int drugId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT 1 FROM AlertEvents WHERE ruleId = ? AND drugId = ? AND status IN ('OPEN','ACKNOWLEDGED')";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ruleId);
            ps.setInt(2, drugId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Đánh giá tất cả quy tắc đang bật và tạo sự kiện cảnh báo mới (tránh trùng). */
    public void evaluateRules() throws ClassNotFoundException, SQLException {
        List<AlertRuleDTO> rules = findActiveRules();
        for (AlertRuleDTO r : rules) {
            String type = r.getRuleType() != null ? r.getRuleType() : "";
            switch (type) {
                case "NEAR_EXPIRY":
                    evaluateNearExpiry(r);
                    break;
                case "LOW_STOCK":
                    evaluateLowStock(r);
                    break;
                case "EXPIRED":
                    evaluateExpired(r);
                    break;
                default:
                    break;
            }
        }
    }

    private void evaluateNearExpiry(AlertRuleDTO rule) throws ClassNotFoundException, SQLException {
        Integer th = rule.getThreshold();
        int days = (th != null) ? th.intValue() : 30;
        String sql = "SELECT DISTINCT b.batchId, b.drugId, b.batchNumber, d.drugName "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "WHERE ib.quantity > 0 AND b.expiryDate >= CAST(GETDATE() AS DATE) "
                + "AND b.expiryDate <= DATEADD(DAY, ?, CAST(GETDATE() AS DATE))";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int batchId = rs.getInt("batchId");
                    if (existsOpenEventForRuleBatch(rule.getRuleId(), batchId)) continue;
                    AlertEventDTO e = new AlertEventDTO();
                    e.setRuleId(rule.getRuleId());
                    e.setBatchId(batchId);
                    e.setDrugId(rs.getInt("drugId"));
                    e.setAlertType("NEAR_EXPIRY");
                    e.setSeverity(rule.getSeverity() != null ? rule.getSeverity() : "MEDIUM");
                    e.setTitle(rule.getRuleName() != null ? rule.getRuleName() : "Cận hạn");
                    e.setDescription("Lô " + rs.getString("batchNumber") + " - " + rs.getString("drugName") + " còn " + days + " ngày hết hạn.");
                    insertEvent(e);
                }
            }
        }
    }

    private void evaluateLowStock(AlertRuleDTO rule) throws ClassNotFoundException, SQLException {
        Integer th = rule.getThreshold();
        int threshold = (th != null) ? th.intValue() : 0;
        String sql = "SELECT b.drugId, d.drugName, SUM(ib.quantity) AS totalQty "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "WHERE b.expiryDate >= CAST(GETDATE() AS DATE) "
                + "GROUP BY b.drugId, d.drugName "
                + "HAVING SUM(ib.quantity) < ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int drugId = rs.getInt("drugId");
                    if (existsOpenEventForRuleDrug(rule.getRuleId(), drugId)) continue;
                    AlertEventDTO e = new AlertEventDTO();
                    e.setRuleId(rule.getRuleId());
                    e.setDrugId(drugId);
                    e.setAlertType("LOW_STOCK");
                    e.setSeverity(rule.getSeverity() != null ? rule.getSeverity() : "MEDIUM");
                    e.setTitle(rule.getRuleName() != null ? rule.getRuleName() : "Tồn thấp");
                    e.setDescription("Thuốc " + rs.getString("drugName") + " tồn " + rs.getInt("totalQty") + " < " + threshold);
                    insertEvent(e);
                }
            }
        }
    }

    private void evaluateExpired(AlertRuleDTO rule) throws ClassNotFoundException, SQLException {
        String sql = "SELECT DISTINCT b.batchId, b.drugId, b.batchNumber, d.drugName "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "WHERE ib.quantity > 0 AND b.expiryDate < CAST(GETDATE() AS DATE)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int batchId = rs.getInt("batchId");
                if (existsOpenEventForRuleBatch(rule.getRuleId(), batchId)) continue;
                AlertEventDTO e = new AlertEventDTO();
                e.setRuleId(rule.getRuleId());
                e.setBatchId(batchId);
                e.setDrugId(rs.getInt("drugId"));
                e.setAlertType("EXPIRED");
                e.setSeverity(rule.getSeverity() != null ? rule.getSeverity() : "HIGH");
                e.setTitle(rule.getRuleName() != null ? rule.getRuleName() : "Đã hết hạn");
                e.setDescription("Lô " + rs.getString("batchNumber") + " - " + rs.getString("drugName") + " đã hết hạn.");
                insertEvent(e);
            }
        }
    }
}
