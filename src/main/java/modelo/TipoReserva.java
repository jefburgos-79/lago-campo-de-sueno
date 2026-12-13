package modelo;

public enum TipoReserva {
    CARPA("Sitio de carpa", "CAR", 8),
    CABANA("Cabaña", "CAB", 4),
    CASA_RODANTE("Casa rodante", "ROD", 3);

    private final String etiqueta;
    private final String prefijo;
    private final int capacidad;

    TipoReserva(String etiqueta, String prefijo, int capacidad) {
        this.etiqueta = etiqueta; this.prefijo = prefijo; this.capacidad = capacidad;
    }
    public String prefijo() { return prefijo; }
    public int capacidad() { return capacidad; }
    @Override public String toString() { return etiqueta; }
}
