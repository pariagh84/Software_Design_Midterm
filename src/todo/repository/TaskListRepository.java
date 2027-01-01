package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.TaskList;

/**
 * Single-threaded store of immutable values. All arguments must be non-null.
 * Every operation throws todo.error.RepositoryException on storage failure. Failed writes
 * leave records and IDs unchanged. Reads never translate errors to absence.
 */
public interface TaskListRepository {
    /** Return the next unused positive ID without reserving it. */
    long nextId();

    /** Return the record by exact id, or empty only if absent. */
    Optional<TaskList> find(long id);

    /** Return an immutable insertion-ordered snapshot for this ownerId, empty if none. */
    List<TaskList> findAll(long ownerId);

    /** Insert at nextId or replace an existing ID without changing its parent. */
    void save(TaskList value);

    /** Remove an existing ID after service authorization. Missing IDs are a write error. */
    void remove(long id);
}
