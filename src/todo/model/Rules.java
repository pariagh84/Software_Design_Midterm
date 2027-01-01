package todo.model;

public final class Rules {
    private Rules() {}

    public static String required(String input, int limit) {
        String text = input == null ? "" : input.strip();
        if (text.isBlank() || text.codePointCount(0, text.length()) > limit) {
            throw new IllegalArgumentException("متن خالی یا بیش از حد مجاز است");
        }
        return text;
    }
}
