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
        int sid = rs.getInt("supplierId");
        o.setSupplierId(rs.wasNull() ? null : sid);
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
        try { o.setDraftSupplierCode(rs.getString("draftSupplierCode")); } catch (SQLException ignored) {}
        try { o.setDraftSupplierName(rs.getString("draftSupplierName")); } catch (SQLException ignored) {}
        try { o.setDraftContactPerson(rs.getString("draftContactPerson")); } catch (SQLException ignored) {}
        try { o.setDraftPhone(rs.getString("draftPhone")); } catch (SQLException ignored) {}
        try { o.setDraftEmail(rs.getString("draftEmail")); } catch (SQLException ignored) {}
        try { o.setDraftAddress(rs.getString("draftAddress")); } catch (SQLException ignored) {}
        try { o.setDraftTaxCode(rs.getString("draftTaxCode")); } catch (SQLException ignored) {}
        try { o.setDraftContractPrice(rs.getBigDecimal("draftContractPrice")); } catch (SQLException ignored) {}
        try {
            o.setSupplierName(rs.getString("supplierName"));
            if (o.getSupplierName() == null && o.getDraftSupplierName() != null)
                o.setSupplierName("(Draft) " + o.getDraftSupplierName());
        } catch (SQLException ignored) {
        }
        try { o.setCreatedByName(rs.getString("createdByName")); } catch (SQLException ignored) {}
        try { o.setApprovedByName(rs.getString("approvedByName")); } catch (SQLException ignored) {}
        return o;
    }

    // ===================== LINE MAPPING =====================
    private InboundLineDTO mapLine(ResultSet rs) throws SQLException {
        InboundLineDTO l = new InboundLineDTO();
        l.setLineId(rs.getInt("lineId"));
        l.setOrderId(rs.getInt("orderId"));
        int bid = rs.getInt("batchId");
        l.setBatchId(rs.wasNull() ? null : bid);
        l.setQuantity(rs.getInt("quantity"));
        l.setUnitPrice(rs.getBigDecimal("unitPrice"));
        l.setTotalPrice(rs.getBigDecimal("totalPrice"));
        try { l.setBatchNumber(rs.getString("batchNumber")); } catch (SQLException ignored) {}
        try { l.setDrugName(rs.getString("drugName")); } catch (SQLException ignored) {}
        try { l.setDraftDrugCode(rs.getString("draftDrugCode")); } catch (SQLException ignored) {}
        try { l.setDraftDrugName(rs.getString("draftDrugName")); } catch (SQLException ignored) {}
        try { l.setDraftActiveIngredient(rs.getString("draftActiveIngredient")); } catch (SQLException ignored) {}
        try { l.setDraftDosageForm(rs.getString("draftDosageForm")); } catch (SQLException ignored) {}
        try { l.setDraftStrength(rs.getString("draftStrength")); } catch (SQLException ignored) {}
        try { l.setDraftUnit(rs.getString("draftUnit")); } catch (SQLException ignored) {}
        try { int ms = rs.getInt("draftMinStock"); l.setDraftMinStock(rs.wasNull() ? null : ms); } catch (SQLException ignored) {}
        try { l.setDraftDescription(rs.getString("draftDescription")); } catch (SQLException ignored) {}
        try { l.setDraftBatchNumber(rs.getString("draftBatchNumber")); } catch (SQLException ignored) {}
        try { java.sql.Date d = rs.getDate("draftManufactureDate"); l.setDraftManufactureDate(d != null ? new java.util.Date(d.getTime()) : null); } catch (SQLException ignored) {}
        try { java.sql.Date d = rs.getDate("draftExpiryDate"); l.setDraftExpiryDate(d != null ? new java.util.Date(d.getTime()) : null); } catch (SQLException ignored) {}
        if (l.getBatchNumber() == null && l.getDraftBatchNumber() != null) l.setBatchNumber(l.getDraftBatchNumber());
        if (l.getDrugName() == null && l.getDraftDrugName() != null) l.setDrugName("(Draft) " + l.getDraftDrugName());
        return l;
    }

    // ===================== ORDER READ =====================

    public List<InboundOrderDTO> findAll() throws ClassNotFoundException, SQLException {
        List<InboundOrderDTO> list = new ArrayList<>();
        String sql = "SELECT o.*, s.supplierName, u1.fullname AS createdByName, u2.fullname AS approvedByName "
                + "FROM InboundOrders o "
                + "LEFT JOIN Suppliers s ON o.supplierId = s.supplierId "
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
                + "LEFT JOIN Suppliers s ON o.supplierId = s.supplierId "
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
                + "LEFT JOIN Suppliers s ON o.supplierId = s.supplierId "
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
        String sql = "INSERT INTO InboundOrders (orderCode, supplierId, orderDate, status, totalAmount, notes, createdBy, "
                + "draftSupplierCode, draftSupplierName, draftContactPerson, draftPhone, draftEmail, draftAddress, draftTaxCode, draftContractPrice) "
                + "VALUES (?, ?, GETDATE(), 'PENDING', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, o.getOrderCode());
            if (o.getSupplierId() != null) ps.setInt(2, o.getSupplierId()); else ps.setNull(2, Types.INTEGER);
            ps.setBigDecimal(3, o.getTotalAmount());
            ps.setString(4, o.getNotes());
            ps.setInt(5, o.getCreatedBy());
            ps.setString(6, o.getDraftSupplierCode());
            ps.setString(7, o.getDraftSupplierName());
            ps.setString(8, o.getDraftContactPerson());
            ps.setString(9, o.getDraftPhone());
            ps.setString(10, o.getDraftEmail());
            ps.setString(11, o.getDraftAddress());
            ps.setString(12, o.getDraftTaxCode());
            ps.setObject(13, o.getDraftContractPrice());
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

    /** Bãi bỏ phiếu nhập (chỉ khi đang PENDING). */
    public boolean cancel(int orderId) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE InboundOrders SET status='CANCELLED', updatedAt=GETDATE() WHERE orderId=? AND status='PENDING'";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    // ===================== LINE CRUD =====================

    public boolean insertLine(InboundLineDTO l) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice, "
                + "draftDrugCode, draftDrugName, draftActiveIngredient, draftDosageForm, draftStrength, draftUnit, draftMinStock, draftDescription, "
                + "draftBatchNumber, draftManufactureDate, draftExpiryDate) VALUES (?,?,?,?,?, ?,?,?,?,?,?,?,?, ?,?,?)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, l.getOrderId());
            if (l.getBatchId() != null) ps.setInt(2, l.getBatchId()); else ps.setNull(2, Types.INTEGER);
            ps.setInt(3, l.getQuantity());
            ps.setBigDecimal(4, l.getUnitPrice());
            ps.setBigDecimal(5, l.getTotalPrice());
            ps.setString(6, l.getDraftDrugCode());
            ps.setString(7, l.getDraftDrugName());
            ps.setString(8, l.getDraftActiveIngredient());
            ps.setString(9, l.getDraftDosageForm());
            ps.setString(10, l.getDraftStrength());
            ps.setString(11, l.getDraftUnit());
            ps.setObject(12, l.getDraftMinStock());
            ps.setString(13, l.getDraftDescription());
            ps.setString(14, l.getDraftBatchNumber());
            ps.setDate(15, l.getDraftManufactureDate() != null ? new java.sql.Date(l.getDraftManufactureDate().getTime()) : null);
            ps.setDate(16, l.getDraftExpiryDate() != null ? new java.sql.Date(l.getDraftExpiryDate().getTime()) : null);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public List<InboundLineDTO> findLinesByOrderId(int orderId) throws ClassNotFoundException, SQLException {
        List<InboundLineDTO> list = new ArrayList<>();
        String sql = "SELECT il.*, b.batchNumber, d.drugName FROM InboundLines il "
                + "LEFT JOIN Batches b ON il.batchId = b.batchId "
                + "LEFT JOIN Drugs d ON b.drugId = d.drugId WHERE il.orderId = ?";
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

    /** Cập nhật supplierId sau khi tạo NCC từ draft (trong transaction). */
    public boolean updateOrderSupplierId(int orderId, int supplierId, Connection conn) throws SQLException {
        String sql = "UPDATE InboundOrders SET supplierId=?, updatedAt=GETDATE() WHERE orderId=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, supplierId);
        ps.setInt(2, orderId);
        return ps.executeUpdate() > 0;
    }

    /** Cập nhật batchId sau khi tạo Batch từ draft (trong transaction). */
    public boolean updateLineBatchId(int lineId, int batchId, Connection conn) throws SQLException {
        String sql = "UPDATE InboundLines SET batchId=? WHERE lineId=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, batchId);
        ps.setInt(2, lineId);
        return ps.executeUpdate() > 0;
    }
}
