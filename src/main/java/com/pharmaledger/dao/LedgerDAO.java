package com.pharmaledger.dao;

import com.pharmaledger.dto.StockLedgerDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
        List<StockLedgerDTO> list = new ArrayList<>();
        String sql = JOIN_SQL + "WHERE sl.transactionDate BETWEEN ? AND ? ORDER BY sl.transactionDate DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setTimestamp(1, new Timestamp(fromDate.getTime()));
            ps.setTimestamp(2, new Timestamp(toDate.getTime()));
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public boolean insert(StockLedgerDTO sl) throws ClassNotFoundException, SQLException {
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            return insert(sl, conn);
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /** insert overload dùng connection có sẵn (cho transaction) */
    public boolean insert(StockLedgerDTO sl, Connection conn) throws SQLException {
        String sql = "INSERT INTO StockLedger (drugId, batchId, locationId, transactionType, quantity, "
                + "balanceBefore, balanceAfter, referenceType, referenceId, reason, userId) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        PreparedStatement ps = conn.prepareStatement(sql);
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
        return ps.executeUpdate() > 0;
    }

    /**
     * Lấy tổng lượng xuất (OUTBOUND) theo ngày cho một thuốc, N ngày gần nhất.
     * Dùng cho input dự báo Gemini.
     */
    public List<Map<String, Object>> getOutboundDailyByDrug(int drugId, int lastDays)
            throws ClassNotFoundException, SQLException {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT CAST(sl.transactionDate AS DATE) AS txDate, SUM(ABS(sl.quantity)) AS qty "
                + "FROM StockLedger sl "
                + "WHERE sl.drugId = ? AND sl.transactionType = 'OUTBOUND' "
                + "  AND sl.transactionDate >= DATEADD(DAY, -?, CAST(GETDATE() AS DATE)) "
                + "GROUP BY CAST(sl.transactionDate AS DATE) "
                + "ORDER BY txDate ASC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, drugId);
            ps.setInt(2, lastDays);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("date", rs.getDate("txDate").toString());
                row.put("quantity", rs.getInt("qty"));
                result.add(row);
            }
        } finally {
            DBUtils.closeConnection(conn);
        }
        return result;
    }
}
