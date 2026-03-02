package com.pharmaledger.dao;

import com.pharmaledger.dto.BatchDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Batches table
 */
public class BatchDAO {

    private BatchDTO mapRow(ResultSet rs) throws SQLException {
        BatchDTO b = new BatchDTO();
        b.setBatchId(rs.getInt("batchId"));
        b.setDrugId(rs.getInt("drugId"));
        b.setBatchNumber(rs.getString("batchNumber"));
        b.setManufactureDate(rs.getDate("manufactureDate"));
        b.setExpiryDate(rs.getDate("expiryDate"));
        b.setInitialQuantity(rs.getInt("initialQuantity"));
        b.setCurrentQuantity(rs.getInt("currentQuantity"));
        b.setUnitPrice(rs.getBigDecimal("unitPrice"));
        b.setCreatedAt(rs.getTimestamp("createdAt"));
        b.setUpdatedAt(rs.getTimestamp("updatedAt"));
        // Joined fields (safe – check column existence)
        try {
            b.setDrugName(rs.getString("drugName"));
        } catch (SQLException ignored) {
        }
        try {
            b.setDrugCode(rs.getString("drugCode"));
        } catch (SQLException ignored) {
        }
        return b;
    }

    public List<BatchDTO> findAll() throws ClassNotFoundException, SQLException {
        List<BatchDTO> list = new ArrayList<>();
        String sql = "SELECT b.*, d.drugName, d.drugCode FROM Batches b "
                + "JOIN Drugs d ON b.drugId = d.drugId ORDER BY b.expiryDate";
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

    /** Lô chưa hết hạn (expiryDate >= hôm nay), dùng cho danh sách quản lý lô mặc định. */
    public List<BatchDTO> findAllNonExpired() throws ClassNotFoundException, SQLException {
        List<BatchDTO> list = new ArrayList<>();
        String sql = "SELECT b.*, d.drugName, d.drugCode FROM Batches b "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "WHERE b.expiryDate >= CAST(GETDATE() AS DATE) ORDER BY b.expiryDate";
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

    /** Chỉ lô đã hết hạn (expiryDate < hôm nay), dùng khi chọn "Xem chỉ lô đã hết hạn". */
    public List<BatchDTO> findAllExpired() throws ClassNotFoundException, SQLException {
        List<BatchDTO> list = new ArrayList<>();
        String sql = "SELECT b.*, d.drugName, d.drugCode FROM Batches b "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "WHERE b.expiryDate < CAST(GETDATE() AS DATE) ORDER BY b.expiryDate";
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

    public BatchDTO findById(int batchId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT b.*, d.drugName, d.drugCode FROM Batches b "
                + "JOIN Drugs d ON b.drugId = d.drugId WHERE b.batchId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, batchId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public List<BatchDTO> findByDrugId(int drugId) throws ClassNotFoundException, SQLException {
        List<BatchDTO> list = new ArrayList<>();
        String sql = "SELECT b.*, d.drugName, d.drugCode FROM Batches b "
                + "JOIN Drugs d ON b.drugId = d.drugId WHERE b.drugId = ? ORDER BY b.expiryDate";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, drugId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    /**
     * Tìm lô sắp hết hạn trong vòng N ngày
     */
    public List<BatchDTO> findNearExpiry(int days) throws ClassNotFoundException, SQLException {
        List<BatchDTO> list = new ArrayList<>();
        String sql = "SELECT b.*, d.drugName, d.drugCode FROM Batches b "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "WHERE b.expiryDate <= DATEADD(DAY, ?, GETDATE()) AND b.currentQuantity > 0 "
                + "ORDER BY b.expiryDate";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, days);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public boolean insert(BatchDTO b) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO Batches (drugId, batchNumber, manufactureDate, expiryDate, initialQuantity, currentQuantity, unitPrice) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, b.getDrugId());
            ps.setString(2, b.getBatchNumber());
            ps.setDate(3, b.getManufactureDate() != null ? new java.sql.Date(b.getManufactureDate().getTime()) : null);
            ps.setDate(4, new java.sql.Date(b.getExpiryDate().getTime()));
            ps.setInt(5, b.getInitialQuantity());
            ps.setInt(6, b.getInitialQuantity()); // currentQty = initialQty on create
            ps.setBigDecimal(7, b.getUnitPrice());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /** Insert và trả về batchId (identity). Dùng connection có sẵn cho transaction. */
    public int insertReturningId(BatchDTO b, Connection conn) throws SQLException {
        String sql = "INSERT INTO Batches (drugId, batchNumber, manufactureDate, expiryDate, initialQuantity, currentQuantity, unitPrice) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, b.getDrugId());
        ps.setString(2, b.getBatchNumber());
        ps.setDate(3, b.getManufactureDate() != null ? new java.sql.Date(b.getManufactureDate().getTime()) : null);
        ps.setDate(4, new java.sql.Date(b.getExpiryDate().getTime()));
        ps.setInt(5, b.getInitialQuantity());
        ps.setInt(6, b.getInitialQuantity());
        ps.setBigDecimal(7, b.getUnitPrice());
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        if (keys.next())
            return keys.getInt(1);
        return -1;
    }

    public boolean update(BatchDTO b) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE Batches SET drugId=?, batchNumber=?, manufactureDate=?, expiryDate=?, "
                + "initialQuantity=?, unitPrice=?, updatedAt=GETDATE() WHERE batchId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, b.getDrugId());
            ps.setString(2, b.getBatchNumber());
            ps.setDate(3, b.getManufactureDate() != null ? new java.sql.Date(b.getManufactureDate().getTime()) : null);
            ps.setDate(4, new java.sql.Date(b.getExpiryDate().getTime()));
            ps.setInt(5, b.getInitialQuantity());
            ps.setBigDecimal(6, b.getUnitPrice());
            ps.setInt(7, b.getBatchId());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean updateQuantity(int batchId, int newQty) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE Batches SET currentQuantity=?, updatedAt=GETDATE() WHERE batchId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, newQty);
            ps.setInt(2, batchId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /** findById overload dùng connection có sẵn (cho transaction) */
    public BatchDTO findById(int batchId, Connection conn) throws SQLException {
        String sql = "SELECT b.*, d.drugName, d.drugCode FROM Batches b "
                + "JOIN Drugs d ON b.drugId = d.drugId WHERE b.batchId = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, batchId);
        ResultSet rs = ps.executeQuery();
        if (rs.next())
            return mapRow(rs);
        return null;
    }

    /** updateQuantity overload dùng connection có sẵn (cho transaction) */
    public boolean updateQuantity(int batchId, int newQty, Connection conn) throws SQLException {
        String sql = "UPDATE Batches SET currentQuantity=?, updatedAt=GETDATE() WHERE batchId=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, newQty);
        ps.setInt(2, batchId);
        return ps.executeUpdate() > 0;
    }
}
