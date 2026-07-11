
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    public Connection getConnection() throws ClassNotFoundException, SQLException {
        String url = requiredEnvironmentVariable("POS_DB_URL");
        String username = requiredEnvironmentVariable("POS_DB_USER");
        String password = requiredEnvironmentVariable("POS_DB_PASSWORD");
        if ("root".equalsIgnoreCase(username)) {
            throw new SQLException("POS_DB_USER must be a dedicated, least-privileged database user");
        }
        if (!url.startsWith("jdbc:mysql:")) {
            throw new SQLException("POS_DB_URL must be a MySQL JDBC URL");
        }

        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(url, username, password);
    }

    private static String requiredEnvironmentVariable(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException(name + " must be configured");
        }
        return value;
    }
}
