package logneg;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class CodigoAcceso {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private CodigoAcceso() {
    }

    public static String generar() {
        return String.format(Locale.ROOT, "%08d", ALEATORIO.nextInt(100000000));
    }

    public static String sal() {
        byte[] bytes = new byte[16];
        ALEATORIO.nextBytes(bytes);
        return hex(bytes);
    }

    public static String hash(String codigo, String sal) {
        PBEKeySpec especificacion = new PBEKeySpec(codigo.toCharArray(), sal.getBytes(StandardCharsets.UTF_8), 120000, 256);
        try {
            return hex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacion).getEncoded());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        } finally {
            especificacion.clearPassword();
        }
    }

    public static boolean coincide(String codigo, String sal, String hash) {
        return codigo != null && codigo.matches("[0-9]{8}") && MessageDigest.isEqual(
                hash(codigo, sal).getBytes(StandardCharsets.US_ASCII), hash.getBytes(StandardCharsets.US_ASCII));
    }

    private static String hex(byte[] bytes) {
        StringBuilder resultado = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            resultado.append(String.format(Locale.ROOT, "%02x", b & 255));
        }
        return resultado.toString();
    }
}
