package com.pharmaledger.dao;

import com.pharmaledger.dto.DrugDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Drugs table
 */
public class DrugDAO {

    // ===================== MAPPING =====================
    private DrugDTO mapRow(ResultSet rs) throws SQLException {
        DrugDTO d = new DrugDTO();
        d.setDrugId(rs.getInt("drugId"));
        d.setDrugCode(rs.getString("drugCode"));
        d.setDrugName(rs.getString("drugName"));
        d.setActiveIngredient(rs.getString("activeIngredient"));
        d.setDosageForm(rs.getString("dosageForm"));
        d.setStrength(rs.getString("strength"));
        d.setUnit(rs.getString("unit"));
        d.setMinStock(rs.getInt("minStock"));
        d.setDescription(rs.getString("description"));
        d.setActive(rs.getBoolean("isActive"));
        d.setCreatedAt(rs.getTimestamp("createdAt"));
        d.setUpdatedAt(rs.getTimestamp("updatedAt"));
        return d;
    }

    // ===================== READ =====================

    public List<DrugDTO> findAll() throws ClassNotFoundException, SQLException {
        List<DrugDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM Drugs WHERE isActive = 1 ORDER BY drugName";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public List<DrugDTO> findAllIncludeInactive() throws ClassNotFoundException, SQLException {
        List<DrugDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM Drugs ORDER BY drugName";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public DrugDTO findById(int drugId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Drugs WHERE drugId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, drugId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public DrugDTO findByCode(String drugCode) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Drugs WHERE drugCode = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, drugCode);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    /** findByCode với connection có sẵn (cho transaction). */
    public DrugDTO findByCode(String drugCode, Connection conn) throws SQLException {
        String sql = "SELECT * FROM Drugs WHERE drugCode = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, drugCode);
        ResultSet rs = ps.executeQuery();
        if (rs.next())
            return mapRow(rs);
        return null;
    }

    public List<DrugDTO> search(String keyword) throws ClassNotFoundException, SQLException {
        List<DrugDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM Drugs WHERE isActive = 1 AND "
                + "(drugName LIKE ? OR drugCode LIKE ? OR activeIngredient LIKE ?) "
                + "ORDER BY drugName";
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

    // ===================== CREATE =====================

    public boolean insert(DrugDTO d) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO Drugs (drugCode, drugName, activeIngredient, dosageForm, strength, unit, minStock, description, isActive) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, d.getDrugCode());
            ps.setString(2, d.getDrugName());
            ps.setString(3, d.getActiveIngredient());
            ps.setString(4, d.getDosageForm());
            ps.setString(5, d.getStrength());
            ps.setString(6, d.getUnit());
            ps.setInt(7, d.getMinStock());
            ps.setString(8, d.getDescription());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /** Insert và trả về drugId (identity). Dùng connection có sẵn cho transaction. */
    public int insertReturningId(DrugDTO d, Connection conn) throws SQLException {
        String sql = "INSERT INTO Drugs (drugCode, drugName, activeIngredient, dosageForm, strength, unit, minStock, description, isActive) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)";
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, d.getDrugCode());
        ps.setString(2, d.getDrugName());
        ps.setString(3, d.getActiveIngredient());
        ps.setString(4, d.getDosageForm());
        ps.setString(5, d.getStrength());
        ps.setString(6, d.getUnit());
        ps.setInt(7, d.getMinStock());
        ps.setString(8, d.getDescription());
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        if (keys.next())
            return keys.getInt(1);
        return -1;
    }

    // ===================== UPDATE =====================

    public boolean update(DrugDTO d) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE Drugs SET drugCode=?, drugName=?, activeIngredient=?, dosageForm=?, "
                + "strength=?, unit=?, minStock=?, description=?, updatedAt=GETDATE() WHERE drugId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, d.getDrugCode());
            ps.setString(2, d.getDrugName());
            ps.setString(3, d.getActiveIngredient());
            ps.setString(4, d.getDosageForm());
            ps.setString(5, d.getStrength());
            ps.setString(6, d.getUnit());
            ps.setInt(7, d.getMinStock());
            ps.setString(8, d.getDescription());
            ps.setInt(9, d.getDrugId());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    // ===================== DELETE (soft) =====================

    public boolean delete(int drugId) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE Drugs SET isActive=0, updatedAt=GETDATE() WHERE drugId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, drugId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }
}
