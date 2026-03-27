package com.pharmaledger.dao;

import com.pharmaledger.dto.NotificationChannelDTO;
import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for NotificationChannels table
 */
public class NotificationChannelDAO {

    private NotificationChannelDTO mapRow(ResultSet rs) throws SQLException {
        NotificationChannelDTO n = new NotificationChannelDTO();
        n.setChannelId(rs.getInt("channelId"));
        n.setUserId(rs.getInt("userId"));
        n.setChannelType(rs.getString("channelType"));
        n.setChannelAddress(rs.getString("channelAddress"));
        n.setActive(rs.getBoolean("isActive"));
        n.setCreatedAt(rs.getTimestamp("createdAt"));
        try {
            n.setUserName(rs.getString("userName"));
        } catch (SQLException ignored) {
        }
        return n;
    }

    public List<NotificationChannelDTO> findAll() throws ClassNotFoundException, SQLException {
        return findAll(false);
    }

    /** Active channels only (for sending alerts). */
    public List<NotificationChannelDTO> findAllActive() throws ClassNotFoundException, SQLException {
        return findAll(true);
    }

    private List<NotificationChannelDTO> findAll(boolean activeOnly) throws ClassNotFoundException, SQLException {
        List<NotificationChannelDTO> list = new ArrayList<>();
        String sql = "SELECT nc.*, u.fullname AS userName FROM NotificationChannels nc " +
                "LEFT JOIN Users u ON nc.userId = u.userId " +
                (activeOnly ? " WHERE nc.isActive = 1 " : "") + " ORDER BY nc.channelId";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            ResultSet rs = conn.prepareStatement(sql).executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public List<NotificationChannelDTO> findByUserId(int userId) throws ClassNotFoundException, SQLException {
        List<NotificationChannelDTO> list = new ArrayList<>();
        String sql = "SELECT nc.*, u.fullname AS userName FROM NotificationChannels nc " +
                "JOIN Users u ON nc.userId = u.userId WHERE nc.userId = ? ORDER BY nc.channelId";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } finally {
            DBUtils.closeConnection(conn);
        }
        return list;
    }

    public NotificationChannelDTO findById(int channelId) throws ClassNotFoundException, SQLException {
        String sql = "SELECT nc.*, u.fullname AS userName FROM NotificationChannels nc " +
                "LEFT JOIN Users u ON nc.userId = u.userId WHERE nc.channelId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, channelId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } finally {
            DBUtils.closeConnection(conn);
        }
        return null;
    }

    public boolean insert(NotificationChannelDTO n) throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO NotificationChannels (userId, channelType, channelAddress, isActive) VALUES (?,?,?,1)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, n.getUserId());
            ps.setString(2, n.getChannelType());
            ps.setString(3, n.getChannelAddress());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean update(NotificationChannelDTO n) throws ClassNotFoundException, SQLException {
        String sql = "UPDATE NotificationChannels SET userId=?, channelType=?, channelAddress=?, isActive=? WHERE channelId=?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, n.getUserId());
            ps.setString(2, n.getChannelType());
            ps.setString(3, n.getChannelAddress());
            ps.setBoolean(4, n.isActive());
            ps.setInt(5, n.getChannelId());
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }

    public boolean delete(int channelId) throws ClassNotFoundException, SQLException {
        String sql = "DELETE FROM NotificationChannels WHERE channelId = ?";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, channelId);
            return ps.executeUpdate() > 0;
        } finally {
            DBUtils.closeConnection(conn);
        }
    }
}
