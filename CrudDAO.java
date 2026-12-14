package Final;

import java.sql.SQLException;
import java.util.List;

/**
 * Generic interface for CRUD operations.
 * T  = entity type (SavingsGoal, Transaction)
 * ID = primary key type (Integer)
 */
public interface CrudDAO<T, ID> {

    int create(T item) throws SQLException;        // returns generated id

    T findById(ID id) throws SQLException;         // null if not found

    List<T> findAll() throws SQLException;

    boolean update(T item) throws SQLException;

    boolean delete(ID id) throws SQLException;
}
