package com.pharmaledger.dao;

import com.pharmaledger.dto.InventoryLocationDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for InventoryLocations table
 */
public class LocationDAO {

    private InventoryLocationDTO mapRow(ResultSet rs) throws SQLException {
        InventoryLocationDTO loc = new InventoryLocationDTO();
        loc.setLocationId(rs.getInt("locationId"));
        loc.setLocationCode(rs.getString("locationCode"));
        loc.setLocationName(rs.getString("locationName"));
        loc.setLocationType(rs.getString("locationType"));
        loc.setDescription(rs.getString("description"));
        loc.setActive(rs.getBoolean("isActive"));
        loc.setCreatedAt(rs.getTimestamp("createdAt"));
        return loc;
    }

    public List<InventoryLocationDTO> findAll() throws ClassNotFoundException, SQLException {
        List<InventoryLocationDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM InventoryLocations WHERE isActive = 1 ORDER BY locationName";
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

    public InventoryLocationDTO findById(int locationId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM InventoryLocations WHERE locationId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, locationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public boolean insert(InventoryLocationDTO loc) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO InventoryLocations (locationCode, locationName, locationType, description, isActive) "
                + "VALUES (?, ?, ?, ?, 1)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, loc.getLocationCode());
            ps.setString(2, loc.getLocationName());
            ps.setString(3, loc.getLocationType());
            ps.setString(4, loc.getDescription());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean update(InventoryLocationDTO loc) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE InventoryLocations SET locationCode=?, locationName=?, locationType=?, description=? "
                + "WHERE locationId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, loc.getLocationCode());
            ps.setString(2, loc.getLocationName());
            ps.setString(3, loc.getLocationType());
            ps.setString(4, loc.getDescription());
            ps.setInt(5, loc.getLocationId());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean delete(int locationId) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE InventoryLocations SET isActive=0 WHERE locationId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, locationId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }
}
