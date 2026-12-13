package prueba;

import dao.ReservaRepositorio;
import java.util.*;
import modelo.*;

public class MemoriaRepo implements ReservaRepositorio {
    private final Map<String, Reserva> reservas = new LinkedHashMap<>();
    private final Map<String, Huesped> huespedes = new LinkedHashMap<>();
    public void guardarHuesped(Huesped h) { huespedes.put(h.getRut(), h); }
    public List<Huesped> listarHuespedes() { return new ArrayList<>(huespedes.values()); }
    public boolean existeCodigo(String c) { return reservas.containsKey(c); }
    public void insertar(Reserva r) { reservas.put(r.getCodigo(), r); }
    public void actualizar(Reserva r) { reservas.put(r.getCodigo(), r); }
    public void eliminar(String c) { reservas.remove(c); }
    public Optional<Reserva> buscar(String c) { return Optional.ofNullable(reservas.get(c)); }
    public List<Reserva> listar() { return new ArrayList<>(reservas.values()); }
    public int contarPorHuesped(String rut) {
        return (int) reservas.values().stream().filter(r -> r.getHuesped().getRut().equals(rut)).count();
    }
    public int contarActivasPorTipo(TipoReserva t) {
        return (int) reservas.values().stream()
                .filter(r -> r.getTipo() == t && !r.getEstado().esUltimo()).count();
    }
}
