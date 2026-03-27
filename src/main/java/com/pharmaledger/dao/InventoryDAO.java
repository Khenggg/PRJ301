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
            ib.setDrugId(rs.getInt("drugId"));
        } catch (SQLException ignored) {
        }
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
            ib.setDaysToExpiry(rs.getInt("daysToExpiry"));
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
    @SuppressWarnings("unchecked")
    public List<InventoryBalanceDTO> search(String keyword) throws ClassNotFoundException, SQLException {
        java.util.Map<String, Object> r = searchAdvanced(keyword, null, null, null, 1, Integer.MAX_VALUE);
        return (List<InventoryBalanceDTO>) r.get("list");
    }

    /**
     * Tra cứu tồn kho nâng cao: keyword, locationId, maxDaysToExpiry, belowMinStock, pagination.
     * Returns Map: "list" -> List, "totalCount" -> Integer
     */
    public java.util.Map<String, Object> searchAdvanced(String keyword, Integer locationId,
            Integer maxDaysToExpiry, Boolean belowMinStock, int page, int pageSize)
            throws ClassNotFoundException, SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        StringBuilder where = new StringBuilder(" ib.quantity > 0 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            where.append(" AND (d.drugName LIKE ? OR d.drugCode LIKE ? OR d.activeIngredient LIKE ? OR b.batchNumber LIKE ?) ");
            String kw = "%" + keyword + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (locationId != null && locationId > 0) {
            where.append(" AND ib.locationId = ? ");
            params.add(locationId);
        }
        if (maxDaysToExpiry != null && maxDaysToExpiry > 0) {
            where.append(" AND b.expiryDate <= DATEADD(DAY, ?, GETDATE()) ");
            params.add(maxDaysToExpiry);
        }
        if (Boolean.TRUE.equals(belowMinStock)) {
            where.append(" AND ib.quantity < d.minStock ");
        }

        String baseSql = "SELECT ib.balanceId, ib.batchId, ib.locationId, ib.quantity, ib.updatedAt, "
                + "b.batchNumber, b.expiryDate, d.drugId, d.drugName, d.drugCode, l.locationName "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE " + where + " ORDER BY d.drugName, b.expiryDate";

        int totalCount = 0;
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();

            // Count total
            String countSql = "SELECT COUNT(*) FROM InventoryBalances ib "
                    + "JOIN Batches b ON ib.batchId = b.batchId JOIN Drugs d ON b.drugId = d.drugId "
                    + "JOIN InventoryLocations l ON ib.locationId = l.locationId WHERE " + where;
            PreparedStatement countPs = conn.prepareStatement(countSql);
            for (int i = 0; i < params.size(); i++) {
                countPs.setObject(i + 1, params.get(i));
            }
            ResultSet countRs = countPs.executeQuery();
            if (countRs.next()) totalCount = countRs.getInt(1);

            // Paginated query (SQL Server OFFSET/FETCH)
            int offset = (page - 1) * pageSize;
            String sql = baseSql + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
            PreparedStatement ps = conn.prepareStatement(sql);
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ps.setInt(params.size() + 1, offset);
            ps.setInt(params.size() + 2, pageSize);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }

        java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("list", list);
        result.put("totalCount", totalCount);
        return result;
    }

    /**
     * Tìm các lô sắp hết hạn trong N ngày còn tồn > 0.
     * Trả về daysToExpiry = DATEDIFF(day, GETDATE(), expiryDate), sắp xếp theo ưu tiên (cận hạn nhất trước).
     */
    public List<InventoryBalanceDTO> findNearExpiry(int days) throws ClassNotFoundException, SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        String sql = "SELECT ib.balanceId, ib.batchId, ib.locationId, ib.quantity, ib.updatedAt, "
                + "b.batchNumber, b.expiryDate, d.drugId, d.drugName, d.drugCode, l.locationName, "
                + "DATEDIFF(DAY, GETDATE(), b.expiryDate) AS daysToExpiry "
                + "FROM InventoryBalances ib "
                + "JOIN Batches b ON ib.batchId = b.batchId "
                + "JOIN Drugs d ON b.drugId = d.drugId "
                + "JOIN InventoryLocations l ON ib.locationId = l.locationId "
                + "WHERE b.expiryDate <= DATEADD(DAY, ?, GETDATE()) AND ib.quantity > 0 "
                + "ORDER BY b.expiryDate ASC";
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
                + "b.batchNumber, b.expiryDate, d.drugId, d.drugName, d.drugCode, l.locationName "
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

    /**
     * Transfer stock from one InventoryBalance row to another location (same batch).
     * Uses a single transaction connection.
     */
    public boolean transfer(int sourceBalanceId, int targetLocationId, int quantity, Connection conn)
            throws SQLException {
        // Lock source row
        String selectSql = "SELECT batchId, locationId, quantity FROM InventoryBalances WITH (UPDLOCK, ROWLOCK) WHERE balanceId = ?";
        PreparedStatement sel = conn.prepareStatement(selectSql);
        sel.setInt(1, sourceBalanceId);
        ResultSet rs = sel.executeQuery();
        if (!rs.next()) return false;

        int batchId = rs.getInt("batchId");
        int sourceLocationId = rs.getInt("locationId");
        int currentQty = rs.getInt("quantity");
        if (quantity <= 0 || currentQty < quantity) return false;
        if (sourceLocationId == targetLocationId) return false;

        // Deduct from source
        String updSrc = "UPDATE InventoryBalances SET quantity = quantity - ?, updatedAt=GETDATE() WHERE balanceId = ?";
        PreparedStatement ps1 = conn.prepareStatement(updSrc);
        ps1.setInt(1, quantity);
        ps1.setInt(2, sourceBalanceId);
        if (ps1.executeUpdate() <= 0) return false;

        // Add to target (upsert on batch+location)
        return upsertBalance(batchId, targetLocationId, quantity, conn);
    }
}
