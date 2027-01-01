package todo.model;

public final class Rules {
    private Rules() {}

    /** Strip Unicode space separators as well as Java whitespace at both ends. */
    public static String strip(String input) {
        if (input == null) {
            return "";
        }
        int start = 0;
        int end = input.length();
        while (start < end && isSpace(input.charAt(start))) {
            start++;
        }
        while (end > start && isSpace(input.charAt(end - 1))) {
            end--;
        }
        return input.substring(start, end);
    }

    private static boolean isSpace(char value) {
        return Character.isWhitespace(value) || Character.isSpaceChar(value);
    }

    public static String required(String input, int limit) {
        String text = strip(input);
        if (text.isBlank() || text.codePointCount(0, text.length()) > limit) {
            throw new IllegalArgumentException("متن خالی یا بیش از حد مجاز است");
        }
        return text;
    }
}
