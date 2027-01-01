package todo.model;

public record Account(long id, String username, PasswordHash password) {
    public Account {
        username = Rules.required(username, Integer.MAX_VALUE);
        java.util.Objects.requireNonNull(password);
    }
}
