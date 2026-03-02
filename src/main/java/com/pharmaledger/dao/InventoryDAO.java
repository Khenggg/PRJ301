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
        try {
            ib.setDaysRemaining(rs.getInt("daysRemaining"));
        } catch (SQLException ignored) {
        }
        try {
            ib.setMinStock(rs.getInt("minStock"));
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
                + "WHERE ib.quantity > 0 AND b.expiryDate >= CAST(GETDATE() AS DATE) "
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
     * Tổng số lượng tồn còn hạn theo thuốc (chỉ lô có expiryDate >= hôm nay).
     */
    public int sumQuantityInStockByDrugId(int drugId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT ISNULL(SUM(ib.quantity), 0) AS total FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "WHERE b.drugId = ? AND b.expiryDate >= CAST(GETDATE() AS DATE)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, drugId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        }
    }

    /**
     * Tồn kho có số lượng > 0, sắp xếp theo expiryDate tăng dần (FIFO cho phiếu xuất).
     */
    public List<InventoryBalanceDTO> findBalancesWithStockOrderedByExpiry() throws ClassNotFoundException, SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        String sql = "SELECT ib.balanceId, ib.batchId, ib.locationId, ib.quantity, ib.updatedAt, "
                + "b.batchNumber, b.expiryDate, d.drugName, d.drugCode, l.locationName "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE ib.quantity > 0 AND b.expiryDate >= CAST(GETDATE() AS DATE) "
                + "ORDER BY b.expiryDate ASC";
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
     * Kiểm tra FIFO: có tồn tại lô cùng thuốc (drugId), hạn sử dụng sớm hơn expiryDate, còn tồn > 0, và chưa hết hạn.
     * Chỉ tính lô còn hạn (expiryDate >= hôm nay); lô đã hết hạn không bắt buộc xuất trước.
     */
    public boolean hasOlderBatchWithStock(int drugId, java.util.Date expiryDate) throws ClassNotFoundException, SQLException {
        if (expiryDate == null) return false;
        String sql = "SELECT 1 FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "WHERE b.drugId = ? AND b.expiryDate < ? AND b.expiryDate >= CAST(GETDATE() AS DATE) AND ib.quantity > 0";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, drugId);
            ps.setDate(2, new java.sql.Date(expiryDate.getTime()));
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } finally {
            DBUtils.closeConnection(conn);
        }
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
     * Tìm các lô sắp hết hạn trong N ngày (từ hôm nay đến hôm nay+N), còn tồn > 0. Loại trừ lô đã qua ngày hết hạn.
     */
    public List<InventoryBalanceDTO> findNearExpiry(int days) throws ClassNotFoundException, SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        String sql = "SELECT ib.balanceId, ib.batchId, ib.locationId, ib.quantity, ib.updatedAt, "
                + "b.batchNumber, b.expiryDate, d.drugName, d.drugCode, l.locationName, "
                + "DATEDIFF(DAY, CAST(GETDATE() AS DATE), b.expiryDate) AS daysRemaining "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE b.expiryDate >= CAST(GETDATE() AS DATE) "
                + "AND b.expiryDate <= DATEADD(DAY, ?, CAST(GETDATE() AS DATE)) AND ib.quantity > 0 "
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
                + "b.batchNumber, b.expiryDate, d.drugName, d.drugCode, l.locationName, d.minStock "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE ib.quantity < d.minStock AND b.expiryDate >= CAST(GETDATE() AS DATE) "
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

    /**
     * Lấy tất cả dòng tồn kho theo batchId (để hiển thị/chỉnh sửa vị trí trong form lô).
     */
    public List<InventoryBalanceDTO> findByBatchId(int batchId) throws ClassNotFoundException, SQLException {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            return findByBatchId(batchId, conn);
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /** Overload dùng connection có sẵn (trong transaction). */
    public List<InventoryBalanceDTO> findByBatchId(int batchId, Connection conn) throws SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        String sql = "SELECT ib.balanceId, ib.batchId, ib.locationId, ib.quantity, ib.updatedAt, l.locationName "
                + "FROM InventoryBalances ib "
                + "LEFT JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE ib.batchId = ? ORDER BY ib.balanceId";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, batchId);
        ResultSet rs = ps.executeQuery();
        while (rs.next())
            list.add(mapRow(rs));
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

    /** Overload dùng connection có sẵn (trong transaction). */
    public InventoryBalanceDTO findByBatchAndLocation(int batchId, int locationId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM InventoryBalances WHERE batchId = ? AND locationId = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, batchId);
        ps.setInt(2, locationId);
        ResultSet rs = ps.executeQuery();
        if (rs.next())
            return mapRow(rs);
        return null;
    }

    /**
     * Cập nhật locationId và quantity của một dòng InventoryBalances (form sửa lô).
     */
    public boolean updateBalance(int balanceId, int locationId, int quantity) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE InventoryBalances SET locationId=?, quantity=?, updatedAt=GETDATE() WHERE balanceId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, locationId);
            ps.setInt(2, quantity);
            ps.setInt(3, balanceId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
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
