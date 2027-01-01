package todo.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import todo.model.Details;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;

public final class Planner {
    public record Summary(TaskList list, long remaining) {}
    public record Late(String listName, Task task) {}

    private final AuthService auth;
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final Clock clock;

    public Planner(AuthService auth, TaskListRepository lists, TaskRepository tasks, Clock clock) {
        this.auth = auth;
        this.lists = lists;
        this.tasks = tasks;
        this.clock = clock;
    }

    public void register(String name, String password) {
        auth.register(name, password);
    }

    public void login(String name, String password) {
        auth.login(name, password);
    }

    public void logout() {
        auth.logout();
    }

    public long userId() {
        return auth.userId();
    }

    private static IllegalArgumentException missing() {
        return new IllegalArgumentException("مورد یافت نشد");
    }

    private List<TaskList> mine() {
        long owner = userId();
        return lists.findAll(owner);
    }

    private TaskList ownedList(long id) {
        long owner = userId();
        return lists.find(id).filter(l -> l.ownerId() == owner)
                .orElseThrow(Planner::missing);
    }

    public Task ownedTask(long id) {
        userId();
        Task task = tasks.find(id).orElseThrow(Planner::missing);
        ownedList(task.listId());
        return task;
    }

    public long createList(String name) {
        long owner = userId();
        TaskList list = new TaskList(lists.nextId(), owner, name);
        if (mine().stream().anyMatch(l -> l.name().equals(list.name()))) {
            throw new IllegalArgumentException("نام فهرست تکراری است");
        }
        lists.save(list);
        return list.id();
    }

    public List<Summary> summaries() {
        return mine().stream().map(l -> new Summary(l, tasks(l.id()).stream()
                .filter(t -> !t.done()).count())).toList();
    }

    public void deleteList(long id) {
        if (!tasks(id).isEmpty()) {
            throw new IllegalArgumentException("فهرست خالی نیست");
        }
        lists.remove(id);
    }

    public List<Task> tasks(long listId) {
        ownedList(listId);
        return tasks.findAll(listId);
    }

    public long add(long listId, String title, String priority, String date) {
        ownedList(listId);
        Details details = parse(title, priority, date);
        details.validateDate(LocalDate.now(clock));
        Task task = new Task(tasks.nextId(), listId, details, false);
        tasks.save(task);
        return task.id();
    }

    /** Null leaves a field unchanged. An empty date explicitly clears it. */
    public void edit(long id, String title, String priority, String date) {
        Task task = ownedTask(id);
        Details old = task.details();
        Details changed = parse(title == null ? old.title() : title,
                priority == null ? old.priority().name() : priority, date);
        if (date == null) {
            changed = new Details(changed.title(), changed.priority(), old.due());
        } else {
            changed.validateDate(LocalDate.now(clock));
        }
        Task replacement = task.edit(changed);
        tasks.save(replacement);
    }

    private Details parse(String title, String priority, String date) {
        Priority level = switch (priority == null ? "" : priority.strip()) {
            case "LOW", "کم", "1" -> Priority.LOW;
            case "MEDIUM", "متوسط", "2" -> Priority.MEDIUM;
            case "HIGH", "زیاد", "3" -> Priority.HIGH;
            default -> throw new IllegalArgumentException("اولویت نامعتبر است");
        };
        LocalDate due = null;
        if (date != null && !date.isEmpty()) {
            try {
                due = LocalDate.parse(date.strip());
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("تاریخ میلادی نامعتبر است");
            }
        }
        return new Details(title, level, due);
    }

    public void status(long id, boolean done) {
        Task replacement = ownedTask(id).changeStatus(done);
        tasks.save(replacement);
    }

    public void delete(long id, boolean confirmed) {
        ownedTask(id);
        if (confirmed) {
            tasks.remove(id);
        }
    }

    public List<Late> overdue() {
        LocalDate today = LocalDate.now(clock);
        List<Late> result = new ArrayList<>();
        for (TaskList list : mine()) {
            for (Task task : tasks(list.id())) {
                if (task.isOverdue(today)) {
                    result.add(new Late(list.name(), task));
                }
            }
        }
        return result.stream().sorted(Comparator
                .comparing((Late l) -> l.task().details().due())
                .thenComparingLong(l -> l.task().id())).toList();
    }
}
