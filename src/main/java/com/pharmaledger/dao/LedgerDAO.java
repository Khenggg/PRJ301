package com.pharmaledger.dao;

import com.pharmaledger.dto.StockLedgerDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Data Access Object for StockLedger table (audit trail)
 */
public class LedgerDAO {

    private StockLedgerDTO mapRow(ResultSet rs) throws SQLException {
        StockLedgerDTO sl = new StockLedgerDTO();
        sl.setLedgerId(rs.getInt("ledgerId"));
        sl.setDrugId(rs.getInt("drugId"));
        int batchId = rs.getInt("batchId");
        if (!rs.wasNull())
            sl.setBatchId(batchId);
        int locationId = rs.getInt("locationId");
        if (!rs.wasNull())
            sl.setLocationId(locationId);
        sl.setTransactionType(rs.getString("transactionType"));
        sl.setQuantity(rs.getInt("quantity"));
        int balBefore = rs.getInt("balanceBefore");
        if (!rs.wasNull())
            sl.setBalanceBefore(balBefore);
        int balAfter = rs.getInt("balanceAfter");
        if (!rs.wasNull())
            sl.setBalanceAfter(balAfter);
        sl.setReferenceType(rs.getString("referenceType"));
        int refId = rs.getInt("referenceId");
        if (!rs.wasNull())
            sl.setReferenceId(refId);
        sl.setReason(rs.getString("reason"));
        sl.setUserId(rs.getInt("userId"));
        sl.setTransactionDate(rs.getTimestamp("transactionDate"));
        try {
            sl.setDrugName(rs.getString("drugName"));
        } catch (SQLException ignored) {
        }
        try {
            sl.setDrugCode(rs.getString("drugCode"));
        } catch (SQLException ignored) {
        }
        try {
            sl.setBatchNumber(rs.getString("batchNumber"));
        } catch (SQLException ignored) {
        }
        try {
            sl.setLocationName(rs.getString("locationName"));
        } catch (SQLException ignored) {
        }
        try {
            sl.setUserName(rs.getString("userName"));
        } catch (SQLException ignored) {
        }
        return sl;
    }

    private static final String JOIN_SQL = "SELECT sl.*, d.drugName, d.drugCode, b.batchNumber, l.locationName, u.fullname AS userName "
            + "FROM StockLedger sl "
            + "JOIN Drugs d ON sl.drugId = d.drugId "
            + "LEFT JOIN Batches b ON sl.batchId = b.batchId "
            + "LEFT JOIN InventoryLocations l ON sl.locationId = l.locationId "
            + "JOIN Users u ON sl.userId = u.userId ";

