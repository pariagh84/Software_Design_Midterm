import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import todo.Main;

public final class BoundaryTest {
    private static void reject(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Invalid input accepted");
        } catch (IllegalArgumentException expected) {
            // Expected validation failure.
        }
    }

    public static void main(String[] args) {
        var clock = Clock.fixed(Instant.parse("2028-04-20T00:00:00Z"), ZoneOffset.UTC);
        var planner = Main.create(clock);
        String password = "12345678";
        planner.register("user", password);
        reject(() -> planner.register("\u00a0user\u202f", password));
        reject(() -> planner.register("\u00a0", password));
        reject(() -> planner.register("other", "\u00a0".repeat(8)));
        reject(() -> planner.login(null, password));
        planner.login("\u2007user", password);
        long list = planner.createList("درس");
        reject(() -> planner.createList(" درس\u00a0"));
        reject(() -> planner.createList("\u202f"));
        reject(() -> planner.add(list, "\u00a0", "1", null));
        long id = planner.add(list, "📚".repeat(80), "1", "2028-04-20");
        var before = planner.tasks(list);
        reject(() -> planner.edit(id, "changed", "2", "   "));
        reject(() -> planner.edit(id, "changed", "2", "2028-04-31"));
        reject(() -> planner.edit(id, "📚".repeat(81), "2", ""));
        if (!before.equals(planner.tasks(list))) {
            throw new AssertionError("Rejected edit changed stored data");
        }
        planner.status(id, true);
        planner.delete(id, true);
        planner.deleteList(list);
        if (!planner.summaries().isEmpty()) {
            throw new AssertionError("Expected no lists");
        }
        System.out.println("Unicode and atomic edit boundaries PASS");
    }
}
