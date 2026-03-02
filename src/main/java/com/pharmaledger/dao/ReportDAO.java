package com.pharmaledger.dao;

import com.pharmaledger.utils.DBUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ReportDAO – tách biệt SQL báo cáo ra khỏi ReportController.
 * Tương thích Java 8 (pom.xml target=1.8).
 */
public class ReportDAO {

    // ================================================================
    // 1. Báo cáo Stockout Risk
    // ================================================================
    public List<Map<String, Object>> getStockoutRisk() throws SQLException {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT d.drugId, d.drugCode, d.drugName, d.unit," +
                "  ISNULL(SUM(ib.quantity), 0) AS CurrentStock," +
                "  ISNULL(SUM(sl_out.OutQty), 0) / 30.0 AS AvgDailyUsage," +
                "  CASE WHEN ISNULL(SUM(sl_out.OutQty),0) = 0 THEN 9999" +
                "       ELSE ISNULL(SUM(ib.quantity),0) * 30.0" +
                "            / ISNULL(SUM(sl_out.OutQty),1) END AS DaysOfStock" +
                " FROM Drugs d" +
                " LEFT JOIN Batches b  ON d.drugId = b.drugId" +
                " LEFT JOIN InventoryBalances ib ON b.batchId = ib.batchId AND ib.quantity > 0" +
                " LEFT JOIN (" +
                "   SELECT drugId, SUM(ABS(quantity)) AS OutQty FROM StockLedger" +
                "   WHERE transactionType = 'OUTBOUND'" +
                "     AND transactionDate >= DATEADD(DAY,-30,GETDATE())" +
                "   GROUP BY drugId" +
                " ) sl_out ON d.drugId = sl_out.drugId" +
                " WHERE d.isActive = 1" +
                " GROUP BY d.drugId, d.drugCode, d.drugName, d.unit, d.minStock" +
                " HAVING ISNULL(SUM(ib.quantity),0) < d.minStock" +
                "    OR (ISNULL(SUM(sl_out.OutQty),0) > 0" +
                "       AND ISNULL(SUM(ib.quantity),0)*30.0/ISNULL(SUM(sl_out.OutQty),1) < 14)" +
                " ORDER BY DaysOfStock ASC";

        try (Connection cn = DBUtils.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("drugId", rs.getInt("DrugId"));
                row.put("drugCode", rs.getString("DrugCode"));
                row.put("drugName", rs.getString("DrugName"));
                row.put("unit", rs.getString("Unit"));
                row.put("currentStock", rs.getInt("CurrentStock"));
                double avg = rs.getDouble("AvgDailyUsage");
                row.put("avgDailyUsage", String.format("%.1f", avg));
                double days = rs.getDouble("DaysOfStock");
                row.put("daysOfStock", days >= 9999 ? "∞" : String.format("%.0f", days));
                row.put("priority", days < 3 ? "CRITICAL" : days < 7 ? "HIGH" : "MEDIUM");
                result.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        }
        catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new SQLException("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
        }
        return result;
    }

    // ================================================================
    // 2. Báo cáo Expiry Waste
    // ================================================================
    public List<Map<String, Object>> getExpiryWaste(Date fromDate, Date toDate) throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT d.DrugName, b.BatchNumber, b.ExpiryDate," +
                "  ABS(sl.Quantity) AS Quantity, b.UnitPrice," +
                "  ABS(sl.Quantity) * ISNULL(b.UnitPrice,0) AS TotalValue, sl.Reason" +
                " FROM StockLedger sl" +
                " JOIN Batches b ON sl.BatchId = b.BatchId" +
                " JOIN Drugs d   ON b.DrugId   = d.DrugId" +
                " WHERE sl.TransactionType = 'EXPIRED'" +
                "   AND (? IS NULL OR sl.TransactionDate >= ?)" +
                "   AND (? IS NULL OR sl.TransactionDate <= ?)" +
                " ORDER BY sl.TransactionDate DESC";

