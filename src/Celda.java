import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "tipo"
)

@JsonSubTypes({
        @JsonSubTypes.Type(value = Muro.class, name = "muro"),
        @JsonSubTypes.Type(value = CaminoLibre.class, name = "camino"),
        @JsonSubTypes.Type(value = Inicio.class, name = "inicio"),
        @JsonSubTypes.Type(value = Meta.class, name = "meta"),
        @JsonSubTypes.Type(value = Trampa.class, name = "trampa"),
        @JsonSubTypes.Type(value = Cristal.class, name = "cristal"),
        @JsonSubTypes.Type(value = Llave.class, name = "llave"),
        @JsonSubTypes.Type(value = VidaExtra.class, name = "vidaextra"),
        @JsonSubTypes.Type(value = LLaveBomba.class, name = "llavebomba"),
        @JsonSubTypes.Type(value = MuroRojo.class, name = "muroRojo"),
        @JsonSubTypes.Type(value = Bomba.class, name = "bomba")
})

public abstract class Celda {
    private boolean transitable;
    private String representacion;
    private boolean visitada;

    public Celda() {}

    public Celda(String representacion, boolean transitable) {
        this.representacion = representacion;
        this.transitable = transitable;
        this.visitada = false;
    }

    public void interactuar(Jugador jugador) {
        if (this instanceof Comportamiento) {
            ((Comportamiento) this).comportamiento(jugador);
        }else{
            setVisitada(true);
        }
    }

    public boolean isTransitable() { return transitable; }
    public void setTransitable(boolean transitable) { this.transitable = transitable; }
    public String getRepresentacion() { return representacion; }
    public void setRepresentacion(String representacion) { this.representacion = representacion; }
    public boolean isVisitada() { return visitada; }
    public void setVisitada(boolean visitada) { this.visitada = visitada; }
}