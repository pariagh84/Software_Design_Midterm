package todo.memory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import todo.model.TaskList;
import todo.repository.TaskListRepository;
import todo.error.RepositoryException;

public final class MemoryTaskListRepository implements TaskListRepository {
    private final Map<Long, TaskList> rows = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public long nextId() {
        return nextId;
    }

    @Override
    public Optional<TaskList> find(long id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public List<TaskList> findAll(long ownerId) {
        return rows.values().stream().filter(row -> row.ownerId() == ownerId).toList();
    }

    @Override
    public void save(TaskList value) {
        TaskList old = rows.get(value.id());
        if (old == null ? value.id() != nextId : old.ownerId() != value.ownerId()) {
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
