package Final;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GoalDAO implements CrudDAO<SavingsGoal, Integer> {

    // ResultSet row  ->  SavingsGoal object (typed getters)
    private SavingsGoal mapRow(ResultSet rs) throws SQLException {
        return new SavingsGoal(
            rs.getInt("goal_id"),
            rs.getString("goal_name"),
            rs.getDouble("target_amount"),
            rs.getDate("deadline").toString(),      // yyyy-MM-dd
            rs.getDouble("monthly_contribution")
        );
    }

    // ---------- CREATE ----------
    @Override
    public int create(SavingsGoal g) throws SQLException {

        String sql = "INSERT INTO goals "
            + "(goal_name, target_amount, deadline, monthly_contribution) "
            + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                 con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, g.getGoalName());
            ps.setDouble(2, g.getTargetAmount());
            ps.setDate(3, Date.valueOf(g.getDeadline()));
            ps.setDouble(4, g.getMonthlyContribution());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    // ---------- READ (one) ----------
    @Override
    public SavingsGoal findById(Integer id) throws SQLException {

        String sql = "SELECT * FROM goals WHERE goal_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // ---------- READ (all) : plain Statement + cursor iteration ----------
    @Override
    public List<SavingsGoal> findAll() throws SQLException {

        List<SavingsGoal> list = new ArrayList<>();
        String sql = "SELECT * FROM goals ORDER BY goal_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ---------- READ (search) : LIKE with a bound parameter ----------
    public List<SavingsGoal> searchByName(String keyword) throws SQLException {

        return JdbcUtil.query(
            "SELECT * FROM goals WHERE goal_name LIKE ? ORDER BY goal_id",
            this::mapRow,                       // method reference as RowMapper
            "%" + keyword + "%"
        );
    }

    // ---------- UPDATE ----------
    @Override
    public boolean update(SavingsGoal g) throws SQLException {

        String sql = "UPDATE goals SET goal_name = ?, target_amount = ?, "
            + "deadline = ?, monthly_contribution = ? WHERE goal_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, g.getGoalName());
            ps.setDouble(2, g.getTargetAmount());
            ps.setDate(3, Date.valueOf(g.getDeadline()));
            ps.setDouble(4, g.getMonthlyContribution());
            ps.setInt(5, g.getGoalId());

            return ps.executeUpdate() > 0;
        }
    }

    // ---------- DELETE ----------
    @Override
    public boolean delete(Integer id) throws SQLException {

        String sql = "DELETE FROM goals WHERE goal_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
