package com.pharmaledger.dao;

import com.pharmaledger.dto.OutboundLineDTO;
import com.pharmaledger.dto.OutboundOrderDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for OutboundOrders and OutboundLines tables
 */
public class OutboundDAO {

    private OutboundOrderDTO mapOrder(ResultSet rs) throws SQLException {
        OutboundOrderDTO o = new OutboundOrderDTO();
        o.setOrderId(rs.getInt("orderId"));
        o.setOrderCode(rs.getString("orderCode"));
        o.setOrderDate(rs.getTimestamp("orderDate"));
        o.setPurpose(rs.getString("purpose"));
        o.setDestinationDept(rs.getString("destinationDept"));
        o.setStatus(rs.getString("status"));
        o.setNotes(rs.getString("notes"));
        o.setCreatedBy(rs.getInt("createdBy"));
        int approvedBy = rs.getInt("approvedBy");
        if (!rs.wasNull())
            o.setApprovedBy(approvedBy);
        o.setCreatedAt(rs.getTimestamp("createdAt"));
        o.setUpdatedAt(rs.getTimestamp("updatedAt"));
        try {
            o.setCreatedByName(rs.getString("createdByName"));
        } catch (SQLException ignored) {
        }
        try {
            o.setApprovedByName(rs.getString("approvedByName"));
        } catch (SQLException ignored) {
        }
        return o;
    }

    private OutboundLineDTO mapLine(ResultSet rs) throws SQLException {
        OutboundLineDTO l = new OutboundLineDTO();
        l.setLineId(rs.getInt("lineId"));
        l.setOrderId(rs.getInt("orderId"));
        l.setBatchId(rs.getInt("batchId"));
        l.setLocationId(rs.getInt("locationId"));
        l.setQuantity(rs.getInt("quantity"));
        try {
            l.setBatchNumber(rs.getString("batchNumber"));
        } catch (SQLException ignored) {
        }
        try {
            l.setDrugName(rs.getString("drugName"));
        } catch (SQLException ignored) {
        }
        try {
            l.setLocationName(rs.getString("locationName"));
        } catch (SQLException ignored) {
        }
        return l;
    }

    public List<OutboundOrderDTO> findAll() throws ClassNotFoundException, SQLException {
        List<OutboundOrderDTO> list = new ArrayList<>();
        String sql = "SELECT o.*, u1.fullname AS createdByName, u2.fullname AS approvedByName "
                + "FROM OutboundOrders o "
                + "JOIN Users u1 ON o.createdBy = u1.userId "
                + "LEFT JOIN Users u2 ON o.approvedBy = u2.userId "
                + "ORDER BY o.orderDate DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next())
                list.add(mapOrder(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public OutboundOrderDTO findById(int orderId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT o.*, u1.fullname AS createdByName, u2.fullname AS approvedByName "
                + "FROM OutboundOrders o "
                + "JOIN Users u1 ON o.createdBy = u1.userId "
                + "LEFT JOIN Users u2 ON o.approvedBy = u2.userId "
                + "WHERE o.orderId = ?";
        OutboundOrderDTO order = null;
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                order = mapOrder(rs);
        } finally {
            DBUtils.closeConnection(conn); // close before loading lines
        }
        // Load lines using a separate connection to avoid nesting
        if (order != null)
            order.setLines(findLinesByOrderId(orderId));
        return order;
    }

    public List<OutboundOrderDTO> findByStatus(String status) throws ClassNotFoundException, SQLException {
        List<OutboundOrderDTO> list = new ArrayList<>();
        String sql = "SELECT o.*, u1.fullname AS createdByName, u2.fullname AS approvedByName "
                + "FROM OutboundOrders o "
                + "JOIN Users u1 ON o.createdBy = u1.userId "
                + "LEFT JOIN Users u2 ON o.approvedBy = u2.userId "
                + "WHERE o.status = ? ORDER BY o.orderDate DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapOrder(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public int insert(OutboundOrderDTO o) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO OutboundOrders (orderCode, orderDate, purpose, destinationDept, status, notes, createdBy) "
                + "VALUES (?, GETDATE(), ?, ?, 'PENDING', ?, ?)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, o.getOrderCode());
            ps.setString(2, o.getPurpose());
            ps.setString(3, o.getDestinationDept());
            ps.setString(4, o.getNotes());
            ps.setInt(5, o.getCreatedBy());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next())
                return keys.getInt(1);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return -1;
    }

    public boolean approve(int orderId, int approvedBy) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE OutboundOrders SET status='APPROVED', approvedBy=?, updatedAt=GETDATE() WHERE orderId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, approvedBy);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /** approve overload dùng connection có sẵn (cho transaction) */
    public boolean approve(int orderId, int approvedBy, Connection conn) throws SQLException {
        String sql = "UPDATE OutboundOrders SET status='APPROVED', approvedBy=?, updatedAt=GETDATE() WHERE orderId=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, approvedBy);
        ps.setInt(2, orderId);
        return ps.executeUpdate() > 0;
    }

    /** Hủy phiếu xuất (chỉ khi đang PENDING). */
    public boolean cancel(int orderId) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE OutboundOrders SET status='CANCELLED', updatedAt=GETDATE() WHERE orderId=? AND status='PENDING'";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, orderId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean insertLine(OutboundLineDTO l) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO OutboundLines (orderId, batchId, locationId, quantity) VALUES (?,?,?,?)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, l.getOrderId());
            ps.setInt(2, l.getBatchId());
            ps.setInt(3, l.getLocationId());
            ps.setInt(4, l.getQuantity());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public List<OutboundLineDTO> findLinesByOrderId(int orderId) throws ClassNotFoundException, SQLException {
        List<OutboundLineDTO> list = new ArrayList<>();
        String sql = "SELECT ol.*, b.batchNumber, d.drugName, l.locationName "
                + "FROM OutboundLines ol "
                + "JOIN Batches b ON ol.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ol.locationId = l.locationId "
                + "WHERE ol.orderId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapLine(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }
}
