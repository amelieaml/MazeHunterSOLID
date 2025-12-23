import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Factory Method para crear estrategias de dificultad (OCP)
 * Permite registrar nuevas estrategias sin modificar esta clase
 */
public class FabricaEstrategias {
    private static final Map<String, Supplier<EstrategiaElementos>> REGISTRO =
            new HashMap<>();

    static {
        registrar("facil", EstrategiaFacil::new);
        registrar("media", EstrategiaMedia::new);
        registrar("dificil", EstrategiaDificil::new);
        registrar("avanzado", EstrategiaAvanzado::new);

        // Alias en español
        registrar("fácil", EstrategiaFacil::new);
        registrar("difícil", EstrategiaDificil::new);
    }

    public static void registrar(String nombre, Supplier<EstrategiaElementos> creador) {
        REGISTRO.put(nombre.toLowerCase(), creador);
    }

    public static EstrategiaElementos crear(String nombre) {
        Supplier<EstrategiaElementos> creador = REGISTRO.get(nombre.toLowerCase());
        if (creador == null) {
            throw new IllegalArgumentException("Dificultad no encontrada: " + nombre);
        }
        return creador.get();
    }

    public static String[] getDificultadesDisponibles() {
        return new String[]{"Fácil", "Media", "Difícil", "Avanzado"};
    }
}