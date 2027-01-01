package todo;

import java.time.Clock;
import todo.cli.ConsoleUi;
import todo.service.Planner;

public final class Main {
    private Main() {}

    public static Planner create(Clock clock) {
        return new Planner(clock);
    }

    public static void main(String[] args) {
        new ConsoleUi(create(Clock.systemDefaultZone())).run();
    }
}
