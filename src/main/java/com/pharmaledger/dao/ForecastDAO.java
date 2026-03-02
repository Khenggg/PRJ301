package com.pharmaledger.dao;

import com.pharmaledger.dto.ForecastPointDTO;
import com.pharmaledger.dto.ForecastSeriesDTO;
import com.pharmaledger.dto.InventoryBalanceDTO;
import com.pharmaledger.utils.DBUtils;

import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for ForecastSeries and ForecastPoints tables
 */
public class ForecastDAO {

    private ForecastSeriesDTO mapSeries(ResultSet rs) throws SQLException {
        ForecastSeriesDTO s = new ForecastSeriesDTO();
        s.setSeriesId(rs.getInt("seriesId"));
        s.setDrugId(rs.getInt("drugId"));
        s.setForecastType(rs.getString("forecastType"));
        s.setModelName(rs.getString("modelName"));
        s.setHorizonDays(rs.getInt("horizonDays"));
        s.setCreatedAt(rs.getTimestamp("createdAt"));
        try {
            s.setDrugName(rs.getString("drugName"));
        } catch (SQLException ignored) {
        }
        try {
            s.setDrugCode(rs.getString("drugCode"));
        } catch (SQLException ignored) {
        }
        return s;
    }

    private ForecastPointDTO mapPoint(ResultSet rs) throws SQLException {
        ForecastPointDTO p = new ForecastPointDTO();
        p.setPointId(rs.getInt("pointId"));
        p.setSeriesId(rs.getInt("seriesId"));
        p.setForecastDate(rs.getDate("forecastDate"));
        p.setPredictedQuantity(rs.getBigDecimal("predictedQuantity"));
        p.setLowerBound(rs.getBigDecimal("lowerBound"));
        p.setUpperBound(rs.getBigDecimal("upperBound"));
        p.setConfidence(rs.getBigDecimal("confidence"));
        return p;
    }

    // ===================== SERIES =====================

    public List<ForecastSeriesDTO> findAllSeries() throws ClassNotFoundException, SQLException {
        List<ForecastSeriesDTO> list = new ArrayList<>();
        String sql = "SELECT fs.*, d.drugName, d.drugCode FROM ForecastSeries fs "
                + "JOIN Drugs d ON fs.drugId = d.drugId ORDER BY fs.createdAt DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next())
                list.add(mapSeries(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public List<ForecastSeriesDTO> findSeriesByDrugId(int drugId) throws ClassNotFoundException, SQLException {
        List<ForecastSeriesDTO> list = new ArrayList<>();
        String sql = "SELECT fs.*, d.drugName, d.drugCode FROM ForecastSeries fs "
                + "JOIN Drugs d ON fs.drugId = d.drugId WHERE fs.drugId = ? ORDER BY fs.createdAt DESC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, drugId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapSeries(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public ForecastSeriesDTO findSeriesById(int seriesId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT fs.*, d.drugName, d.drugCode FROM ForecastSeries fs "
                + "JOIN Drugs d ON fs.drugId = d.drugId WHERE fs.seriesId = ?";
        ForecastSeriesDTO series = null;
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, seriesId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                series = mapSeries(rs);
        } finally {
            DBUtils.closeConnection(conn); // close before loading points
        }
        // Load points after closing connection to avoid nesting
        if (series != null)
            series.setPoints(findPointsBySeriesId(seriesId));
        return series;
    }

    public int insertSeries(ForecastSeriesDTO s) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO ForecastSeries (drugId, forecastType, modelName, horizonDays) VALUES (?,?,?,?)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, s.getDrugId());
            ps.setString(2, s.getForecastType() != null ? s.getForecastType() : "WEEKLY");
            ps.setString(3, s.getModelName());
            ps.setInt(4, s.getHorizonDays() > 0 ? s.getHorizonDays() : 7);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next())
                return keys.getInt(1);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return -1;
    }

    // ===================== POINTS =====================

    public List<ForecastPointDTO> findPointsBySeriesId(int seriesId) throws ClassNotFoundException, SQLException {
        List<ForecastPointDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM ForecastPoints WHERE seriesId = ? ORDER BY forecastDate";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, seriesId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapPoint(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public boolean insertPoint(ForecastPointDTO p) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO ForecastPoints (seriesId, forecastDate, predictedQuantity, lowerBound, upperBound, confidence) "
                + "VALUES (?,?,?,?,?,?)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, p.getSeriesId());
            ps.setDate(2, new java.sql.Date(p.getForecastDate().getTime()));
            ps.setBigDecimal(3, p.getPredictedQuantity());
            ps.setBigDecimal(4, p.getLowerBound());
            ps.setBigDecimal(5, p.getUpperBound());
            ps.setBigDecimal(6, p.getConfidence());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /**
     * Gợi ý bổ sung hàng: thuốc có minStock > tổng tồn kho hiện tại (chỉ tồn còn hạn).
     * Trả về đủ field cho trang reorderSuggest: drugId, unit, suggestedQty, reason, priority.
     */
    public List<InventoryBalanceDTO> getReorderSuggestions() throws ClassNotFoundException, SQLException {
        List<InventoryBalanceDTO> list = new ArrayList<>();
        String sql = "SELECT d.drugId, d.drugCode, d.drugName, d.unit, d.minStock, "
                + "ISNULL(SUM(CASE WHEN b.expiryDate >= CAST(GETDATE() AS DATE) THEN ib.quantity ELSE 0 END), 0) AS quantity, "
                + "AVG(b.unitPrice) AS avgUnitPrice "
                + "FROM Drugs d "
                + "LEFT JOIN Batches b ON d.drugId = b.drugId "
                + "LEFT JOIN InventoryBalances ib ON b.batchId = ib.batchId "
                + "WHERE d.isActive = 1 "
                + "GROUP BY d.drugId, d.drugCode, d.drugName, d.unit, d.minStock "
                + "HAVING ISNULL(SUM(CASE WHEN b.expiryDate >= CAST(GETDATE() AS DATE) THEN ib.quantity ELSE 0 END), 0) < d.minStock "
                + "ORDER BY quantity ASC";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next()) {
                InventoryBalanceDTO item = new InventoryBalanceDTO();
                item.setDrugId(rs.getInt("drugId"));
                item.setDrugCode(rs.getString("drugCode"));
                item.setDrugName(rs.getString("drugName"));
                item.setUnit(rs.getString("unit"));
                int minStock = rs.getInt("minStock");
                int qty = rs.getInt("quantity");
                item.setMinStock(minStock);
                item.setQuantity(qty);
                int suggested = Math.max(0, minStock - qty);
                item.setSuggestedQty(suggested);
                item.setReason("Tồn dưới mức tối thiểu");
                if (qty <= 0)
                    item.setPriority("CRITICAL");
                else if (suggested > minStock / 2)
                    item.setPriority("HIGH");
                else
                    item.setPriority("MEDIUM");
                java.math.BigDecimal unitPrice = rs.getBigDecimal("avgUnitPrice");
                item.setUnitPrice(unitPrice);
                if (unitPrice != null && unitPrice.compareTo(java.math.BigDecimal.ZERO) > 0) {
                    item.setEstimatedCost(unitPrice.multiply(java.math.BigDecimal.valueOf(suggested)).setScale(0, RoundingMode.HALF_UP));
                }
                list.add(item);
            }
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }
}
