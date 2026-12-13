package servicio;

import dao.ReservaRepositorio;
import excepcion.ReglaNegocioException;
import java.util.List;
import modelo.*;

public class ReservaService {
    public static final int MAX_RESERVAS_POR_HUESPED = 4;
    public static final int RESERVAS_PARA_DESCUENTO = 3;
    public static final double DESCUENTO = 0.10;

    private final ReservaRepositorio repo;

    public ReservaService(ReservaRepositorio repo) { this.repo = repo; }

    public List<Reserva> listar() { return repo.listar(); }
    public List<Huesped> listarHuespedes() { return repo.listarHuespedes(); }

    public Reserva buscar(String codigo) throws ReglaNegocioException {
        return repo.buscar(codigo)
                .orElseThrow(() -> new ReglaNegocioException("La reserva " + codigo + " no existe."));
    }

    public void registrar(Reserva r) throws ReglaNegocioException {
        if (repo.existeCodigo(r.getCodigo()))
            throw new ReglaNegocioException("Ya existe una reserva con el código " + r.getCodigo() + ".");
        validarLimitePorHuesped(r.getHuesped().getRut());
        validarCapacidad(r.getTipo());
        repo.guardarHuesped(r.getHuesped());
        repo.insertar(r);
    }

    public void actualizar(Reserva r) throws ReglaNegocioException {
        Reserva original = buscar(r.getCodigo());
        validarEditable(original);
        if (!original.getHuesped().getRut().equals(r.getHuesped().getRut()))
            validarLimitePorHuesped(r.getHuesped().getRut());
        repo.guardarHuesped(r.getHuesped());
        repo.actualizar(r);
    }

    public void eliminar(String codigo) throws ReglaNegocioException {
        validarEditable(buscar(codigo));
        repo.eliminar(codigo);
    }

    public Estado avanzarEstado(String codigo) throws ReglaNegocioException {
        Reserva r = buscar(codigo);
        Estado siguiente = r.getEstado().siguiente();
        if (siguiente == null)
            throw new ReglaNegocioException("La reserva " + codigo + " ya está Finalizada y no puede avanzar.");
        r.setEstado(siguiente);
        repo.actualizar(r);
        return siguiente;
    }

    void validarEditable(Reserva r) throws ReglaNegocioException {
        if (r.getEstado().esUltimo())
            throw new ReglaNegocioException("La reserva " + r.getCodigo()
                    + " está Finalizada: no puede editarse ni eliminarse.");
    }

    void validarLimitePorHuesped(String rut) throws ReglaNegocioException {
        if (repo.contarPorHuesped(rut) >= MAX_RESERVAS_POR_HUESPED)
            throw new ReglaNegocioException("El huésped " + rut + " ya tiene "
                    + MAX_RESERVAS_POR_HUESPED + " reservas, que es el máximo permitido.");
    }

    void validarCapacidad(TipoReserva tipo) throws ReglaNegocioException {
        if (repo.contarActivasPorTipo(tipo) >= tipo.capacidad())
            throw new ReglaNegocioException("No hay disponibilidad de " + tipo
                    + ": el camping solo tiene " + tipo.capacidad() + " y están todas ocupadas.");
    }

    public long valorFinal(Reserva r, int reservasDelHuesped) {
        long base = r.calcularValor();
        return reservasDelHuesped >= RESERVAS_PARA_DESCUENTO
                ? Math.round(base * (1 - DESCUENTO)) : base;
    }

    public String mensajeEliminar(Reserva r) {
        String texto = "¿Eliminar la reserva " + r.getCodigo() + "?";
        if (r instanceof Reembolsable rb)
            texto += "\nSe reembolsarían $" + String.format("%,d", rb.calcularReembolso()).replace(',', '.') + ".";
        else
            texto += "\nEste tipo de reserva no tiene reembolso.";
        return texto;
    }
}
