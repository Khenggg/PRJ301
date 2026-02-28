package com.pharmaledger.dao;

import com.pharmaledger.dto.InboundLineDTO;
import com.pharmaledger.dto.InboundOrderDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for InboundOrders and InboundLines tables
 */
public class InboundDAO {

    // ===================== ORDER MAPPING =====================
    private InboundOrderDTO mapOrder(ResultSet rs) throws SQLException {
        InboundOrderDTO o = new InboundOrderDTO();
        o.setOrderId(rs.getInt("orderId"));
        o.setOrderCode(rs.getString("orderCode"));
        o.setSupplierId(rs.getInt("supplierId"));
        o.setOrderDate(rs.getTimestamp("orderDate"));
        o.setReceivedDate(rs.getTimestamp("receivedDate"));
        o.setStatus(rs.getString("status"));
        o.setTotalAmount(rs.getBigDecimal("totalAmount"));
        o.setNotes(rs.getString("notes"));
        o.setCreatedBy(rs.getInt("createdBy"));
        int approvedBy = rs.getInt("approvedBy");
        if (!rs.wasNull())
            o.setApprovedBy(approvedBy);
        o.setCreatedAt(rs.getTimestamp("createdAt"));
        o.setUpdatedAt(rs.getTimestamp("updatedAt"));
        try {
            o.setSupplierName(rs.getString("supplierName"));
        } catch (SQLException ignored) {
        }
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

    // ===================== LINE MAPPING =====================
    private InboundLineDTO mapLine(ResultSet rs) throws SQLException {
        InboundLineDTO l = new InboundLineDTO();
        l.setLineId(rs.getInt("lineId"));
        l.setOrderId(rs.getInt("orderId"));
        l.setBatchId(rs.getInt("batchId"));
        l.setQuantity(rs.getInt("quantity"));
        l.setUnitPrice(rs.getBigDecimal("unitPrice"));
        l.setTotalPrice(rs.getBigDecimal("totalPrice"));
        try {
            l.setBatchNumber(rs.getString("batchNumber"));
        } catch (SQLException ignored) {
        }
        try {
            l.setDrugName(rs.getString("drugName"));
        } catch (SQLException ignored) {
        }
        return l;
    }

    // ===================== ORDER READ =====================

    public List<InboundOrderDTO> findAll() throws ClassNotFoundException, SQLException {
        List<InboundOrderDTO> list = new ArrayList<>();
        String sql = "SELECT o.*, s.supplierName, u1.fullname AS createdByName, u2.fullname AS approvedByName "
                + "FROM InboundOrders o "
                + "JOIN Suppliers s ON o.supplierId = s.supplierId "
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

    public InboundOrderDTO findById(int orderId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT o.*, s.supplierName, u1.fullname AS createdByName, u2.fullname AS approvedByName "
                + "FROM InboundOrders o "
                + "JOIN Suppliers s ON o.supplierId = s.supplierId "
                + "JOIN Users u1 ON o.createdBy = u1.userId "
                + "LEFT JOIN Users u2 ON o.approvedBy = u2.userId "
                + "WHERE o.orderId = ?";
        InboundOrderDTO order = null;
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

    public List<InboundOrderDTO> findByStatus(String status) throws ClassNotFoundException, SQLException {
        List<InboundOrderDTO> list = new ArrayList<>();
        String sql = "SELECT o.*, s.supplierName, u1.fullname AS createdByName, u2.fullname AS approvedByName "
                + "FROM InboundOrders o "
                + "JOIN Suppliers s ON o.supplierId = s.supplierId "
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

    // ===================== ORDER CREATE/UPDATE =====================

    public int insert(InboundOrderDTO o) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO InboundOrders (orderCode, supplierId, orderDate, status, totalAmount, notes, createdBy) "
                + "VALUES (?, ?, GETDATE(), 'PENDING', ?, ?, ?) ";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, o.getOrderCode());
            ps.setInt(2, o.getSupplierId());
            ps.setBigDecimal(3, o.getTotalAmount());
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
        String sql = "UPDATE InboundOrders SET status='APPROVED', approvedBy=?, receivedDate=GETDATE(), updatedAt=GETDATE() WHERE orderId=?";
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
        String sql = "UPDATE InboundOrders SET status='APPROVED', approvedBy=?, receivedDate=GETDATE(), updatedAt=GETDATE() WHERE orderId=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, approvedBy);
        ps.setInt(2, orderId);
        return ps.executeUpdate() > 0;
    }

    // ===================== LINE CRUD =====================

    public boolean insertLine(InboundLineDTO l) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice) VALUES (?,?,?,?,?)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, l.getOrderId());
            ps.setInt(2, l.getBatchId());
            ps.setInt(3, l.getQuantity());
            ps.setBigDecimal(4, l.getUnitPrice());
            ps.setBigDecimal(5, l.getTotalPrice());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public List<InboundLineDTO> findLinesByOrderId(int orderId) throws ClassNotFoundException, SQLException {
        List<InboundLineDTO> list = new ArrayList<>();
        String sql = "SELECT il.*, b.batchNumber, d.drugName FROM InboundLines il "
                + "JOIN Batches b ON il.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId WHERE il.orderId = ?";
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
