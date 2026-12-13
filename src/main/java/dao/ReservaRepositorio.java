package dao;

import java.util.List;
import java.util.Optional;
import modelo.Huesped;
import modelo.Reserva;
import modelo.TipoReserva;

public interface ReservaRepositorio {
    void guardarHuesped(Huesped h);
    List<Huesped> listarHuespedes();
    boolean existeCodigo(String codigo);
    void insertar(Reserva r);
    void actualizar(Reserva r);
    void eliminar(String codigo);
    Optional<Reserva> buscar(String codigo);
    List<Reserva> listar();
    int contarPorHuesped(String rut);
    int contarActivasPorTipo(TipoReserva tipo);
}
