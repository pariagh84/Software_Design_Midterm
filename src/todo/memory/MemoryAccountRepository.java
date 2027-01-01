package todo.memory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import todo.model.Account;
import todo.repository.AccountRepository;
import todo.error.RepositoryException;

public final class MemoryAccountRepository implements AccountRepository {
    private final Map<String, Account> rows = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public long nextId() {
        return nextId;
    }

    @Override
    public Optional<Account> find(String username) {
        return Optional.ofNullable(rows.get(username));
    }

    @Override
    public void save(Account value) {
        if (rows.containsKey(value.username()) || value.id() != nextId) {
            throw new RepositoryException();
        }
        rows.put(value.username(), value);
        if (value.id() == nextId) {
            nextId++;
        }
    }
}
