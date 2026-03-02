package com.pharmaledger.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection utility for SQL Server
 */
public class DBUtils {

    private static final String DB_NAME = "PharmaLedger";
    private static final String SERVER = "prj301.database.windows.net";
    private static final String PORT = "1433";
    private static final String USER_NAME = "sqladmin";
    private static final String PASSWORD = "Moghicha12@";

    /**
     * Get database connection.
     * JDBC 4.0+ drivers auto-register via ServiceLoader, so Class.forName() is not
     * needed.
     *
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        String url = "jdbc:sqlserver://" + SERVER + ":" + PORT
                + ";databaseName=" + DB_NAME
                + ";encrypt=true;trustServerCertificate=false;loginTimeout=30"
                + ";sendStringParametersAsUnicode=true";
        return DriverManager.getConnection(url, USER_NAME, PASSWORD);
    }


    /**
     * Get a connection with auto-commit DISABLED (for transactions).
     * Caller must call commit() or rollback(), then closeConnection().
     *
     * @return Connection with autoCommit=false
     * @throws SQLException if connection fails
     */
    public static Connection getTransactionConnection() throws SQLException {
        String url = "jdbc:sqlserver://" + SERVER + ":" + PORT
                + ";databaseName=" + DB_NAME
                + ";encrypt=true;trustServerCertificate=false;loginTimeout=30"
                + ";sendStringParametersAsUnicode=true";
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
