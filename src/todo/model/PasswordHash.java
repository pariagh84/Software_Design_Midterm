package todo.model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public record PasswordHash(String salt, String digest) {
    private static final int ITERATIONS = 600_000;

    public static PasswordHash create(String raw) {
        if (raw == null || raw.isBlank() || raw.codePointCount(0, raw.length()) < 8) {
            throw new IllegalArgumentException("رمز عبور باید حداقل ۸ نویسه باشد");
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return new PasswordHash(Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(derive(raw, salt)));
    }

    private static byte[] derive(String raw, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(raw.toCharArray(), salt, ITERATIONS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("Password hashing unavailable", error);
        } finally {
            spec.clearPassword();
        }
    }

    public boolean matches(String raw) {
        return raw != null && MessageDigest.isEqual(Base64.getDecoder().decode(digest),
                derive(raw, Base64.getDecoder().decode(salt)));
    }

    @Override
    public String toString() {
        return "[protected]";
    }
}
