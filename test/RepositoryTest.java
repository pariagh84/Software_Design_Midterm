import java.time.Clock;
import java.util.List;
import java.util.Optional;
import todo.error.RepositoryException;
import todo.memory.MemoryAccountRepository;
import todo.memory.MemoryTaskListRepository;
import todo.memory.MemoryTaskRepository;
import todo.model.TaskList;
import todo.repository.TaskListRepository;
import todo.service.AuthService;
import todo.service.Planner;

public final class RepositoryTest {
    private static final class Unavailable implements TaskListRepository {
        public long nextId() { throw new RepositoryException(); }
        public Optional<TaskList> find(long id) { throw new RepositoryException(); }
        public List<TaskList> findAll(long ownerId) { throw new RepositoryException(); }
        public void save(TaskList list) { throw new RepositoryException(); }
        public void remove(long id) { throw new RepositoryException(); }
    }

    public static void main(String[] args) {
        var lists = new MemoryTaskListRepository();
        if (lists.find(1).isPresent() || !lists.findAll(1).isEmpty()) {
            throw new AssertionError("Expected absence");
        }
        var original = new TaskList(lists.nextId(), 1, "work");
        lists.save(original);
        var snapshot = lists.findAll(1);
        try {
            lists.save(new TaskList(original.id(), 2, "stolen"));
            throw new AssertionError("Changed owner");
        } catch (RepositoryException expected) {
            if (!lists.findAll(1).equals(snapshot) || lists.nextId() != 2) {
                throw new AssertionError("Failed write changed state");
            }
        }
        lists.remove(original.id());
        if (!snapshot.equals(List.of(original))) {
            throw new AssertionError("Live collection exposed");
        }
        var auth = new AuthService(new MemoryAccountRepository());
        auth.register("user", "12345678");
        auth.login("user", "12345678");
        var planner = new Planner(auth, new Unavailable(),
                new MemoryTaskRepository(), Clock.systemUTC());
        try {
            planner.tasks(1);
            throw new AssertionError("Failure swallowed");
        } catch (RepositoryException expected) {
            System.out.println("Repository contracts PASS");
        }
    }
}
