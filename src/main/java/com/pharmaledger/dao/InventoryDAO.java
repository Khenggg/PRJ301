package com.pharmaledger.dao;

import com.pharmaledger.dto.InventoryBalanceDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for InventoryBalances table
 */
public class InventoryDAO {

    private InventoryBalanceDTO mapRow(ResultSet rs) throws SQLException {
        InventoryBalanceDTO ib = new InventoryBalanceDTO();
        ib.setBalanceId(rs.getInt("balanceId"));
        ib.setBatchId(rs.getInt("batchId"));
        ib.setLocationId(rs.getInt("locationId"));
        ib.setQuantity(rs.getInt("quantity"));
        ib.setUpdatedAt(rs.getTimestamp("updatedAt"));
        try {
            ib.setBatchNumber(rs.getString("batchNumber"));
        } catch (SQLException ignored) {
        }
        try {
            ib.setDrugName(rs.getString("drugName"));
        } catch (SQLException ignored) {
        }
        try {
            ib.setDrugCode(rs.getString("drugCode"));
        } catch (SQLException ignored) {
        }
        try {
            ib.setLocationName(rs.getString("locationName"));
        } catch (SQLException ignored) {
        }
        try {
            ib.setExpiryDate(rs.getDate("expiryDate"));
        } catch (SQLException ignored) {
        }
        return ib;
    }

    /**
     * Dashboard: trả về tổng tồn kho theo từng thuốc
     */
    public List<InventoryBalanceDTO> getDashboardSummary() throws ClassNotFoundException, SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        String sql = "SELECT ib.balanceId, ib.batchId, ib.locationId, ib.quantity, ib.updatedAt, "
                + "b.batchNumber, b.expiryDate, d.drugName, d.drugCode, l.locationName "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE ib.quantity > 0 "
                + "ORDER BY d.drugName, b.expiryDate";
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

    /**
     * Tra cứu tồn kho theo keyword (tên thuốc / mã lô)
     */
    public List<InventoryBalanceDTO> search(String keyword) throws ClassNotFoundException, SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        String sql = "SELECT ib.balanceId, ib.batchId, ib.locationId, ib.quantity, ib.updatedAt, "
                + "b.batchNumber, b.expiryDate, d.drugName, d.drugCode, l.locationName "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE d.drugName LIKE ? OR d.drugCode LIKE ? OR b.batchNumber LIKE ? "
                + "ORDER BY d.drugName";
        String kw = "%" + keyword + "%";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    /**
     * Tìm các lô sắp hết hạn trong N ngày còn tồn > 0
     */
    public List<InventoryBalanceDTO> findNearExpiry(int days) throws ClassNotFoundException, SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        String sql = "SELECT ib.balanceId, ib.batchId, ib.locationId, ib.quantity, ib.updatedAt, "
                + "b.batchNumber, b.expiryDate, d.drugName, d.drugCode, l.locationName "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE b.expiryDate <= DATEADD(DAY, ?, GETDATE()) AND ib.quantity > 0 "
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

    /**
     * Tìm tồn kho thấp hơn minStock
     */
    public List<InventoryBalanceDTO> findLowStock() throws ClassNotFoundException, SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        String sql = "SELECT ib.balanceId, ib.batchId, ib.locationId, ib.quantity, ib.updatedAt, "
                + "b.batchNumber, b.expiryDate, d.drugName, d.drugCode, l.locationName "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE ib.quantity < d.minStock "
                + "ORDER BY ib.quantity";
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

    public InventoryBalanceDTO findByBatchAndLocation(int batchId, int locationId)
            throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM InventoryBalances WHERE batchId = ? AND locationId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, batchId);
            ps.setInt(2, locationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    /**
     * Upsert tồn kho (thêm mới nếu chưa có, cộng dồn nếu đã có)
     */
    public boolean upsertBalance(int batchId, int locationId, int delta)
            throws ClassNotFoundException, SQLException {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            return upsertBalance(batchId, locationId, delta, conn);
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /**
     * Overload dùng connection có sẵn (cho transaction)
     */
    public boolean upsertBalance(int batchId, int locationId, int delta, Connection conn)
            throws SQLException {
        String checkSql = "SELECT balanceId, quantity FROM InventoryBalances WHERE batchId=? AND locationId=?";
        PreparedStatement check = conn.prepareStatement(checkSql);
        check.setInt(1, batchId);
        check.setInt(2, locationId);
        ResultSet rs = check.executeQuery();
        if (rs.next()) {
            int current = rs.getInt("quantity");
            String updateSql = "UPDATE InventoryBalances SET quantity=?, updatedAt=GETDATE() WHERE batchId=? AND locationId=?";
            PreparedStatement upd = conn.prepareStatement(updateSql);
            upd.setInt(1, current + delta);
            upd.setInt(2, batchId);
            upd.setInt(3, locationId);
            return upd.executeUpdate() > 0;
        } else {
            String insertSql = "INSERT INTO InventoryBalances (batchId, locationId, quantity) VALUES (?,?,?)";
            PreparedStatement ins = conn.prepareStatement(insertSql);
            ins.setInt(1, batchId);
            ins.setInt(2, locationId);
            ins.setInt(3, delta);
            return ins.executeUpdate() > 0;
        }
    }
}
