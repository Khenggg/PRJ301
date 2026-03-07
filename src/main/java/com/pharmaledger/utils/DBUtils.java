package com.pharmaledger.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection utility for SQL Server.
 * Active: local dev (localhost, sa, 12345). Comment/uncomment block below to switch to Azure (sqladmin).
 */
public class DBUtils {

    // --- Local SQL Server (default) ---
    private static final String DB_NAME = "PharmaLedger";
    private static final String SERVER = "localhost";
    private static final String PORT = "1433";
    private static final String USER_NAME = "sa";
    private static final String PASSWORD = "12345";
    private static final boolean TRUST_SERVER_CERT = true;

    // --- Azure SQL (admin): uncomment to use, comment local block above ---
    // private static final String DB_NAME = "PharmaLedger";
    // private static final String SERVER = "prj301.database.windows.net";
    // private static final String PORT = "1433";
    // private static final String USER_NAME = "sqladmin";
    // private static final String PASSWORD = "Moghicha12@";
    // private static final boolean TRUST_SERVER_CERT = false;

    /**
     * Get database connection.
     *
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        String url = "jdbc:sqlserver://" + SERVER + ":" + PORT
                + ";databaseName=" + DB_NAME
                + ";encrypt=true;trustServerCertificate=" + TRUST_SERVER_CERT + ";loginTimeout=30";
        return DriverManager.getConnection(url, USER_NAME, PASSWORD);
    }

    /**
     * Get a connection with auto-commit DISABLED (for transactions).
     * Caller must call commit() or rollback(), then closeConnection().
     */
    public static Connection getTransactionConnection() throws SQLException, ClassNotFoundException {
        String url = "jdbc:sqlserver://" + SERVER + ":" + PORT
                + ";databaseName=" + DB_NAME
                + ";encrypt=true;trustServerCertificate=" + TRUST_SERVER_CERT + ";loginTimeout=30";
        Connection conn = DriverManager.getConnection(url, USER_NAME, PASSWORD);
        conn.setAutoCommit(false);
        return conn;
    }

    /**
     * Close connection safely
     */
    public static void closeConnection(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
