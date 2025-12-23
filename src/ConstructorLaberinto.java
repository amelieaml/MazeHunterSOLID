/**
 * Builder Pattern para construir FabricaLaberinto (OCP + SRP)
 */
public class ConstructorLaberinto {
    private GeneradorLaberinto generador;
    private DistribuidorElementos distribuidorCaminos;
    private DistribuidorElementos distribuidorMuros;
    private EstrategiaElementos estrategia;

    public ConstructorLaberinto conDificultad(EstrategiaElementos estrategia) {
        this.estrategia = estrategia;
        return this;
    }

    public ConstructorLaberinto conDificultad(String nombreDificultad) {
        EstrategiaElementos estrategia = FabricaEstrategias.crear(nombreDificultad);
        return conDificultad(estrategia);
    }

    public ConstructorLaberinto conGenerador(GeneradorLaberinto generador) {
        this.generador = generador;
        return this;
    }

    public ConstructorLaberinto conDistribuidorCaminos(DistribuidorElementos distribuidor) {
        this.distribuidorCaminos = distribuidor;
        return this;
    }

    public ConstructorLaberinto conDistribuidorMuros(DistribuidorElementos distribuidor) {
        this.distribuidorMuros = distribuidor;
        return this;
    }

    public FabricaLaberinto construir() {
        validarComponentes();
        return new FabricaLaberinto(generador, distribuidorCaminos, distribuidorMuros, estrategia);
    }

    private void validarComponentes() {
        if (generador == null) {
            generador = new GeneradorBacktracking();
        }

        if (distribuidorCaminos == null) {
            // Crear validador específico
            ValidadorCapacidadBasico validador = new ValidadorCapacidadBasico();
            // Crear distribuidor para elementos en CAMINOS
            distribuidorCaminos = new DistribuidorElementosCamino(
                    new ColocadorAleatorio(),
                    validador
            );
        }

        if (distribuidorMuros == null) {
            // Crear distribuidor para elementos en MUROS
            distribuidorMuros = new DistribuidorElementosMuro(
                    new ColocadorAleatorioMuros()
            );
        }

        if (estrategia == null) {
            throw new IllegalStateException("Estrategia de dificultad no especificada");
        }
    }
}