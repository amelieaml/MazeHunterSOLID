public class Validar {
    private String texto;

    public Validar(String texto) {
        this.texto = texto;
    }
    /**
     * Verifica si una cadena contiene al menos un carácter en mayúscula.
     *
     * @param texto Texto a verificar
     * @return true si contiene al menos una mayúscula, false en caso contrario
     */
    public boolean contieneMayuscula() {
        for (char c : this.texto.toCharArray()) {
            if (Character.isUpperCase(c)) {
                return true;
            }
        }
        return false;
    }
    /**
            * Verifica si una cadena contiene al menos un carácter especial.
            * Los caracteres especiales considerados son: !@#$%^&*()_+-=[]{};':"|,.<>/?
            *
            * @param texto Texto a verificar
     * @return true si contiene al menos un carácter especial, false en caso contrario
     */
    public boolean contieneCaracterEspecial() {
        String caracteresEspeciales = "!@#$%^&*()_+-=[]{};':\"|,.<>/?";
        for (char c : this.texto.toCharArray()) {
            if (caracteresEspeciales.indexOf(c) != -1) {
                return true;
            }
        }
        return false;
    }
}
