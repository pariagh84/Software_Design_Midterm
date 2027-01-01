package todo.service;

import todo.model.Account;
import todo.model.PasswordHash;
import todo.model.Rules;
import todo.repository.AccountRepository;

public final class AuthService {
    private final AccountRepository accounts;
    private Account current;

    public AuthService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    private void requireGuest() {
        if (current != null) {
            throw new IllegalArgumentException("ابتدا خارج شوید");
        }
    }

    public void register(String name, String password) {
        requireGuest();
        String key = Rules.required(name, Integer.MAX_VALUE);
        if (accounts.find(key).isPresent()) {
            throw new IllegalArgumentException("نام کاربری تکراری است");
        }
        Account account = new Account(accounts.nextId(), key, PasswordHash.create(password));
        accounts.save(account);
    }

    public void login(String name, String password) {
        requireGuest();
        Account account = accounts.find(Rules.strip(name)).orElse(null);
        if (account == null || !account.password().matches(password)) {
            throw new IllegalArgumentException("نام کاربری یا رمز عبور اشتباه است");
        }
        current = account;
    }

    public void logout() {
        userId();
        current = null;
    }

    public long userId() {
        if (current == null) {
            throw new IllegalArgumentException("ابتدا وارد شوید");
        }
        return current.id();
    }
}
