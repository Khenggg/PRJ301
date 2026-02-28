package com.pharmaledger.dao;

import com.pharmaledger.dto.UserDTO;
import com.pharmaledger.utils.DBUtils;
import com.pharmaledger.utils.PasswordUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Users table
 */
public class UserDAO {

    // ===================== MAPPING =====================
    private UserDTO mapRow(ResultSet rs) throws SQLException {
        UserDTO u = new UserDTO();
        u.setUserId(rs.getInt("userId"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setFullname(rs.getString("fullname"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRoleId(rs.getString("roleId"));
        u.setActive(rs.getBoolean("isActive"));
        u.setCreatedAt(rs.getTimestamp("createdAt"));
        u.setUpdatedAt(rs.getTimestamp("updatedAt"));
        return u;
    }

    // ===================== READ =====================

    public List<UserDTO> findAll() throws ClassNotFoundException, SQLException {
        List<UserDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM Users ORDER BY userId";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public UserDTO findById(int userId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Users WHERE userId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public UserDTO findByUsername(String username) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM Users WHERE username = ? AND isActive = 1";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public UserDTO findByUsernameAndPassword(String username, String password)
            throws ClassNotFoundException, SQLException {
        // Compare hashed password against stored hash
        String sql = "SELECT * FROM Users WHERE username = ? AND password = ? AND isActive = 1";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, PasswordUtils.hash(password)); // hash before comparing
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    // ===================== CREATE =====================

    public boolean insert(UserDTO u) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO Users (username, password, fullname, email, phone, roleId, isActive) "
                + "VALUES (?, ?, ?, ?, ?, ?, 1)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, u.getUsername());
            ps.setString(2, PasswordUtils.hash(u.getPassword())); // store hashed
            ps.setString(3, u.getFullname());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getPhone());
            ps.setString(6, u.getRoleId());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    // ===================== UPDATE =====================

    public boolean update(UserDTO u) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE Users SET fullname=?, email=?, phone=?, roleId=?, updatedAt=GETDATE() "
                + "WHERE userId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, u.getFullname());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPhone());
            ps.setString(4, u.getRoleId());
            ps.setInt(5, u.getUserId());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean updatePassword(int userId, String newPassword)
            throws ClassNotFoundException, SQLException {
        String sql = "UPDATE Users SET password=?, updatedAt=GETDATE() WHERE userId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, PasswordUtils.hash(newPassword)); // store hashed
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    // ===================== DELETE (soft) =====================

    public boolean deactivate(int userId) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE Users SET isActive=0, updatedAt=GETDATE() WHERE userId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }
}
