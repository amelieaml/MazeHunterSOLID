import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.ArrayList;
import java.util.Base64;
public class CifradorAES {
    private SecretKey claveSecreta;
    private String texto;
    private static final String CLAVE_FIJA_BASE64 = "A1B2C3D4E5F6G7H8";
    /**
     * Clave fija utilizada para el cifrado AES (16 caracteres exactos).
     */
    public CifradorAES(String texto) {
        try {
            this.claveSecreta = generarClaveFija();
        } catch (Exception e) {
            System.err.println("Error al inicializar: " + e.getMessage());
        }
        this.texto = texto;

    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    /**
     * Genera una clave fija para cifrado AES basada en la constante definida.
     *
     * @return SecretKey configurada para AES
     * @throws RuntimeException Si ocurre un error durante la generación de la clave
     */
    private SecretKey generarClaveFija() {
        try {
            // Usar siempre la misma clave
            byte[] claveBytes = CLAVE_FIJA_BASE64.getBytes("UTF-8");
            return new SecretKeySpec(claveBytes, "AES");
        } catch (Exception e) {
            throw new RuntimeException("Error creando clave fija", e);
        }
    }
    /**
     * Cifra un texto usando el algoritmo AES en modo ECB.
     *
     * @param texto Texto en plano a cifrar
     * @return Texto cifrado en formato Base64
     * @throws RuntimeException Si ocurre un error durante el cifrado
     */
    public String cifrar() {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, claveSecreta);
            byte[] textoCifrado = cipher.doFinal(this.texto.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(textoCifrado);
        } catch (Exception e) {
            throw new RuntimeException("Error cifrando datos", e);
        }
    }
    /**
     * Descifra un texto previamente cifrado con AES.
     *
     * @param textoCifrado Texto cifrado en formato Base64
     * @return Texto descifrado en plano
     * @throws RuntimeException Si ocurre un error durante el descifrado
     */
    public String descifrar() {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, claveSecreta);
            byte[] textoPlano = cipher.doFinal(Base64.getDecoder().decode(this.texto));
            return new String(textoPlano, "UTF-8");
        } catch (Exception e) {
            throw new RuntimeException("Error descifrando datos", e);
        }
    }

}
