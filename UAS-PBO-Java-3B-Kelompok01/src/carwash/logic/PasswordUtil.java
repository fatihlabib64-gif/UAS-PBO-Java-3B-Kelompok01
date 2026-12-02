package carwash.logic;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/** Password tidak disimpan apa adanya: yang disimpan hanya SHA-256(salt + password). */
public final class PasswordUtil {
    private static final SecureRandom ACAK = new SecureRandom();

    private PasswordUtil() { }

    public static String buatSalt() {
        byte[] b = new byte[8];
        ACAK.nextBytes(b);
        return keHex(b);
    }

    /** Hasilnya sama dengan SHA2(CONCAT(salt, password), 256) di MySQL. */
    public static String hash(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return keHex(md.digest((salt + password).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean cocok(String password, String salt, String hashTersimpan) {
        // dibandingkan dengan waktu konstan
        return MessageDigest.isEqual(hash(salt, password).getBytes(StandardCharsets.US_ASCII),
                                     hashTersimpan.toLowerCase().getBytes(StandardCharsets.US_ASCII));
    }

    private static String keHex(byte[] data) {
        StringBuilder sb = new StringBuilder();
        for (byte x : data) sb.append(String.format("%02x", x));
        return sb.toString();
    }
}