        try (Connection cn = DBUtils.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, fromDate);
            ps.setDate(2, fromDate);
            ps.setDate(3, toDate);
            ps.setDate(4, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("drugName", rs.getString("DrugName"));
                    row.put("batchNumber", rs.getString("BatchNumber"));
                    row.put("expiryDate", rs.getDate("ExpiryDate"));
                    row.put("quantity", rs.getInt("Quantity"));
                    row.put("unitPrice", rs.getBigDecimal("UnitPrice"));
                    row.put("totalValue", rs.getBigDecimal("TotalValue"));
                    row.put("reason", rs.getString("Reason"));
                    result.add(row);
                }
            }
        }
        return result;
    }

    // ================================================================
    // 3. Báo cáo Forecast Quality (MAPE)
    // ================================================================
    public List<Map<String, Object>> getForecastQuality() throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT d.drugName, fs.modelName, fp.forecastDate," +
                "  fp.predictedQuantity AS PredictedQty, ISNULL(actual.ActualQty,0) AS ActualQty," +
                "  CASE WHEN ISNULL(actual.ActualQty,0) = 0 THEN NULL" +
                "       ELSE ROUND(ABS(fp.predictedQuantity - ISNULL(actual.ActualQty,0))" +
                "                  * 100.0 / ISNULL(actual.ActualQty,1), 1) END AS MapeVal" +
                " FROM ForecastPoints fp" +
                " JOIN ForecastSeries fs ON fp.seriesId = fs.seriesId" +
                " JOIN Drugs d           ON fs.drugId  = d.drugId" +
                " LEFT JOIN (" +
                "   SELECT drugId, CAST(transactionDate AS DATE) AS TxDay," +
                "          SUM(ABS(quantity)) AS ActualQty" +
                "   FROM StockLedger WHERE transactionType='OUTBOUND'" +
                "   GROUP BY drugId, CAST(transactionDate AS DATE)" +
                " ) actual ON fs.drugId = actual.drugId AND fp.forecastDate = actual.TxDay" +
                " WHERE fp.forecastDate < CAST(GETDATE() AS DATE)" +
                " ORDER BY fp.forecastDate DESC";

        try (Connection cn = DBUtils.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("drugName", rs.getString("DrugName"));
                row.put("modelName", rs.getString("ModelName"));
                row.put("forecastDate", rs.getDate("ForecastDate"));
                row.put("predictedQty", rs.getInt("PredictedQty"));
                row.put("actualQty", rs.getInt("ActualQty"));
                Object mape = rs.getObject("MapeVal");
                row.put("mapeVal", mape != null ? mape : "N/A");
                result.add(row);
            }
        }
        return result;
    }

    // ================================================================
    // 4. Báo cáo Alert Quality
    // ================================================================
    public List<Map<String, Object>> getAlertQuality() throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT ar.ruleType," +
                "  COUNT(*) AS Total," +
                "  SUM(CASE WHEN ae.status='ACKNOWLEDGED' THEN 1 ELSE 0 END) AS Acked," +
                "  SUM(CASE WHEN ae.status='RESOLVED'     THEN 1 ELSE 0 END) AS Resolved," +
                "  SUM(CASE WHEN ae.status='OPEN'         THEN 1 ELSE 0 END) AS Open," +
                "  ROUND(AVG(CASE WHEN ae.resolvedAt IS NOT NULL" +
                "    THEN CAST(DATEDIFF(HOUR, ae.triggeredAt, ae.resolvedAt) AS FLOAT) END),1)" +
                "    AS AvgResolutionHours," +
                "  ROUND(SUM(CASE WHEN ae.status='RESOLVED' THEN 1.0 ELSE 0 END)*100/COUNT(*),1)" +
                "    AS ResolutionRate" +
                " FROM AlertEvents ae" +
                " JOIN AlertRules ar ON ae.ruleId = ar.ruleId" +
                " GROUP BY ar.ruleType" +
                " ORDER BY Total DESC";

        try (Connection cn = DBUtils.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("ruleType", rs.getString("RuleType"));
                row.put("total", rs.getInt("Total"));
                row.put("acked", rs.getInt("Acked"));
                row.put("resolved", rs.getInt("Resolved"));
                row.put("open", rs.getInt("Open"));
                row.put("avgResolutionHours", rs.getObject("AvgResolutionHours"));
                row.put("resolutionRate", rs.getObject("ResolutionRate"));
                result.add(row);
            }
        }
        return result;
    }

    // ================================================================
    // 5. Báo cáo Ops Latency – phiếu nhập
    // ================================================================
    public List<Map<String, Object>> getInboundLatency() throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT TOP 20 io.orderCode, io.orderDate, io.receivedDate AS approvedDate," +
                "  DATEDIFF(HOUR, io.orderDate, io.receivedDate) AS LatencyHours" +
                " FROM InboundOrders io" +
                " WHERE io.status='APPROVED' AND io.receivedDate IS NOT NULL" +
                " ORDER BY io.receivedDate DESC";

        try (Connection cn = DBUtils.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("orderCode", rs.getString("OrderCode"));
                row.put("orderDate", rs.getTimestamp("OrderDate"));
                row.put("approvedDate", rs.getTimestamp("ApprovedDate"));
                row.put("latencyHours", rs.getInt("LatencyHours"));
                result.add(row);
            }
        }
        return result;
    }

    // ================================================================
    // 6. Báo cáo Ops Latency – Case
    // ================================================================
    public List<Map<String, Object>> getCaseLatency() throws SQLException, ClassNotFoundException {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT TOP 20 ct.caseId, ct.caseCode AS title, ct.createdAt, ct.closedAt," +
                "  DATEDIFF(HOUR, ct.createdAt, ct.closedAt) AS LatencyHours" +
                " FROM CaseTickets ct" +
                " WHERE ct.status='CLOSED' AND ct.closedAt IS NOT NULL" +
                " ORDER BY ct.closedAt DESC";

        try (Connection cn = DBUtils.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("caseId", rs.getInt("CaseId"));
                row.put("title", rs.getString("Title"));
                row.put("createdAt", rs.getTimestamp("CreatedAt"));
                row.put("closedAt", rs.getTimestamp("ClosedAt"));
                row.put("latencyHours", rs.getInt("LatencyHours"));
                result.add(row);
            }
        }
        return result;
    }
}
