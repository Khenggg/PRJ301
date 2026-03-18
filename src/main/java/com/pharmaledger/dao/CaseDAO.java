package com.pharmaledger.dao;

import com.pharmaledger.dto.CaseTicketDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for CaseTickets table
 */
public class CaseDAO {

    private CaseTicketDTO mapRow(ResultSet rs) throws SQLException {
        CaseTicketDTO c = new CaseTicketDTO();
        c.setCaseId(rs.getInt("caseId"));
        c.setEventId(rs.getInt("eventId"));
        c.setCaseCode(rs.getString("caseCode"));
        int assigneeId = rs.getInt("assigneeId");
        if (!rs.wasNull())
            c.setAssigneeId(assigneeId);
        c.setStatus(rs.getString("status"));
        c.setPriority(rs.getString("priority"));
        c.setResolution(rs.getString("resolution"));
        c.setEvidence(rs.getString("evidence"));
        c.setCreatedAt(rs.getTimestamp("createdAt"));
        c.setUpdatedAt(rs.getTimestamp("updatedAt"));
        c.setClosedAt(rs.getTimestamp("closedAt"));
        int closedBy = rs.getInt("closedBy");
        if (!rs.wasNull())
            c.setClosedBy(closedBy);
        try {
            c.setAssigneeName(rs.getString("assigneeName"));
        } catch (SQLException ignored) {
        }
        try {
            c.setClosedByName(rs.getString("closedByName"));
        } catch (SQLException ignored) {
        }
        try {
            c.setAlertTitle(rs.getString("alertTitle"));
        } catch (SQLException ignored) {
        }
        try {
            c.setAlertType(rs.getString("alertType"));
        } catch (SQLException ignored) {
        }
        return c;
    }

    private static final String JOIN_SQL = "SELECT ct.*, u1.fullname AS assigneeName, u2.fullname AS closedByName, "
            + "ae.title AS alertTitle, ae.alertType "
            + "FROM CaseTickets ct "
            + "JOIN AlertEvents ae ON ct.eventId = ae.eventId "
            + "LEFT JOIN Users u1 ON ct.assigneeId = u1.userId "
            + "LEFT JOIN Users u2 ON ct.closedBy = u2.userId ";

    public List<CaseTicketDTO> findAll() throws ClassNotFoundException, SQLException {
        List<CaseTicketDTO> list = new ArrayList<>();
        String sql = JOIN_SQL + "ORDER BY ct.createdAt DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public CaseTicketDTO findById(int caseId) throws ClassNotFoundException, SQLException {
        String sql = JOIN_SQL + "WHERE ct.caseId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, caseId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public CaseTicketDTO findByEventId(int eventId) throws ClassNotFoundException, SQLException {
        String sql = JOIN_SQL + "WHERE ct.eventId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public List<CaseTicketDTO> findByStatus(String status) throws ClassNotFoundException, SQLException {
        List<CaseTicketDTO> list = new ArrayList<>();
        String sql = JOIN_SQL + "WHERE ct.status = ? ORDER BY ct.createdAt DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public int insert(CaseTicketDTO c) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO CaseTickets (eventId, caseCode, priority, status) VALUES (?,?,?,'OPEN')";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, c.getEventId());
            ps.setString(2, c.getCaseCode());
            ps.setString(3, c.getPriority() != null ? c.getPriority() : "MEDIUM");
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next())
                return keys.getInt(1);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return -1;
    }

    public boolean assign(int caseId, int assigneeId) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE CaseTickets SET assigneeId=?, status='IN_PROGRESS', updatedAt=GETDATE() WHERE caseId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, assigneeId);
            ps.setInt(2, caseId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean close(int caseId, String resolution, String evidence, int closedBy)
            throws ClassNotFoundException, SQLException {
        String sql = "UPDATE CaseTickets SET status='CLOSED', resolution=?, evidence=?, closedBy=?, closedAt=GETDATE(), updatedAt=GETDATE() WHERE caseId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, resolution);
            ps.setString(2, evidence);
            ps.setInt(3, closedBy);
            ps.setInt(4, caseId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }
}
