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
    private static final int TAMANHO_IV = 16;

    public static String criptografar(String textoPlano) throws Exception {
        if (textoPlano == null || textoPlano.isEmpty()) {
            throw new IllegalArgumentException("Conteúdo inválido para cifragem.");
        }

        byte[] iv = new byte[TAMANHO_IV];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITMO);
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY_BYTES, "AES"), new IvParameterSpec(iv));

        byte[] textoCifrado = cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));
        byte[] pacoteCompleto = new byte[TAMANHO_IV + textoCifrado.length];

        System.arraycopy(iv, 0, pacoteCompleto, 0, TAMANHO_IV);
        System.arraycopy(textoCifrado, 0, pacoteCompleto, TAMANHO_IV, textoCifrado.length);

        return Base64.getEncoder().encodeToString(pacoteCompleto);
    }

    public static String descriptografar(String pacoteBase64) throws Exception {
        if (pacoteBase64 == null || pacoteBase64.isBlank()) {
            throw new IllegalArgumentException("Pacote vazio ou nulo recebido.");
        }

        byte[] pacoteCompleto = Base64.getDecoder().decode(pacoteBase64);
        if (pacoteCompleto.length <= TAMANHO_IV) {
            throw new IllegalArgumentException("Pacote cifrado corrompido ou incompleto.");
        }

        byte[] iv = Arrays.copyOfRange(pacoteCompleto, 0, TAMANHO_IV);
        byte[] textoCifrado = Arrays.copyOfRange(pacoteCompleto, TAMANHO_IV, pacoteCompleto.length);

        Cipher cipher = Cipher.getInstance(ALGORITMO);
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(KEY_BYTES, "AES"), new IvParameterSpec(iv));

        return new String(cipher.doFinal(textoCifrado), StandardCharsets.UTF_8);
    }
}