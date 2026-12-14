package Final;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Functional interface: converts the current ResultSet row into a Java object.
 * Because it has exactly one abstract method it can be implemented with a
 * lambda or a method reference (e.g. this::mapRow).
 */
@FunctionalInterface
public interface RowMapper<T> {
    T map(ResultSet rs) throws SQLException;
}
