package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.Task;

/**
 * Single-threaded store of immutable values. All arguments must be non-null.
 * Every operation throws todo.error.RepositoryException on storage failure. Failed writes
 * leave records and IDs unchanged. Reads never translate errors to absence.
 */
public interface TaskRepository {
    /** Return the next unused positive ID without reserving it. */
    long nextId();

    /** Return the record by exact id, or empty only if absent. */
    Optional<Task> find(long id);

    /** Return an immutable insertion-ordered snapshot for this listId, empty if none. */
    List<Task> findAll(long listId);

    /** Insert at nextId or replace an existing ID without changing its parent. */
    void save(Task value);

    /** Remove an existing ID after service authorization. Missing IDs are a write error. */
    void remove(long id);
}
