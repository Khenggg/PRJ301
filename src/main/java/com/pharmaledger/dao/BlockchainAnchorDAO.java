package com.pharmaledger.dao;

import com.pharmaledger.utils.DBUtils;

import java.sql.*;

/**
 * Data Access Object for BlockchainAnchors table (audit hash)
 */
public class BlockchainAnchorDAO {

    /**
     * Insert an audit hash (uses own connection when conn is null).
     */
    public boolean insert(String referenceType, int referenceId, String dataHash, Connection conn)
            throws SQLException, ClassNotFoundException {
        boolean ownConn = (conn == null);
        if (ownConn) conn = DBUtils.getConnection();
        try {
            String sql = "INSERT INTO BlockchainAnchors (referenceType, referenceId, dataHash, status) VALUES (?,?,?,'CONFIRMED')";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, referenceType);
            ps.setInt(2, referenceId);
            ps.setString(3, dataHash != null ? dataHash : "");
            return ps.executeUpdate() > 0;
        } finally {
            if (ownConn && conn != null) DBUtils.closeConnection(conn);
        }
    }
}
