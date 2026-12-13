package pharmaflow.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/** Hachage des mots de passe. Format stocke : "sel$hash" (SHA-256 en hexadecimal). */
public final class PasswordUtil {

    private PasswordUtil() { }

    /** Cree la valeur a stocker en base pour un mot de passe donne. */
    public static String hash(String password) {
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        String salt = toHex(saltBytes);
        return salt + "$" + sha256(salt + password);
    }

    /** Verifie un mot de passe saisi par rapport a la valeur stockee. */
    public static boolean verify(String password, String stored) {
        if (stored == null) return false;
        int sep = stored.indexOf('$');
        if (sep < 0) return false;
        String salt = stored.substring(0, sep);
        String expected = stored.substring(sep + 1);
        return MessageDigest.isEqual(
                sha256(salt + password).getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return toHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
