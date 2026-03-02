package com.pharmaledger.dao;

import com.pharmaledger.dto.SupplierDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Suppliers table
 */
public class SupplierDAO {

    private SupplierDTO mapRow(ResultSet rs) throws SQLException {
        SupplierDTO s = new SupplierDTO();
        s.setSupplierId(rs.getInt("supplierId"));
        s.setSupplierCode(rs.getString("supplierCode"));
        s.setSupplierName(rs.getString("supplierName"));
        s.setContactPerson(rs.getString("contactPerson"));
        s.setPhone(rs.getString("phone"));
        s.setEmail(rs.getString("email"));
        s.setAddress(rs.getString("address"));
        s.setTaxCode(rs.getString("taxCode"));
        s.setContractPrice(rs.getBigDecimal("contractPrice"));
        s.setActive(rs.getBoolean("isActive"));
        s.setCreatedAt(rs.getTimestamp("createdAt"));
        s.setUpdatedAt(rs.getTimestamp("updatedAt"));
        return s;
    }

    public List<SupplierDTO> findAll() throws ClassNotFoundException, SQLException {
        List<SupplierDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM Suppliers WHERE isActive = 1 ORDER BY supplierName";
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

    public SupplierDTO findById(int supplierId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Suppliers WHERE supplierId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, supplierId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public SupplierDTO findByCode(String supplierCode) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Suppliers WHERE supplierCode = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, supplierCode);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public boolean insert(SupplierDTO s) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO Suppliers (supplierCode, supplierName, contactPerson, phone, email, address, taxCode, contractPrice, isActive) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, s.getSupplierCode());
            ps.setString(2, s.getSupplierName());
            ps.setString(3, s.getContactPerson());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getEmail());
            ps.setString(6, s.getAddress());
            ps.setString(7, s.getTaxCode());
            ps.setBigDecimal(8, s.getContractPrice());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    /** Insert và trả về supplierId (identity). Dùng connection có sẵn cho transaction. */
    public int insertReturningId(SupplierDTO s, Connection conn) throws SQLException {
        String sql = "INSERT INTO Suppliers (supplierCode, supplierName, contactPerson, phone, email, address, taxCode, contractPrice, isActive) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)";
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, s.getSupplierCode());
        ps.setString(2, s.getSupplierName());
        ps.setString(3, s.getContactPerson());
        ps.setString(4, s.getPhone());
        ps.setString(5, s.getEmail());
        ps.setString(6, s.getAddress());
        ps.setString(7, s.getTaxCode());
        ps.setBigDecimal(8, s.getContractPrice());
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        if (keys.next())
            return keys.getInt(1);
        return -1;
    }

    public boolean update(SupplierDTO s) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE Suppliers SET supplierCode=?, supplierName=?, contactPerson=?, phone=?, email=?, "
                + "address=?, taxCode=?, contractPrice=?, updatedAt=GETDATE() WHERE supplierId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, s.getSupplierCode());
            ps.setString(2, s.getSupplierName());
            ps.setString(3, s.getContactPerson());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getEmail());
            ps.setString(6, s.getAddress());
            ps.setString(7, s.getTaxCode());
            ps.setBigDecimal(8, s.getContractPrice());
            ps.setInt(9, s.getSupplierId());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean delete(int supplierId) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE Suppliers SET isActive=0, updatedAt=GETDATE() WHERE supplierId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, supplierId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }
}
