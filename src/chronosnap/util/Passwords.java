package chronosnap.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Passwords {
    private static final int ITER = 65536;
    private Passwords() {}

    public static String hash(String pw) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return ITER + ":" + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(pbkdf2(pw, salt, ITER, 256));
    }

    public static boolean verify(String pw, String stored) {
        if (stored == null) return false;
        String[] p = stored.split(":");
        if (p.length != 3) return false;
        byte[] expected = Base64.getDecoder().decode(p[2]);
        byte[] actual = pbkdf2(pw, Base64.getDecoder().decode(p[1]), Integer.parseInt(p[0]), expected.length * 8);
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] pbkdf2(String pw, byte[] salt, int iter, int bits) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(pw.toCharArray(), salt, iter, bits)).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
