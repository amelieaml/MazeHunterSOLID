import javax.mail.internet.InternetAddress;
import java.util.ArrayList;

/**
 * Clase encargada de gestionar los usuarios del sistema.
 *
 * <p>Esta clase proporciona funcionalidades para:</p>
 * <ul>
 *   <li>Registrar nuevos usuarios</li>
 *   <li>Validar credenciales de inicio de sesión</li>
 *   <li>Recuperar contraseñas</li>
 *   <li>Cifrar y descifrar datos sensibles usando AES</li>
 *   <li>Validar formato de correo electrónico y contraseñas</li>
 * </ul>
 *
 *
 * @author Gabriela Cantos, Steizy Fornica, Amelie Moreno
 * @version 1.0
 * @see Usuario
 * @see GestorJSON
 */
public class AdministradorUsuario {

    private ArrayList<Usuario> usuarios;

    /**
     * Constructor principal que inicializa el administrador de usuarios.
     *
     * @param usuarios Lista de usuarios existentes en el sistema
     */
    public AdministradorUsuario(ArrayList<Usuario> usuarios) {
        this.usuarios = usuarios;

    }

    /**
     * Getters and Setters.
     */
    public ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }
    public void setUsuarios(ArrayList<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    /**
     * Busca si un correo electrónico ya está registrado en el sistema.
     *
     * @param correo Correo electrónico a buscar (en texto plano)
     * @return true si el correo existe, false en caso contrario
     */
    public boolean buscarCorreo(String correo) {

        for (Usuario usuario : usuarios) {
            try {
                CifradorAES descifrar = new CifradorAES(usuario.getCorreo());
                String correoDescifrado = descifrar.descifrar();
                if (correo.toLowerCase().equals(correoDescifrado.toLowerCase())) {
                    return true;
                }
            } catch (Exception e) {
                System.err.println("Error descifrando correo para usuario: " + e.getMessage());
                continue;
            }
        }
        return false;
    }

    /**
     * Busca un usuario por su correo electrónico.
     *
     * @param correo Correo electrónico del usuario a buscar (en texto plano)
     * @return El objeto Usuario si se encuentra, null en caso contrario
     */
    public Usuario buscarUsuario(String correo) {
        for (Usuario usuario : usuarios) {
            try {
                CifradorAES descifrar = new CifradorAES(usuario.getCorreo());
                String correoDescifrado = descifrar.descifrar();
                if (correo.toLowerCase().equals(correoDescifrado.toLowerCase())) {
                    return usuario;
                }
            } catch (Exception e) {
                System.err.println("Error descifrando correo para usuario: " + e.getMessage());
                continue;
            }
        }
        return null;
    }

    /**
     * Valida las credenciales de un usuario (correo y contraseña).
     *
     * @param correo Correo electrónico del usuario (texto plano)
     * @param contrasenia Contraseña del usuario (texto plano)
     * @return true si las credenciales son válidas, false en caso contrario
     */
    public boolean validarUsuario(String correo, String contrasenia) {
        for (Usuario usuario : usuarios) {
            try {
                CifradorAES descifrar = new CifradorAES(usuario.getCorreo());
                String correoAlmacenadoDescifrado = descifrar.descifrar();  // Descifrar lo almacenado y comparar con lo ingresado
                descifrar.setTexto(usuario.getContrasenia());
                String contraseniaAlmacenadaDescifrada = descifrar.descifrar();

                if (correoAlmacenadoDescifrado.toLowerCase().equals(correo.toLowerCase()) &&
                        contraseniaAlmacenadaDescifrada.equals(contrasenia)) {
                    return true;
                }
            } catch (Exception e) {
                System.err.println("Error validando usuario: " + e.getMessage());
                continue;
            }
        }
        return false;
    }

    /**
     * Valida el formato de un correo electrónico.
     *
     * @param correo Correo electrónico a validar
     * @return true si el formato es válido, false en caso contrario
     */
    public boolean validarCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            return false;
        }
        try {
            InternetAddress correoAddr = new InternetAddress(correo.trim());
            correoAddr.validate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Valida que una contraseña cumpla con los requisitos de seguridad:
     * <ul>
     *   <li>Longitud mínima de 6 caracteres</li>
     *   <li>Al menos una letra mayúscula</li>
     *   <li>Al menos un carácter especial</li>
     * </ul>
     *
     * @param contrasenia Contraseña a validar
     * @return true si la contraseña cumple con todos los requisitos, false en caso contrario
     */
    public boolean validarContrasenia(String contrasenia) {
        Validar contraseniav= new Validar(contrasenia);

        if (contrasenia == null || contrasenia.isEmpty()) {
            return false;
        }
        if (contrasenia.length() < 6) {
            return false;
        }
        if (!contraseniav.contieneMayuscula()) {
            return false;
        }
        if (!contraseniav.contieneCaracterEspecial()) {
            return false;
        }
        return true;
    }

    /**
     * Registra un nuevo usuario en el sistema.
     *
     * <p>Realiza las siguientes validaciones:</p>
     * <ul>
     *   <li>Correo no vacío y formato válido</li>
     *   <li>Contraseña no vacía y cumple requisitos de seguridad</li>
     *   <li>Correo no duplicado</li>
     * </ul>
     *
     * @param correo Correo electrónico del nuevo usuario
     * @param contrasenia Contraseña del nuevo usuario
     * @return El objeto Usuario creado si el registro es exitoso, null en caso de error
     */
    public Usuario registrar(String correo, String contrasenia) {
        if (correo == null || correo.trim().isEmpty()) {
            System.out.println(" Error: El correo electrónico no puede estar vacío");
            return null;
        }
        if (contrasenia == null || contrasenia.trim().isEmpty()) {
            System.out.println(" Error: La contraseña no puede estar vacía");
            return null;
        }
        if (!validarCorreo(correo)) {
            System.out.println(" Error: Correo electrónico no válido");
            return null;
        }
        if (!validarContrasenia(contrasenia)) {
            System.out.println(" Error: Contraseña no válida. Debe tener al menos 6 caracteres, una mayúscula y un carácter especial");
            return null;
        }
        if (buscarCorreo(correo.toLowerCase())) {
            System.out.println(" Error: El correo electrónico ya está registrado");
            return null;
        }

        Laberinto laberinto = null;
        Jugador jugador = null;
        Partida partida = null;
        ArrayList<Estadistica> estadisticas = new ArrayList<>();

        // CIFRAR antes de guardar
        CifradorAES cifrado = new CifradorAES(correo);
        String correoCifrado = cifrado.cifrar();
        cifrado.setTexto(contrasenia);
        String contraseniaCifrada = cifrado.cifrar();

        Usuario usuario = new Usuario(correoCifrado, contraseniaCifrada, partida, estadisticas);
        this.usuarios.add(usuario);

        //System.out.println(" Usuario registrado exitosamente.");
        return usuario;

    }


    /**
     * Obtiene el correo electrónico descifrado de un usuario.
     *
     * @param usuario Usuario del cual obtener el correo
     * @return Correo electrónico en texto plano
     */
    public String obtenerCorreoDescifrado(Usuario usuario) {
        CifradorAES cifrado = new CifradorAES(usuario.getCorreo());
        return cifrado.descifrar();
    }

    /**
     * Obtiene la contraseña descifrada de un usuario.
     *
     * @param usuario Usuario del cual obtener la contraseña
     * @return Contraseña en texto plano
     */
    public String obtenerContraseniaDescifrada(Usuario usuario) {
        CifradorAES cifrado = new CifradorAES(usuario.getContrasenia());
        return cifrado.descifrar();
    }

    /**
     * Recupera y muestra la contraseña de un usuario dado su correo electrónico.
     *
     * @param correo Correo electrónico del usuario que solicita la recuperación
     */
    public void recuperarContrasenia(String correo) {
        Usuario usuario = buscarUsuario(correo.toLowerCase());
        if (usuario != null) {
            String contraseniaDescifrada = obtenerContraseniaDescifrada(usuario);
            System.out.println("La contraseña de su correo es: " + contraseniaDescifrada);
        } else {
            System.out.println("Error: Correo no encontrado en el sistema");
        }
    }

}