package Final;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class TransactionDAO implements CrudDAO<Transaction, Integer> {

    private static final String SELECT_ALL =
        "SELECT transaction_id, goal_id, type, amount, txn_date FROM transactions";

    // ResultSet row -> Deposit or Withdrawal (polymorphism)
    private Transaction mapRow(ResultSet rs) throws SQLException {

        int id = rs.getInt("transaction_id");
        int goalId = rs.getInt("goal_id");
        String type = rs.getString("type");
        double amount = rs.getDouble("amount");
        String date = rs.getDate("txn_date").toString();

        if (type.equals("DEPOSIT")) {
            return new Deposit(id, goalId, amount, date);
        }
        return new Withdrawal(id, goalId, amount, date);
    }

    // ---------- CREATE ----------  (transactionId in the object is ignored;
    // the database generates it and we return it)
    @Override
    public int create(Transaction t) throws SQLException {

        String sql = "INSERT INTO transactions (goal_id, type, amount, txn_date) "
            + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                 con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, t.getGoalId());
            ps.setString(2, t.getType());
            ps.setDouble(3, t.getAmount());
            ps.setDate(4, Date.valueOf(t.getDate()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    // ---------- READ ----------
    @Override
    public Transaction findById(Integer id) throws SQLException {

        List<Transaction> list = JdbcUtil.query(
            SELECT_ALL + " WHERE transaction_id = ?", this::mapRow, id);

        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Transaction> findAll() throws SQLException {
        return JdbcUtil.query(SELECT_ALL + " ORDER BY transaction_id", this::mapRow);
    }

    public List<Transaction> findByGoal(int goalId) throws SQLException {
        return JdbcUtil.query(
            SELECT_ALL + " WHERE goal_id = ? ORDER BY transaction_id",
            this::mapRow, goalId);
    }

    // ---------- Balance calculated by SQL (aggregate + CASE) ----------
    public double getBalance(int goalId) throws SQLException {

        String sql = "SELECT COALESCE(SUM(CASE WHEN type = 'DEPOSIT' "
            + "THEN amount ELSE -amount END), 0) "
            + "FROM transactions WHERE goal_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, goalId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    // ---------- UPDATE ----------
    @Override
    public boolean update(Transaction t) throws SQLException {

        String sql = "UPDATE transactions SET goal_id = ?, type = ?, "
            + "amount = ?, txn_date = ? WHERE transaction_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, t.getGoalId());
            ps.setString(2, t.getType());
            ps.setDouble(3, t.getAmount());
            ps.setDate(4, Date.valueOf(t.getDate()));
            ps.setInt(5, t.getTransactionId());

            return ps.executeUpdate() > 0;
        }
    }

    // ---------- DELETE ----------
    @Override
    public boolean delete(Integer id) throws SQLException {

        String sql = "DELETE FROM transactions WHERE transaction_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}