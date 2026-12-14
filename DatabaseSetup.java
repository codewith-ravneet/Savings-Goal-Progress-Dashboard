package Final;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates the tables (runs on every start; IF NOT EXISTS makes it safe). */
public class DatabaseSetup {

    public static void createTables() throws SQLException {

        String goalsTable =
            "CREATE TABLE IF NOT EXISTS goals ("
            + "goal_id INT AUTO_INCREMENT PRIMARY KEY, "
            + "goal_name VARCHAR(100) NOT NULL, "
            + "target_amount DECIMAL(15,2) NOT NULL, "
            + "deadline DATE NOT NULL, "
            + "monthly_contribution DECIMAL(15,2) NOT NULL)";

        String transactionsTable =
            "CREATE TABLE IF NOT EXISTS transactions ("
            + "transaction_id INT AUTO_INCREMENT PRIMARY KEY, "
            + "goal_id INT NOT NULL, "
            + "type VARCHAR(10) NOT NULL, "
            + "amount DECIMAL(15,2) NOT NULL, "
            + "txn_date DATE NOT NULL, "
            + "FOREIGN KEY (goal_id) REFERENCES goals(goal_id) "
            + "ON DELETE CASCADE)";

        // Statement is fine here: the SQL is fixed and has no user input
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate(goalsTable);
            st.executeUpdate(transactionsTable);
        }
    }
}
