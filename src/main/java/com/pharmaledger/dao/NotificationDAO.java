package com.pharmaledger.dao;

import com.pharmaledger.utils.DBUtils;

import java.sql.*;
import java.util.Date;

/**
 * DAO for Notifications table (delivery log for AlertEvents).
 */
public class NotificationDAO {

    /**
     * Insert a notification record (status SENT or FAILED, optional sentAt and errorMessage).
     */
    public boolean insert(int eventId, int channelId, String message, String status, Date sentAt, String errorMessage)
            throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO Notifications (eventId, channelId, message, status, sentAt, errorMessage) VALUES (?,?,?,?,?,?)";
        Connection conn = null;
        try {
            conn = DBUtils.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, eventId);
            ps.setInt(2, channelId);
            ps.setString(3, message != null ? (message.length() > 500 ? message.substring(0, 500) : message) : null);
            ps.setString(4, status != null ? status : "PENDING");
            ps.setTimestamp(5, sentAt != null ? new Timestamp(sentAt.getTime()) : null);
            ps.setString(6, errorMessage != null ? (errorMessage.length() > 200 ? errorMessage.substring(0, 200) : errorMessage) : null);
            return ps.executeUpdate() > 0;
        } finally {
            if (conn != null) DBUtils.closeConnection(conn);
        }
    }
}
