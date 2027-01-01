package todo.model;

import java.time.LocalDate;

/** A null due date denotes an unscheduled task. */
public record Details(String title, Priority priority, LocalDate due) {
    public Details {
        title = Rules.required(title, 80);
        if (priority == null) {
            throw new IllegalArgumentException("اولویت نامعتبر است");
        }
    }

    public void validateDate(LocalDate today) {
        if (due != null && due.isBefore(today)) {
            throw new IllegalArgumentException("مهلت نمی‌تواند در گذشته باشد");
        }
    }
}
