package modelo;

import excepcion.ValidacionException;
import java.time.LocalDate;

public class ReservaCarpa extends Reserva {
    private int cantidadCarpas;
    private boolean conElectricidad;

    public ReservaCarpa(String codigo, Huesped h, LocalDate fecha, int noches, int personas,
                        int cantidadCarpas, boolean conElectricidad) throws ValidacionException {
        super(TipoReserva.CARPA, codigo, h, fecha, noches, personas);
        setCantidadCarpas(cantidadCarpas);
        this.conElectricidad = conElectricidad;
    }
    public int getCantidadCarpas() { return cantidadCarpas; }
    public boolean isConElectricidad() { return conElectricidad; }
    public void setCantidadCarpas(int c) throws ValidacionException {
        cantidadCarpas = Validador.rango(c, 1, 3, "Cantidad de carpas");
    }
    public void setConElectricidad(boolean v) { conElectricidad = v; }

    @Override public long calcularValor() {
        return getNoches() * (cantidadCarpas * 7_000L + (conElectricidad ? 3_000L : 0));
    }
}
