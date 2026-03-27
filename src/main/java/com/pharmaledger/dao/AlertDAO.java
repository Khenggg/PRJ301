package com.pharmaledger.dao;

import com.pharmaledger.dto.AlertEventDTO;
import com.pharmaledger.dto.AlertRuleDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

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
            e.setRuleType(rs.getString("ruleType"));
        } catch (SQLException ignored) {
        }
        try {
            int thresholdValue = rs.getInt("thresholdValue");
            if (!rs.wasNull()) {
                e.setThresholdValue(thresholdValue);
            }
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

    // ===================== EVENT READ =====================

    private static final String EVENT_JOIN = "SELECT ae.*, ar.ruleName, ar.ruleType, ar.threshold AS thresholdValue, "
            + "d.drugName, b.batchNumber, u.fullname AS acknowledgedByName "
            + "FROM AlertEvents ae "
            + "JOIN AlertRules ar ON ae.ruleId = ar.ruleId "
            + "LEFT JOIN Drugs d ON ae.drugId = d.drugId "
            + "LEFT JOIN Batches b ON ae.batchId = b.batchId "
            + "LEFT JOIN Users u ON ae.acknowledgedBy = u.userId ";

    public List<AlertEventDTO> findAllEvents() throws ClassNotFoundException, SQLException {
        List<AlertEventDTO> list = new ArrayList<>();
        String sql = EVENT_JOIN + "ORDER BY ae.triggeredAt DESC";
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

    /**
     * Check if there is an OPEN alert event for same ruleId+drugId+batchId in last 24h (to avoid duplicate auto-alerts)
     */
    public boolean hasRecentOpenEvent(int ruleId, Integer drugId, Integer batchId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT 1 FROM AlertEvents WHERE ruleId=? AND status='OPEN' " +
                "AND (drugId=? OR (? IS NULL AND drugId IS NULL)) " +
                "AND (batchId=? OR (? IS NULL AND batchId IS NULL)) " +
                "AND triggeredAt >= DATEADD(HOUR,-24,GETDATE())";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, ruleId);
            ps.setObject(2, drugId);
            ps.setObject(3, drugId);
            ps.setObject(4, batchId);
            ps.setObject(5, batchId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public List<AlertEventDTO> findEventsByStatus(String status) throws ClassNotFoundException, SQLException {
        List<AlertEventDTO> list = new ArrayList<>();
        String sql = EVENT_JOIN + "WHERE ae.status = ? ORDER BY ae.triggeredAt DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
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
}
