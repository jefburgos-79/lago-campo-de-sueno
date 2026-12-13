package modelo;

import excepcion.ValidacionException;
import java.time.LocalDate;

public class ReservaCabana extends Reserva implements Reembolsable {
    private int dormitorios;
    private boolean conTinaja;

    public ReservaCabana(String codigo, Huesped h, LocalDate fecha, int noches, int personas,
                         int dormitorios, boolean conTinaja) throws ValidacionException {
        super(TipoReserva.CABANA, codigo, h, fecha, noches, personas);
        setDormitorios(dormitorios);
        this.conTinaja = conTinaja;
    }
    public int getDormitorios() { return dormitorios; }
    public boolean isConTinaja() { return conTinaja; }
    public void setDormitorios(int d) throws ValidacionException {
        dormitorios = Validador.rango(d, 1, 3, "Dormitorios");
    }
    public void setConTinaja(boolean v) { conTinaja = v; }

    @Override public long calcularValor() {
        return getNoches() * (30_000L + 10_000L * (dormitorios - 1)) + (conTinaja ? 25_000L : 0);
    }

    @Override public long calcularReembolso() { return Math.round(calcularValor() * 0.70); }
}
