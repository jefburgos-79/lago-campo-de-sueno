package modelo;

import excepcion.ValidacionException;
import java.time.LocalDate;

public class ReservaCasaRodante extends Reserva implements Reembolsable {
    private int largoMetros;
    private ConexionRodante conexion;

    public ReservaCasaRodante(String codigo, Huesped h, LocalDate fecha, int noches, int personas,
                              int largoMetros, ConexionRodante conexion) throws ValidacionException {
        super(TipoReserva.CASA_RODANTE, codigo, h, fecha, noches, personas);
        setLargoMetros(largoMetros);
        setConexion(conexion);
    }
    public int getLargoMetros() { return largoMetros; }
    public ConexionRodante getConexion() { return conexion; }
    public void setLargoMetros(int l) throws ValidacionException {
        largoMetros = Validador.rango(l, 3, 12, "Largo del vehículo (m)");
    }
    public void setConexion(ConexionRodante c) throws ValidacionException {
        if (c == null) throw new ValidacionException("Debe elegir el tipo de conexión.");
        conexion = c;
    }

    @Override public long calcularValor() {
        return getNoches() * (18_000L + (conexion == ConexionRodante.COMPLETA ? 4_000L : 0));
    }

    @Override public long calcularReembolso() { return Math.round(calcularValor() * 0.50); }
}
