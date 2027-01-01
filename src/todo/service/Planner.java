package todo.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import todo.model.Account;
import todo.model.Details;
import todo.model.PasswordHash;
import todo.model.Priority;
import todo.model.Rules;
import todo.model.Task;
import todo.model.TaskList;

public final class Planner {
    public record Summary(TaskList list, long remaining) {}
    public record Late(String listName, Task task) {}

    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private final Map<Long, TaskList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private Account current;
    private final Clock clock;
    private long nextUser = 1;
    private long nextList = 1;
    private long nextTask = 1;

    public Planner(Clock clock) {
        this.clock = clock;
    }

    private void requireGuest() {
        if (current != null) {
            throw new IllegalArgumentException("ابتدا خارج شوید");
        }
    }

    public void register(String name, String password) {
        requireGuest();
        String key = Rules.required(name, Integer.MAX_VALUE);
        if (accounts.containsKey(key)) {
            throw new IllegalArgumentException("نام کاربری تکراری است");
        }
        Account account = new Account(nextUser, key, PasswordHash.create(password));
        accounts.put(key, account);
        nextUser++;
    }

    public void login(String name, String password) {
        requireGuest();
        Account account = accounts.get(name.strip());
        if (account == null || !account.password().matches(password)) {
            throw new IllegalArgumentException("نام کاربری یا رمز عبور اشتباه است");
        }
        current = account;
    }

    public void logout() {
        userId();
        current = null;
    }

    public long userId() {
        if (current == null) {
            throw new IllegalArgumentException("ابتدا وارد شوید");
        }
        return current.id();
    }

    private static IllegalArgumentException missing() {
        return new IllegalArgumentException("مورد یافت نشد");
    }

    private List<TaskList> mine() {
        long owner = userId();
        return lists.values().stream().filter(l -> l.ownerId() == owner).toList();
    }

    private TaskList ownedList(long id) {
        long owner = userId();
        return Optional.ofNullable(lists.get(id)).filter(l -> l.ownerId() == owner)
                .orElseThrow(Planner::missing);
    }

    public Task ownedTask(long id) {
        userId();
        Task task = Optional.ofNullable(tasks.get(id)).orElseThrow(Planner::missing);
        ownedList(task.listId());
        return task;
    }

    public long createList(String name) {
        long owner = userId();
        TaskList list = new TaskList(nextList, owner, name);
        if (mine().stream().anyMatch(l -> l.name().equals(list.name()))) {
            throw new IllegalArgumentException("نام فهرست تکراری است");
        }
        lists.put(list.id(), list);
        return nextList++;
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
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }

    public long add(long listId, String title, String priority, String date) {
        ownedList(listId);
        Details details = parse(title, priority, date);
        details.validateDate(LocalDate.now(clock));
        Task task = new Task(nextTask, listId, details, false);
        tasks.put(task.id(), task);
        return nextTask++;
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
        tasks.put(id, replacement);
    }

    private Details parse(String title, String priority, String date) {
        Priority level = switch (priority == null ? "" : priority.strip()) {
            case "LOW", "کم", "1" -> Priority.LOW;
            case "MEDIUM", "متوسط", "2" -> Priority.MEDIUM;
            case "HIGH", "زیاد", "3" -> Priority.HIGH;
            default -> throw new IllegalArgumentException("اولویت نامعتبر است");
        };
        LocalDate due = null;
        if (date != null && !date.isBlank()) {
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
        tasks.put(id, replacement);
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
