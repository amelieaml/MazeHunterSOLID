import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class FabricaCelda {
    private static final Map<String, Supplier<Celda>> REGISTRO_BASE = new HashMap<>();
    private static FabricaCelda instancia;
    private final Map<String, Supplier<Celda>> registro = new HashMap<>();
    private int porcentaje;

    static {
        // Registrar tipos base (sin porcentaje)
        registrar("MURO", Muro::new);
        registrar("CAMINO", CaminoLibre::new);
        registrar("INICIO", Inicio::new);
        registrar("META", Meta::new);
        registrar("LLAVE", Llave::new);
        registrar("LLAVEBOMBA", LLaveBomba::new);
        registrar("CRISTAL", Cristal::new);
        registrar("BOMBA", Bomba::new);
        registrar("MUROROJO", MuroRojo::new);

        // IMPORTANTE: Registrar TRAMPA y VIDA con porcentaje 0 inicial
        // Se actualizarán cuando se conozca el porcentaje real
        registrar("TRAMPA", () -> new Trampa(0));
        registrar("VIDA", () -> new VidaExtra(0));

        // Registrar alias usando registrarAlias()
        registrarAlias(".", "CAMINO");
        registrarAlias("S", "INICIO");
        registrarAlias("X", "META");
        registrarAlias("C", "CRISTAL");
        registrarAlias("L", "LLAVE");
        registrarAlias("LB", "LLAVEBOMBA");
        registrarAlias("B", "BOMBA");
        registrarAlias("MR", "MUROROJO");
        registrarAlias("+", "VIDA");
        registrarAlias("T", "TRAMPA");

        // Crear instancia
        instancia = new FabricaCelda();
    }

    private FabricaCelda() {
        inicializarRegistro();
    }

    private void inicializarRegistro() {
        // Copiar todos los tipos del REGISTRO_BASE al registro de instancia
        registro.putAll(REGISTRO_BASE);
    }

    public static void registrar(String tipo, Supplier<Celda> creador) {
        String tipoUpper = tipo.toUpperCase();
        REGISTRO_BASE.put(tipoUpper, creador);
        if (instancia != null) {
            instancia.registro.put(tipoUpper, creador);
        }
    }

    public static void registrarAlias(String alias, String tipoOriginal) {
        String aliasUpper = alias.toUpperCase();
        String tipoUpper = tipoOriginal.toUpperCase();

        Supplier<Celda> creador = REGISTRO_BASE.get(tipoUpper);
        if (creador != null) {
            REGISTRO_BASE.put(aliasUpper, creador);
            if (instancia != null) {
                instancia.registro.put(aliasUpper, creador);
            }
        }
    }

    public static Celda crear(String tipo) {
        return instancia.crearInstancia(tipo);
    }

    private Celda crearInstancia(String tipo) {
        if (tipo == null) {
            return new CaminoLibre();
        }

        String tipoUpper = tipo.toUpperCase();
        Supplier<Celda> creador = registro.get(tipoUpper);
        if (creador == null) {
            // Si no encuentra el tipo, intentar ver si existe sin mayúsculas
            creador = registro.values().stream()
                    .filter(s -> {
                        Celda ejemplo = s.get();
                        return ejemplo.getClass().getSimpleName().toUpperCase().equals(tipoUpper);
                    })
                    .findFirst()
                    .orElse(null);

            if (creador == null) {
                throw new IllegalArgumentException("Tipo de celda no reconocido: " + tipo);
            }
        }

        return creador.get();
    }

    /**
     * Método CRÍTICO: Actualiza el porcentaje para TRAMPA y VIDA
     * Debe llamarse ANTES de crear laberintos con una dificultad específica
     */
    public static void configurarPorcentaje(int nuevoPorcentaje) {
        if (instancia != null) {
            instancia.porcentaje = nuevoPorcentaje;

            // Re-registrar TRAMPA y VIDA con el nuevo porcentaje
            registrar("TRAMPA", () -> new Trampa(nuevoPorcentaje));
            registrar("VIDA", () -> new VidaExtra(nuevoPorcentaje));

            // También actualizar los alias
            registrarAlias("+", "VIDA");
            registrarAlias("T", "TRAMPA");

            System.out.println("DEBUG: Porcentaje configurado a " + nuevoPorcentaje + "%");
        }
    }

    /**
     * Método auxiliar para verificar qué tipos están registrados
     */
    public static void mostrarTiposRegistrados() {
        System.out.println("Tipos registrados en FabricaCelda:");
        for (String tipo : REGISTRO_BASE.keySet()) {
            System.out.println("  - " + tipo);
        }
    }
}