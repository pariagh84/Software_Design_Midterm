package todo.cli;

import java.util.NoSuchElementException;
import java.util.Scanner;
import todo.error.RepositoryException;
import todo.model.Details;
import todo.model.Task;
import todo.service.Planner;

public final class ConsoleUi {
    private final Planner planner;
    private final Scanner input = new Scanner(System.in, java.nio.charset.StandardCharsets.UTF_8);

    public ConsoleUi(Planner planner) {
        this.planner = planner;
    }

    private String ask(String prompt) {
        System.out.print(prompt + " > ");
        System.out.flush();
        return input.nextLine();
    }

    private String password() {
        if (System.console() == null) {
            return ask("رمز عبور");
        }
        char[] value = System.console().readPassword("رمز عبور > ");
        if (value == null) {
            throw new NoSuchElementException();
        }
        try {
            return new String(value);
        } finally {
            java.util.Arrays.fill(value, (char) 0);
        }
    }

    private long id(String type) {
        try {
            return Long.parseLong(ask("شناسه " + type).strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("مورد یافت نشد");
        }
    }

    private void show(Task task) {
        Details d = task.details();
        String priority = switch (d.priority()) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
        System.out.printf("%d | %s | %s | %s | %s%n", task.id(), d.title(), priority,
                d.due() == null ? "بدون مهلت" : d.due(),
                task.done() ? "انجام‌شده" : "انجام‌نشده");
    }

    public void run() {
        System.out.println("""
                1 ثبت‌نام | 2 ورود | 3 خروج | 4 ایجاد فهرست | 5 فهرست‌ها | 6 حذف فهرست
                7 افزودن کار | 8 کارها | 9 ویرایش | 10 وضعیت | 11 حذف کار | 12 عقب‌افتاده
                0 پایان برنامه | ? راهنما
                """);
        while (true) {
            try {
                String choice = ask("گزینه").strip();
                if (choice.equals("0")) {
                    return;
                }
                execute(choice);
            } catch (IllegalArgumentException | RepositoryException ex) {
                System.out.println(ex.getMessage());
            } catch (NoSuchElementException ex) {
                return;
            }
        }
    }

    private void execute(String choice) {
        if (choice.matches("[4-9]|1[0-2]")) {
            planner.userId();
        }
        switch (choice) {
            case "1" -> planner.register(ask("نام کاربری"), password());
            case "2" -> planner.login(ask("نام کاربری"), password());
            case "3" -> planner.logout();
            case "4" -> System.out.println("شناسه فهرست = " + planner.createList(ask("نام")));
            case "5" -> {
                var rows = planner.summaries();
                if (rows.isEmpty()) {
                    System.out.println("فهرستی ندارید");
                }
                rows.forEach(r -> System.out.printf("%d | %s | باقی‌مانده %d%n",
                        r.list().id(), r.list().name(), r.remaining()));
                return;
            }
            case "6" -> planner.deleteList(id("فهرست"));
            case "7" -> {
                long list = id("فهرست");
                planner.tasks(list);
                long task = planner.add(list, ask("عنوان"), ask("1 کم، 2 متوسط، 3 زیاد"),
                        ask("مهلت YYYY-MM-DD یا خالی"));
                System.out.println("شناسه کار = " + task);
            }
            case "8" -> {
                var rows = planner.tasks(id("فهرست"));
                if (rows.isEmpty()) {
                    System.out.println("فهرست خالی است");
                }
                rows.forEach(this::show);
                return;
            }
            case "9" -> edit();
            case "10" -> {
                long task = id("کار");
                show(planner.ownedTask(task));
                boolean done = switch (ask("1 انجام‌شده، 0 انجام‌نشده").strip()) {
                    case "1" -> true;
                    case "0" -> false;
                    default -> throw new IllegalArgumentException("وضعیت نامعتبر است");
                };
                planner.status(task, done);
            }
            case "11" -> {
                long task = id("کار");
                show(planner.ownedTask(task));
                String answer = ask("برای تأیید حذف y یا بله وارد کنید").strip();
                boolean confirmed = answer.equalsIgnoreCase("y") || answer.equals("بله");
                planner.delete(task, confirmed);
                System.out.println(confirmed ? "حذف شد" : "حذف لغو شد");
                return;
            }
            case "12" -> {
                var rows = planner.overdue();
                if (rows.isEmpty()) {
                    System.out.println("کار عقب‌افتاده ندارید");
                }
                rows.forEach(r -> {
                    System.out.print(r.listName() + " | ");
                    show(r.task());
                });
                return;
            }
            case "?" -> {
                System.out.println("1 ثبت‌نام، 2 ورود، 3 خروج، 4 تا 6 ایجاد، نمایش و حذف فهرست");
                System.out.println("7 افزودن، 8 نمایش، 9 ویرایش، 10 وضعیت، 11 حذف، 12 عقب‌افتاده، 0 پایان");
                return;
            }
            default -> throw new IllegalArgumentException("گزینه نامعتبر است");
        }
        System.out.println("عملیات موفق بود");
    }

    private void edit() {
        long task = id("کار");
        show(planner.ownedTask(task));
        System.out.println("برای حفظ هر مقدار Enter بزنید");
        String title = ask("عنوان");
        String priority = ask("1 کم، 2 متوسط، 3 زیاد");
        String date = ask("مهلت YYYY-MM-DD یا - برای حذف");
        planner.edit(task, title.isEmpty() ? null : title, priority.isEmpty() ? null : priority,
                date.isEmpty() ? null : date.equals("-") ? "" : date);
    }
}
