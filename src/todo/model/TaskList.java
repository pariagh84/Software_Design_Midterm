package todo.model;

public record TaskList(long id, long ownerId, String name) {
    public TaskList {
        name = Rules.required(name, 40);
    }
}
