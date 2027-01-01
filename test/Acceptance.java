import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import todo.Main;
import todo.model.PasswordHash;
import todo.model.Priority;
import todo.service.Planner;

public final class Acceptance {
    private static final String TODAY = "2028-02-29";
    private static final String PASSWORD = "12345678";
    private static int checks;

    private static class TestClock extends Clock {
        private Instant now = Instant.parse(TODAY + "T12:00:00Z");
        public Instant instant() { return now; }
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
    }

    private static void check(boolean condition) {
        if (!condition) {
            throw new AssertionError("Check " + (checks + 1));
        }
        checks++;
    }

    private static void reject(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError("Expected rejection at " + (checks + 1));
        } catch (IllegalArgumentException ex) {
            check(message == null || message.equals(ex.getMessage()));
        }
    }

    private static void guest(Planner p) {
        List<Runnable> actions = List.of(() -> p.createList("x"), p::summaries,
                () -> p.deleteList(1), () -> p.add(1, "x", "1", null), () -> p.tasks(1),
                () -> p.edit(1, "z", null, null), () -> p.status(1, true),
                () -> p.delete(1, true), p::overdue);
        actions.forEach(a -> reject(a, "ابتدا وارد شوید"));
    }

    public static void main(String[] args) {
        TestClock clock = new TestClock();
        Planner p = Main.create(clock);
        reject(() -> p.register(" ", PASSWORD), null);
        reject(() -> p.register("a", "1234567"), null);
        reject(() -> p.register("a", "        "), null);
        p.register(" a ", PASSWORD);
        reject(() -> p.register("a", PASSWORD), null);
        p.register("b", PASSWORD);
        check(!PasswordHash.create(PASSWORD).equals(PasswordHash.create(PASSWORD)));
        reject(() -> p.login("a", "bad"), null);
        reject(() -> p.login("c", PASSWORD), null);
        guest(p);
        p.login(" a", PASSWORD);
        check(p.summaries().isEmpty());
        reject(() -> p.createList(" "), null);
        reject(() -> p.createList("x".repeat(41)), null);
        long first = p.createList(" work ");
        reject(() -> p.createList("work"), null);
        long second = p.createList("x".repeat(40));
        check(p.summaries().get(0).remaining() == 0 && p.tasks(first).isEmpty());
        long empty = p.createList("empty");
        p.deleteList(empty);
        reject(() -> p.tasks(empty), "مورد یافت نشد");
        reject(() -> p.add(first, " ", "1", null), null);
        reject(() -> p.add(first, "x".repeat(81), "1", null), null);
        reject(() -> p.add(first, "x", "4", null), null);
        reject(() -> p.add(first, "x", "2", "2028-02-30"), null);
        reject(() -> p.add(first, "x", "2", "2028-02-28"), null);
        check(p.tasks(first).isEmpty());
        long a = p.add(second, " x ", "زیاد", TODAY);
        long b = p.add(first, "x", "1", TODAY);
        long c = p.add(first, "x", "2", "2028-03-01");
        long d = p.add(first, "x".repeat(80), "3", null);
        check(a < b && b < c && c < d && p.overdue().isEmpty());
        check(p.ownedTask(a).details().title().equals("x") && !p.ownedTask(a).done());
        check(p.ownedTask(d).details().due() == null && p.tasks(first).size() == 3);
        var before = p.tasks(first);
        reject(() -> p.edit(b, "new", "2", "2028-02-28"), null);
        reject(() -> p.edit(b, "new", "0", TODAY), null);
        reject(() -> p.edit(b, "  ", "2", TODAY), null);
        check(before.equals(p.tasks(first)));
        p.edit(b, " new ", "3", "");
        check(p.ownedTask(b).details().due() == null
                && p.ownedTask(b).details().priority() == Priority.HIGH);
        p.edit(b, null, null, TODAY);
        check(p.ownedTask(b).details().title().equals("new"));
        p.status(a, true);
        check(p.summaries().get(1).remaining() == 0);
        reject(() -> p.status(a, true), null);
        reject(() -> p.edit(a, "bad", null, null), null);
        reject(() -> p.deleteList(second), null);
        p.status(a, false);
        check(p.summaries().get(1).remaining() == 1);
        p.delete(a, false);
        check(p.tasks(second).size() == 1);
        p.logout();
        guest(p);
        p.login("b", PASSWORD);
        check(p.summaries().isEmpty());
        long own = p.createList("work");
        p.add(own, "private", "1", TODAY);
        for (long id : new long[]{first, 9999}) {
            String error = "مورد یافت نشد";
            reject(() -> p.tasks(id), error);
            reject(() -> p.deleteList(id), error);
            reject(() -> p.add(id, "bad", "3", TODAY), error);
            reject(() -> p.edit(id, "bad", null, null), error);
            reject(() -> p.status(id, true), error);
            reject(() -> p.delete(id, true), error);
        }
        p.logout();
        p.login("a", PASSWORD);
        check(p.tasks(first).size() == 3 && p.tasks(second).size() == 1);
        clock.now = clock.now.plusSeconds(86400);
        check(p.overdue().stream().map(r -> r.task().id()).toList().equals(List.of(a, b)));
        check(p.overdue().get(1).listName().equals("work"));
        p.edit(a, "late", null, null);
        clock.now = clock.now.plusSeconds(86400);
        check(p.overdue().stream().map(r -> r.task().id()).toList().equals(List.of(a, b, c)));
        p.status(b, true);
        check(p.overdue().size() == 2);
        p.delete(b, true);
        p.delete(a, true);
        check(p.tasks(first).size() == 2 && p.tasks(second).isEmpty());
        p.deleteList(second);
        check(p.summaries().size() == 1);
        System.out.println("Stories 1-12 PASS | checks = " + checks);
    }
}
