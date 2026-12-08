package sinarmart.util;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Pemeriksaan kata sandi. Database {@code sinar_mart} menyimpan hash bcrypt
 * ({@code $2y$...}); hash SHA-256 lama tetap didukung agar dump database
 * versi sebelumnya tidak langsung rusak.
 */
public final class KataSandi {

    private KataSandi() {
    }

    /** Mengembalikan true bila {@code password} cocok dengan hash tersimpan. */
    public static boolean cocok(String password, String hash) {
        if (password == null || hash == null || hash.isBlank()) {
            return false;
        }
        String h = hash.trim();
        if (h.startsWith("$2")) {
            // PHP menulis $2y$, jBCrypt hanya mengenal $2a$; keduanya kompatibel.
            String normal = h.replaceFirst("^\\$2[aby]\\$", "\\$2a\\$");
            try {
                return BCrypt.checkpw(password, normal);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return sha256(password).equalsIgnoreCase(h);
    }

    public static String sha256(String teks) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hasil = md.digest(teks.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hasil.length * 2);
            for (byte b : hasil) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    /** Membuat hash bcrypt baru; dipakai unit test dan pembuatan akun. */
    public static String hashBcrypt(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }
}
