package modelo;

public enum ConexionRodante {
    BASICA("Básica"), COMPLETA("Completa");
    private final String etiqueta;
    ConexionRodante(String e) { etiqueta = e; }
    @Override public String toString() { return etiqueta; }
}
