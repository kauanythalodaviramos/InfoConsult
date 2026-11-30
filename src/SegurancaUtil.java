import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class SegurancaUtil {
    private static final byte[] KEY_BYTES = "PI3_SEGURANCA_26".getBytes(StandardCharsets.UTF_8);
    private static final String ALGORITMO = "AES/CBC/PKCS5Padding";

    public static String criptografar(String textoPlano) throws Exception {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        SecretKeySpec chave = new SecretKeySpec(KEY_BYTES, "AES");
        Cipher cipher = Cipher.getInstance(ALGORITMO);
        cipher.init(Cipher.ENCRYPT_MODE, chave, ivSpec);

        byte[] textoCifrado = cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));

        // Concatena IV (16 bytes) + texto cifrado para envio seguro
        byte[] pacoteCompleto = new byte[iv.length + textoCifrado.length];
        System.arraycopy(iv, 0, pacoteCompleto, 0, iv.length);
        System.arraycopy(textoCifrado, 0, pacoteCompleto, iv.length, textoCifrado.length);

        return Base64.getEncoder().encodeToString(pacoteCompleto);
    }

    public static String descriptografar(String pacoteBase64) throws Exception {
        byte[] pacoteCompleto = Base64.getDecoder().decode(pacoteBase64);

        byte[] iv = Arrays.copyOfRange(pacoteCompleto, 0, 16);
        byte[] textoCifrado = Arrays.copyOfRange(pacoteCompleto, 16, pacoteCompleto.length);

        SecretKeySpec chave = new SecretKeySpec(KEY_BYTES, "AES");
        Cipher cipher = Cipher.getInstance(ALGORITMO);
        cipher.init(Cipher.DECRYPT_MODE, chave, new IvParameterSpec(iv));

        return new String(cipher.doFinal(textoCifrado), StandardCharsets.UTF_8);
    }
}