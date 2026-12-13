package modelo;

public enum Estado {
    RESERVADA("Reservada"), EN_ESTADIA("En estadía"), FINALIZADA("Finalizada");

    private final String etiqueta;
    Estado(String etiqueta) { this.etiqueta = etiqueta; }

    public Estado siguiente() {
        return esUltimo() ? null : values()[ordinal() + 1];
    }
    public boolean esUltimo() { return this == FINALIZADA; }
    @Override public String toString() { return etiqueta; }
}
