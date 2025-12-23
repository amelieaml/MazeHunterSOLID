import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase encargada de gestionar la informacion de datos del juego en formato JSON.
 *
 * <p>Esta clase implementa la interfaz {@link GuardarJson} y proporciona funcionalidades
 * completas para:</p>
 * <ul>
 *   <li>Crear y gestionar el archivo JSON de datos del juego</li>
 *   <li>Guardar y cargar el estado completo del juego en tiempo real</li>
 *   <li>Manejar la serialización y deserialización de objetos complejos</li>
 *   <li>Gestionar usuarios, partidas, laberintos y estadísticas</li>
 *   <li>Trabajar con datos encriptados para información sensible</li>
 * </ul>
 *
 * @author Gabriela Cantos, Steizy Fornica, Amelie Moreno
 * @version 2.0 (Corregido problemas de serialización)
 * @see GuardarJson
 * @see AdministradorUsuario
 * @see Usuario
 * @see Estadistica
 */
public class GestorJSON implements GuardarJson {
    /**
     * Nombre del archivo JSON donde se almacenan todos los datos del juego.
     */
    private static final String ARCHIVO_JSON = "datos_juego.json";

    protected ObjectMapper objectMapper;
    private AdministradorUsuario administradorUsuario;

    /**
     * Constructor que inicializa el gestor JSON con el administrador de usuarios.
     *
     * <p>Configura el ObjectMapper con las siguientes características:</p>
     * <ul>
     *   <li>Salida formateada con indentación</li>
     *   <li>Soporte para Java Time API (fechas)</li>
     *   <li>Tipado polimórfico para herencia</li>
     *   <li>Tolerancia a propiedades desconocidas</li>
     *   <li>Configuración para manejar objetos inmutables</li>
     * </ul>
     *
     * @param administradorUsuario Administrador de usuarios para operaciones de encriptación
     */
    public GestorJSON(AdministradorUsuario administradorUsuario) {
        this.administradorUsuario = administradorUsuario;
        this.objectMapper = new ObjectMapper();

        // Configuraciones básicas
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // IMPORTANTE: Configurar para ignorar propiedades desconocidas
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // IMPORTANTE: Para deserializar clases sin setters (objetos inmutables)
        this.objectMapper.configure(MapperFeature.USE_GETTERS_AS_SETTERS, false);
        this.objectMapper.configure(MapperFeature.AUTO_DETECT_GETTERS, true);
        this.objectMapper.configure(MapperFeature.AUTO_DETECT_IS_GETTERS, true);
        this.objectMapper.configure(MapperFeature.AUTO_DETECT_FIELDS, true);

        // Configuración para manejar tipos abstractos (Celda)


        // Deshabilitar características problemáticas
        this.objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        this.objectMapper.configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true);
        this.objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);

        // Configuración adicional para mejor rendimiento
        this.objectMapper.configure(DeserializationFeature.USE_JAVA_ARRAY_FOR_JSON_ARRAY, true);
        this.objectMapper.configure(SerializationFeature.WRITE_DATES_WITH_ZONE_ID, false);
    }

    /**
     * Crea el archivo JSON inicial si no existe.
     *
     * <p>Si el archivo no existe, lo crea e inicializa con una lista vacía de usuarios.
     * Si el archivo ya existe, no realiza ninguna acción.</p>
     *
     * @implNote Implementación del método de la interfaz {@link GuardarJson}
     */
    @Override
    public void crearArchivoJson() {
        try {
            File archivo = new File(ARCHIVO_JSON);
            if (!archivo.exists()) {
                archivo.createNewFile();
                objectMapper.writeValue(archivo, new ArrayList<Usuario>());
                System.out.println("📄 Archivo JSON creado exitosamente.");
            } else {
                System.out.println("ℹ️  Archivo JSON ya existe (tamaño: " + archivo.length() + " bytes).");
            }
        } catch (IOException e) {
            System.out.println("❌ Error al crear archivo JSON: " + e.getMessage());
        }
    }

    /**
     * Carga todos los usuarios desde el archivo JSON.
     *
     * @return Lista de todos los usuarios guardados, o lista vacía si el archivo no existe o está corrupto
     */
    public List<Usuario> cargarTodosLosUsuarios() {
        File archivo = new File(ARCHIVO_JSON);
        if (!archivo.exists() || archivo.length() == 0) {
            System.out.println("ℹ️  No existe archivo JSON o está vacío.");
            return new ArrayList<>();
        }

        try {
            System.out.println("⏳ Cargando usuarios del archivo JSON...");
            List<Usuario> usuarios = objectMapper.readValue(archivo,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Usuario.class));
            System.out.println("✅ Usuarios cargados exitosamente: " + usuarios.size());
            return usuarios;
        } catch (Exception e) {
            System.err.println("❌ Error al cargar usuarios del JSON: " + e.getMessage());
            System.err.println("⚠️  El archivo JSON podría estar corrupto. Se devolverá lista vacía.");
            return new ArrayList<>();
        }
    }

    /**
     * Guarda la lista completa de usuarios en el archivo JSON.
     *
     * @param usuarios Lista de usuarios a guardar
     * @throws IOException Si ocurre un error durante la escritura
     */
    public void guardarUsuarios(List<Usuario> usuarios) throws IOException {
        File archivo = new File(ARCHIVO_JSON);
        objectMapper.writeValue(archivo, usuarios);
    }

    /**
     * Muestra el contenido del archivo JSON de forma legible.
     *
     * <p>Desencripta la información del JSON para mostrar un resumen
     * del estado guardado del juego.</p>
     *
     * @implNote Implementación del método de la interfaz {@link GuardarJson}
     */
    @Override
    public void mostrarArchivoJson() {
        try {
            List<Usuario> usuarios = cargarTodosLosUsuarios();
            System.out.println("\n=== CONTENIDO DEL ARCHIVO JSON ===");
            System.out.println("Total usuarios: " + usuarios.size());

            for (Usuario usuario : usuarios) {
                try {
                    CifradorAES cifrado = new CifradorAES(usuario.getCorreo());
                    String correoDesencriptado = cifrado.descifrar();
                    System.out.println("\n📧 Usuario: " + correoDesencriptado);

                    if (usuario.getPartida() != null) {
                        System.out.println("🎮 Partida activa: SÍ");
                        Partida partida = usuario.getPartida();
                        if (partida.getLaberinto() != null) {
                            System.out.println("   Tamaño laberinto: " +
                                    partida.getLaberinto().getFilas() + "x" +
                                    partida.getLaberinto().getColumnas());
                        }
                        if (partida.getJugador() != null) {
                            System.out.println("   Vida jugador: " +
                                    partida.getJugador().getPuntosDeVida());
                        }
                    } else {
                        System.out.println("🎮 Partida activa: NO");
                    }

                    if (usuario.getEstadisticas() != null && !usuario.getEstadisticas().isEmpty()) {
                        System.out.println("📊 Estadísticas: " + usuario.getEstadisticas().size() + " partidas");
                    } else {
                        System.out.println("📊 Estadísticas: Ninguna");
                    }

                    System.out.println("─".repeat(50));

                } catch (Exception e) {
                    System.err.println("⚠️  Error procesando usuario: " + e.getMessage());
                    continue;
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error al leer archivo JSON: " + e.getMessage());
        }
    }

    /**
     * Guarda el estado completo del juego en tiempo real.
     *
     * <p>Este método se debe llamar después de cada movimiento importante y guarda:</p>
     * <ul>
     *   <li>Información del usuario</li>
     *   <li>Partida actual con todo su estado</li>
     *   <li>laberinto.Laberinto y posición del jugador</li>
     *   <li>Estadísticas acumuladas</li>
     * </ul>
     *
     * @param usuarioActual Usuario con el estado actual del juego a guardar
     * @throws IOException Si ocurre un error durante la escritura del archivo
     */
    public void guardarEstadoCompleto(Usuario usuarioActual) throws IOException {
        if (usuarioActual == null) {
            throw new IllegalArgumentException("Usuario actual no puede ser null");
        }

        try {
            // 1. Cargar usuarios existentes
            List<Usuario> todosLosUsuarios = cargarTodosLosUsuarios();
            String correoActualEncriptado = usuarioActual.getCorreo();

            if (correoActualEncriptado == null || correoActualEncriptado.isEmpty()) {
                throw new IllegalArgumentException("Correo del usuario actual no puede ser nulo o vacío");
            }

            // 2. Buscar y actualizar usuario existente
            boolean usuarioEncontrado = false;
            for (int i = 0; i < todosLosUsuarios.size(); i++) {
                Usuario usuarioGuardado = todosLosUsuarios.get(i);

                if (usuarioGuardado.getCorreo() != null &&
                        usuarioGuardado.getCorreo().equals(correoActualEncriptado)) {
                    todosLosUsuarios.set(i, usuarioActual);
                    usuarioEncontrado = true;
                    System.out.println("🔄 Usuario actualizado en el archivo JSON.");
                    break;
                }
            }

            // 3. Si no existe, agregarlo
            if (!usuarioEncontrado) {
                todosLosUsuarios.add(usuarioActual);
                System.out.println("➕ Usuario nuevo agregado al archivo JSON.");
            }

            // 4. Guardar la lista completa
            guardarUsuarios(todosLosUsuarios);

            // 5. Actualizar la lista en memoria
            if (administradorUsuario != null) {
                administradorUsuario.setUsuarios(new ArrayList<>(todosLosUsuarios));
            }

            System.out.println("💾 Estado del juego guardado exitosamente.");

        } catch (Exception e) {
            System.err.println("❌ Error crítico al guardar estado completo:");
            e.printStackTrace();
            throw new IOException("Error al guardar estado: " + e.getMessage(), e);
        }
    }

    /**
     * Carga la partida guardada de un usuario específico.
     *
     * <p>Busca en el archivo JSON el usuario correspondiente al correo proporcionado
     * y reinicia el estado del laberinto para garantizar consistencia al cargar.</p>
     *
     * @param correo Correo electrónico del usuario (en texto plano)
     * @return Objeto Usuario con toda su información y partida cargada, o null si no se encuentra
     * @throws IOException Si ocurre un error durante la lectura del archivo
     */
    public Usuario cargarPartidaUsuario(String correo) throws IOException {
        if (correo == null || correo.trim().isEmpty()) {
            System.out.println("⚠️  Correo no válido para cargar partida.");
            return null;
        }

        List<Usuario> usuarios = cargarTodosLosUsuarios();
        System.out.println("🔍 Buscando partida para: " + correo);

        for (Usuario usuario : usuarios) {
            try {
                if (usuario.getCorreo() == null) continue;
                CifradorAES cifrado = new CifradorAES(usuario.getCorreo());
                String correoDesencriptado = cifrado.descifrar();
                if (correoDesencriptado.equalsIgnoreCase(correo)) {
                    System.out.println("✅ Usuario encontrado en el archivo JSON.");

                    // Verificar y reparar el laberinto si existe
                    if (usuario.getPartida() != null && usuario.getPartida().getLaberinto() != null) {
                        Laberinto laberinto = usuario.getPartida().getLaberinto();

                        // 1. Verificar matriz
                        if (laberinto.getMatrizJuego() == null) {
                            System.out.println("⚠️  Matriz del laberinto es null, no se puede reparar.");
                            return usuario;
                        }

                        // 2. Reparar posiciones
                        ReparadorJSON reparador = new ReparadorJSON();
                        System.out.println("🛠️  Reparando posiciones del laberinto...");
                        reparador.repararPosiciones(laberinto);

                        // 3. Reiniciar estado de visitadas
                        reparador.reiniciarEstado(laberinto);

                        // 4. Asegurar que la meta no está visitada
                        Posicion fin = laberinto.getPosicionFinal();
                        if (fin != null) {
                            Celda celdaMeta = laberinto.getMatrizJuego()[fin.getX()][fin.getY()];
                            if (celdaMeta != null) {
                                celdaMeta.setVisitada(false);
                            }
                        }
                    }

                    System.out.println("✅ Partida cargada exitosamente para: " + correo);
                    return usuario;
                }
            } catch (Exception e) {
                System.err.println("⚠️  Error procesando usuario " + usuario.getCorreo() + ": " + e.getMessage());
                continue;
            }
        }

        System.out.println("⚠️  No se encontró partida guardada para: " + correo);
        return null;
    }

    /**
     * Guarda una nueva estadística cuando el usuario completa una partida.
     *
     * <p>Agrega la estadística a la lista del usuario y guarda inmediatamente
     * el estado completo para persistir el cambio.</p>
     *
     * @param usuario Usuario al que se le agregará la estadística
     * @param nuevaEstadistica Objeto Estadistica con los datos de la partida completada
     * @throws IOException Si ocurre un error durante el guardado
     */
    public void guardarEstadistica(Usuario usuario, Estadistica nuevaEstadistica) throws IOException {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no puede ser null");
        }

        if (nuevaEstadistica == null) {
            throw new IllegalArgumentException("Estadística no puede ser null");
        }

        if (usuario.getEstadisticas() == null) {
            usuario.setEstadisticas(new ArrayList<>());
        }

        usuario.getEstadisticas().add(nuevaEstadistica);
        guardarEstadoCompleto(usuario);
        System.out.println("📊 Estadística guardada exitosamente.");
    }

    /**
     * Limpia el archivo JSON corrupto y crea uno nuevo.
     *
     * <p>⚠️ ADVERTENCIA: Este método elimina todos los datos guardados.
     * Solo debe usarse cuando el archivo está irreparablemente corrupto.</p>
     */
    public void limpiarArchivoJsonCorrupto() {
        try {
            File archivo = new File(ARCHIVO_JSON);
            if (archivo.exists()) {
                System.out.println("⏳ Limpiando archivo JSON corrupto...");
                boolean deleted = archivo.delete();
                if (deleted) {
                    crearArchivoJson();
                    System.out.println("✅ Archivo JSON limpiado exitosamente.");
                } else {
                    System.out.println("❌ No se pudo eliminar el archivo corrupto.");
                }
            } else {
                System.out.println("ℹ️  No existe archivo JSON para limpiar.");
            }
        } catch (Exception e) {
            System.out.println("❌ Error al limpiar archivo JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Obtiene el ObjectMapper configurado.
     * Útil para operaciones de serialización/deserialización avanzadas.
     *
     * @return ObjectMapper configurado
     */
    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }
}