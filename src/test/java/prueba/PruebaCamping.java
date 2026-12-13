package prueba;

import excepcion.*;
import java.time.LocalDate;
import modelo.*;
import servicio.ReservaService;

public class PruebaCamping {
    static int ok = 0, fallos = 0;
    static void check(String nombre, boolean condicion) {
        if (condicion) ok++; else { fallos++; System.out.println("FALLA: " + nombre); }
    }
    interface Accion { void run() throws Exception; }
    static void rechaza(String nombre, Class<? extends Exception> tipo, Accion a) {
        try { a.run(); fallos++; System.out.println("FALLA (no lanzó excepción): " + nombre); }
        catch (Exception e) {
            if (tipo.isInstance(e)) ok++; else { fallos++; System.out.println("FALLA (excepción distinta) " + nombre + ": " + e); }
        }
    }

    public static void main(String[] args) throws Exception {
        LocalDate f = LocalDate.of(2027, 1, 15);
        Huesped h = new Huesped("12345678-5", "Camila Rojas Soto", "912345678");

        check("carpa 2 noches, 2 carpas, luz = 34.000",
              new ReservaCarpa("CAR-0001", h, f, 2, 4, 2, true).calcularValor() == 34_000);
        check("cabaña 3 noches, 2 dorm, tinaja = 145.000",
              new ReservaCabana("CAB-0001", h, f, 3, 4, 2, true).calcularValor() == 145_000);
        check("rodante 2 noches completa = 44.000",
              new ReservaCasaRodante("ROD-0001", h, f, 2, 3, 8, ConexionRodante.COMPLETA).calcularValor() == 44_000);

        Reserva cab = new ReservaCabana("CAB-0002", h, f, 3, 4, 2, true);
        check("reembolso cabaña 70% de 145.000 = 101.500", ((Reembolsable) cab).calcularReembolso() == 101_500);
        check("carpa no es Reembolsable", !(new ReservaCarpa("CAR-0002", h, f, 1, 2, 1, false) instanceof Reembolsable));

        rechaza("código con formato malo", ValidacionException.class, () -> new ReservaCarpa("XX-12", h, f, 1, 2, 1, false));
        rechaza("prefijo no coincide con el tipo", ValidacionException.class, () -> new ReservaCarpa("CAB-0003", h, f, 1, 2, 1, false));
        rechaza("noches 0", ValidacionException.class, () -> new ReservaCarpa("CAR-0003", h, f, 0, 2, 1, false));
        rechaza("noches 31", ValidacionException.class, () -> new ReservaCarpa("CAR-0003", h, f, 31, 2, 1, false));
        rechaza("4 carpas", ValidacionException.class, () -> new ReservaCarpa("CAR-0003", h, f, 1, 2, 4, false));
        rechaza("largo 13 m", ValidacionException.class, () -> new ReservaCasaRodante("ROD-0003", h, f, 1, 2, 13, ConexionRodante.BASICA));
        rechaza("sin fecha", ValidacionException.class, () -> new ReservaCarpa("CAR-0003", h, null, 1, 2, 1, false));
        rechaza("RUT con DV malo", ValidacionException.class, () -> new Huesped("12345678-9", "Ana", "912345678"));
        rechaza("teléfono de 8 dígitos", ValidacionException.class, () -> new Huesped("12345678-5", "Ana", "91234567"));
        rechaza("nombre vacío", ValidacionException.class, () -> new Huesped("12345678-5", "  ", "912345678"));
        check("estado inicial = Reservada", cab.getEstado() == Estado.RESERVADA);

        ReservaService s = new ReservaService(new MemoriaRepo());
        s.registrar(new ReservaCabana("CAB-0010", h, f, 2, 4, 1, false));
        rechaza("código duplicado", ReglaNegocioException.class,
                () -> s.registrar(new ReservaCabana("CAB-0010", h, f, 2, 4, 1, false)));

        check("avanza a En estadía", s.avanzarEstado("CAB-0010") == Estado.EN_ESTADIA);
        check("avanza a Finalizada", s.avanzarEstado("CAB-0010") == Estado.FINALIZADA);
        rechaza("no avanza más allá del último", ReglaNegocioException.class, () -> s.avanzarEstado("CAB-0010"));
        rechaza("finalizada no se elimina", ReglaNegocioException.class, () -> s.eliminar("CAB-0010"));
        rechaza("finalizada no se edita", ReglaNegocioException.class, () -> s.actualizar(s.buscar("CAB-0010")));

        Huesped h2 = new Huesped("11111111-1", "Pedro Lagos Vera", "987654321");
        for (int i = 11; i <= 14; i++)
            s.registrar(new ReservaCabana("CAB-00" + i, h2, f, 1, 2, 1, false));

        Huesped h3 = new Huesped("22222222-2", "Rosa Mena Díaz", "955555555");
        rechaza("R3: quinta cabaña activa", ReglaNegocioException.class,
                () -> s.registrar(new ReservaCabana("CAB-0015", h3, f, 1, 2, 1, false)));
        rechaza("R2: quinta reserva del mismo huésped", ReglaNegocioException.class,
                () -> s.registrar(new ReservaCarpa("CAR-0010", h2, f, 1, 2, 1, false)));
        s.registrar(new ReservaCarpa("CAR-0011", h3, f, 1, 2, 1, false));

        Reserva r = new ReservaCarpa("CAR-0020", h, f, 2, 4, 2, true);
        check("R4 con 2 reservas no hay descuento", s.valorFinal(r, 2) == 34_000);
        check("R4 con 3 reservas -10% = 30.600", s.valorFinal(r, 3) == 30_600);
        check("R4 al bajar a 2 vuelve a 34.000", s.valorFinal(r, 2) == 34_000);

        check("mensaje con reembolso", s.mensajeEliminar(cab).contains("101.500"));

        System.out.println("Pruebas OK: " + ok + " | Fallos: " + fallos);
        System.exit(fallos == 0 ? 0 : 1);
    }
}
