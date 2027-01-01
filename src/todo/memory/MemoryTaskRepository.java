package todo.memory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import todo.model.Task;
import todo.repository.TaskRepository;
import todo.error.RepositoryException;

public final class MemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> rows = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public long nextId() {
        return nextId;
    }

    @Override
    public Optional<Task> find(long id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public List<Task> findAll(long listId) {
        return rows.values().stream().filter(row -> row.listId() == listId).toList();
    }

    @Override
    public void save(Task value) {
        Task old = rows.get(value.id());
        if (old == null ? value.id() != nextId : old.listId() != value.listId()) {
            throw new RepositoryException();
        }
        rows.put(value.id(), value);
        if (value.id() == nextId) {
            nextId++;
        }
    }

    @Override
    public void remove(long id) {
        if (rows.remove(id) == null) {
            throw new RepositoryException();
        }
    }
}
