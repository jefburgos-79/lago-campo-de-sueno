package modelo;

import excepcion.ValidacionException;
import java.time.LocalDate;
import java.util.regex.Pattern;

public abstract class Reserva {
    public static final Pattern FORMATO_CODIGO = Pattern.compile("^(CAR|CAB|ROD)-\\d{4}$");

    private final TipoReserva tipo;
    private final String codigo;
    private Huesped huesped;
    private LocalDate fechaLlegada;
    private int noches;
    private int personas;
    private Estado estado = Estado.RESERVADA;

    protected Reserva(TipoReserva tipo, String codigo, Huesped huesped,
                      LocalDate fechaLlegada, int noches, int personas) throws ValidacionException {
        this.tipo = tipo;
        this.codigo = Validador.formato(codigo, FORMATO_CODIGO, "Código", "CAB-0012");
        if (!this.codigo.startsWith(tipo.prefijo() + "-"))
            throw new ValidacionException("El código de " + tipo + " debe comenzar con " + tipo.prefijo() + "-.");
        setHuesped(huesped);
        setFechaLlegada(fechaLlegada);
        setNoches(noches);
        setPersonas(personas);
    }

    public abstract long calcularValor();

    public TipoReserva getTipo() { return tipo; }
    public String getCodigo() { return codigo; }
    public Huesped getHuesped() { return huesped; }
    public LocalDate getFechaLlegada() { return fechaLlegada; }
    public int getNoches() { return noches; }
    public int getPersonas() { return personas; }
    public Estado getEstado() { return estado; }

    public void setHuesped(Huesped h) throws ValidacionException {
        if (h == null) throw new ValidacionException("Debe seleccionar o registrar un huésped.");
        huesped = h;
    }
    public void setFechaLlegada(LocalDate f) throws ValidacionException {
        if (f == null) throw new ValidacionException("La fecha de llegada es obligatoria.");
        fechaLlegada = f;
    }
    public void setNoches(int n) throws ValidacionException { noches = Validador.rango(n, 1, 30, "Noches"); }
    public void setPersonas(int p) throws ValidacionException { personas = Validador.rango(p, 1, 10, "Personas"); }
    public void setEstado(Estado e) { estado = e; }
}
