package careerapp.dao;

import java.util.List;
import java.util.Optional;

/**
 * The standard Create / Read / Update / Delete operations shared by every
 * DAO that manages one kind of record with its own id.
 *
 * @param <T> the model class this DAO stores
 */
public interface CrudDao<T> {

    /** Inserts a new record, sets its generated id on the object and returns the id. */
    int create(T item);

    /** Finds one record by id, or an empty Optional if it doesn't exist. */
    Optional<T> findById(int id);

    /** Returns every record. */
    List<T> findAll();

    /** Saves changes to an existing record. Returns false if no record had that id. */
    boolean update(T item);

    /** Deletes a record by id. Returns false if no record had that id. */
    boolean delete(int id);
}
