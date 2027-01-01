package todo;

import java.time.Clock;
import todo.cli.ConsoleUi;
import todo.service.Planner;
import todo.service.AuthService;
import todo.memory.MemoryAccountRepository;
import todo.memory.MemoryTaskListRepository;
import todo.memory.MemoryTaskRepository;

public final class Main {
    private Main() {}

    public static Planner create(Clock clock) {
        AuthService auth = new AuthService(new MemoryAccountRepository());
        return new Planner(auth, new MemoryTaskListRepository(), new MemoryTaskRepository(), clock);
    }

    public static void main(String[] args) {
        new ConsoleUi(create(Clock.systemDefaultZone())).run();
    }
}
