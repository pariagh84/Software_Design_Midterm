package todo.error;

/** Storage failure, distinct from an absent search result. */
public final class RepositoryException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RepositoryException() {
        super("خطا در دسترسی به داده‌ها");
    }
}
