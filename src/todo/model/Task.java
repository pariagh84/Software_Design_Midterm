package todo.model;

import java.time.LocalDate;

public record Task(long id, long listId, Details details, boolean done) {
    public Task {
        java.util.Objects.requireNonNull(details);
    }

    public Task edit(Details replacement) {
        if (done) {
            throw new IllegalArgumentException("کار انجام‌شده قابل ویرایش نیست");
        }
        return new Task(id, listId, replacement, false);
    }

    public Task changeStatus(boolean value) {
        if (done == value) {
            throw new IllegalArgumentException("وضعیت فعلی همین است");
        }
        return new Task(id, listId, details, value);
    }

    public boolean isOverdue(LocalDate today) {
        return !done && details.due() != null && details.due().isBefore(today);
    }
}