    public List<StockLedgerDTO> findAll() throws ClassNotFoundException, SQLException {
        List<StockLedgerDTO> list = new ArrayList<>();
        String sql = JOIN_SQL + "ORDER BY sl.transactionDate DESC";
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

    public StockLedgerDTO findById(int ledgerId) throws ClassNotFoundException, SQLException {
        String sql = JOIN_SQL + "WHERE sl.ledgerId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, ledgerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public List<StockLedgerDTO> findByDrugId(int drugId) throws ClassNotFoundException, SQLException {
        List<StockLedgerDTO> list = new ArrayList<>();
        String sql = JOIN_SQL + "WHERE sl.drugId = ? ORDER BY sl.transactionDate DESC";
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

    public List<StockLedgerDTO> findByDateRange(Date fromDate, Date toDate)
            throws ClassNotFoundException, SQLException {
        return search(null, null, null, fromDate, toDate);
    }

    /**
     * Search ledger by drugId, userId, transactionType, fromDate, toDate (any combo).
     */
    public List<StockLedgerDTO> search(Integer drugId, Integer userId, String transactionType,
            Date fromDate, Date toDate) throws ClassNotFoundException, SQLException {
        List<StockLedgerDTO> list = new ArrayList<>();
        StringBuilder where = new StringBuilder(" 1=1 ");
        List<Object> params = new ArrayList<>();

        if (drugId != null && drugId > 0) {
            where.append(" AND sl.drugId = ? ");
            params.add(drugId);
        }
        if (userId != null && userId > 0) {
            where.append(" AND sl.userId = ? ");
            params.add(userId);
        }
        if (transactionType != null && !transactionType.isEmpty()) {
            where.append(" AND sl.transactionType = ? ");
            params.add(transactionType);
        }
        if (fromDate != null) {
            where.append(" AND sl.transactionDate >= ? ");
            params.add(new Timestamp(fromDate.getTime()));
        }
        if (toDate != null) {
            where.append(" AND sl.transactionDate <= ? ");
            params.add(new Timestamp(toDate.getTime()));
        }

        String sql = JOIN_SQL + "WHERE " + where + " ORDER BY sl.transactionDate DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public int insert(StockLedgerDTO sl) throws ClassNotFoundException, SQLException {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            return insert(sl, conn);
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /** insert overload dùng connection có sẵn (cho transaction). Returns generated ledgerId or -1. */
    public int insert(StockLedgerDTO sl, Connection conn) throws SQLException {
        String sql = "INSERT INTO StockLedger (drugId, batchId, locationId, transactionType, quantity, "
                + "balanceBefore, balanceAfter, referenceType, referenceId, reason, userId) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, sl.getDrugId());
        if (sl.getBatchId() != null)
            ps.setInt(2, sl.getBatchId());
        else
            ps.setNull(2, Types.INTEGER);
        if (sl.getLocationId() != null)
            ps.setInt(3, sl.getLocationId());
        else
            ps.setNull(3, Types.INTEGER);
        ps.setString(4, sl.getTransactionType());
        ps.setInt(5, sl.getQuantity());
        if (sl.getBalanceBefore() != null)
            ps.setInt(6, sl.getBalanceBefore());
        else
            ps.setNull(6, Types.INTEGER);
        if (sl.getBalanceAfter() != null)
            ps.setInt(7, sl.getBalanceAfter());
        else
            ps.setNull(7, Types.INTEGER);
        ps.setString(8, sl.getReferenceType());
        if (sl.getReferenceId() != null)
            ps.setInt(9, sl.getReferenceId());
        else
            ps.setNull(9, Types.INTEGER);
        ps.setString(10, sl.getReason());
        ps.setInt(11, sl.getUserId());
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        if (keys != null && keys.next())
            return keys.getInt(1);
        return -1;
    }

    /**
     * Simple anomaly detection for consumption spikes.
     * Returns rows: drugId, recentQty, baselineAvg, baselineStd, zScore.
     */
    public List<Map<String, Object>> findAnomalousConsumption(int recentDays, int baselineDays, double zThreshold)
            throws ClassNotFoundException, SQLException {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql =
                "WITH base AS ( " +
                "  SELECT drugId, CAST(transactionDate AS DATE) AS TxDay, SUM(ABS(quantity)) AS DayQty " +
                "  FROM StockLedger " +
                "  WHERE transactionType='OUTBOUND' " +
                "    AND transactionDate >= DATEADD(DAY, -?, GETDATE()) " +
                "  GROUP BY drugId, CAST(transactionDate AS DATE) " +
                "), recent AS ( " +
                "  SELECT drugId, SUM(DayQty) AS RecentQty " +
                "  FROM base WHERE TxDay >= CAST(DATEADD(DAY, -?, GETDATE()) AS DATE) GROUP BY drugId " +
                "), stats AS ( " +
                "  SELECT drugId, AVG(CAST(DayQty AS FLOAT)) AS BaselineAvg, " +
                "         STDEV(CAST(DayQty AS FLOAT)) AS BaselineStd " +
                "  FROM base WHERE TxDay < CAST(DATEADD(DAY, -?, GETDATE()) AS DATE) GROUP BY drugId " +
                ") " +
                "SELECT r.drugId, r.RecentQty, s.BaselineAvg, s.BaselineStd, " +
                "       CASE WHEN s.BaselineStd IS NULL OR s.BaselineStd = 0 THEN NULL " +
                "            ELSE (r.RecentQty - (s.BaselineAvg * ?)) / s.BaselineStd END AS ZScore " +
                "FROM recent r JOIN stats s ON r.drugId = s.drugId " +
                "WHERE s.BaselineAvg IS NOT NULL " +
                "  AND (s.BaselineStd IS NOT NULL AND s.BaselineStd > 0) " +
                "  AND ((r.RecentQty - (s.BaselineAvg * ?)) / s.BaselineStd) >= ? " +
                "ORDER BY ZScore DESC";

        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, Math.max(baselineDays, recentDays) + 1);
            ps.setInt(2, recentDays);
            ps.setInt(3, recentDays);
            ps.setInt(4, recentDays);
            ps.setInt(5, recentDays);
            ps.setDouble(6, zThreshold);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("drugId", rs.getInt("drugId"));
                row.put("recentQty", rs.getInt("RecentQty"));
                row.put("baselineAvg", rs.getDouble("BaselineAvg"));
                row.put("baselineStd", rs.getDouble("BaselineStd"));
                row.put("zScore", rs.getDouble("ZScore"));
                result.add(row);
            }
        } finally {
            DBUtils.closeConnection(conn);
        }
        return result;
    }
}
