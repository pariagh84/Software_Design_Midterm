package todo.repository;

import java.util.Optional;
import todo.model.Account;

/**
 * Single-threaded store of immutable values. All arguments must be non-null.
 * Every operation throws todo.error.RepositoryException on storage failure. Failed writes
 * leave records and IDs unchanged. Reads never translate errors to absence.
 */
public interface AccountRepository {
    /** Return the next unused positive ID without reserving it. */
    long nextId();

    /** Return the record by exact username, or empty only if absent. */
    Optional<Account> find(String username);

    /** Insert a new account with a unique stripped username and next ID. */
    void save(Account value);
}
