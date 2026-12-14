package Final;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC architecture in one place:
 *   Application -> DriverManager -> JDBC Driver (MySQL Connector/J) -> Database
 *
 * URL format:  jdbc:<subprotocol>://<host>:<port>/<database>?<options>
 */
public class DBConnection {

    // createDatabaseIfNotExist=true creates savings_db on first run
    private static final String URL =
        "jdbc:mysql://localhost:3306/savings_db"
        + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";

    private static final String USER = "root";
    private static final String PASSWORD = "RAVNEET@2006";   // <-- change this

    // Step 1: load / register the driver (optional with JDBC 4+, shown for learning)
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL driver not found. "
                + "Add mysql-connector-j JAR to the project build path.");
        }
    }

    // Step 2: DriverManager returns a Connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
