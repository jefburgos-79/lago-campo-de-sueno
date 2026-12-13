package modelo;

import excepcion.ValidacionException;

public class Huesped {
    private final String rut;
    private String nombre;
    private String telefono;

    public Huesped(String rut, String nombre, String telefono) throws ValidacionException {
        this.rut = Validador.rut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }
    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public void setNombre(String n) throws ValidacionException { nombre = Validador.texto(n, "Nombre completo"); }
    public void setTelefono(String t) throws ValidacionException { telefono = Validador.telefono(t); }
    @Override public String toString() { return nombre + " (" + rut + ")"; }
}
