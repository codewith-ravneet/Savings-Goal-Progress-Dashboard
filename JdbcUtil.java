package Final;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcUtil {

    /**
     * Generic SELECT helper.
     * - binds parameters with PreparedStatement (prevents SQL injection)
     * - iterates the ResultSet cursor with rs.next()
     * - converts each row using the supplied RowMapper (lambda / method reference)
     * - try-with-resources closes ResultSet, PreparedStatement and Connection
     */
    public static <T> List<T> query(String sql, RowMapper<T> mapper,
                                    Object... params) throws SQLException {

        List<T> result = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapper.map(rs));
                }
            }
        }

        return result;
    }
}
