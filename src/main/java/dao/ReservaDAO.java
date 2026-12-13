package dao;

import excepcion.PersistenciaException;
import excepcion.ValidacionException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.*;

public class ReservaDAO implements ReservaRepositorio {
    private static final String SELECT =
        "SELECT r.*, h.nombre, h.telefono FROM reserva r JOIN huesped h ON h.rut = r.rut_huesped";

    private final Connection cx;
    public ReservaDAO(Connection cx) { this.cx = cx; }

    @Override public void guardarHuesped(Huesped h) {
        String sql = "INSERT INTO huesped (rut, nombre, telefono) VALUES (?,?,?) "
                   + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)";
        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, h.getRut()); ps.setString(2, h.getNombre()); ps.setString(3, h.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) { throw new PersistenciaException("No se pudo guardar el huésped", e); }
    }

    @Override public List<Huesped> listarHuespedes() {
        List<Huesped> lista = new ArrayList<>();
        try (Statement st = cx.createStatement();
             ResultSet rs = st.executeQuery("SELECT rut, nombre, telefono FROM huesped ORDER BY nombre")) {
            while (rs.next()) lista.add(new Huesped(rs.getString(1), rs.getString(2), rs.getString(3)));
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudieron leer los huéspedes", e);
        }
        return lista;
    }

    @Override public boolean existeCodigo(String codigo) { return contar("SELECT COUNT(*) FROM reserva WHERE codigo = ?", codigo) > 0; }
    @Override public int contarPorHuesped(String rut) { return contar("SELECT COUNT(*) FROM reserva WHERE rut_huesped = ?", rut); }
    @Override public int contarActivasPorTipo(TipoReserva t) {
        return contar("SELECT COUNT(*) FROM reserva WHERE tipo = ? AND estado <> 'FINALIZADA'", t.name());
    }

    @Override public void insertar(Reserva r) {
        String sql = "INSERT INTO reserva (codigo, tipo, rut_huesped, fecha_llegada, noches, personas, estado, "
                   + "cantidad_carpas, electricidad, dormitorios, tinaja, largo_m, conexion) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, r.getCodigo());
            ps.setString(2, r.getTipo().name());
            ps.setString(3, r.getHuesped().getRut());
            ps.setDate(4, java.sql.Date.valueOf(r.getFechaLlegada()));
            ps.setInt(5, r.getNoches());
            ps.setInt(6, r.getPersonas());
            ps.setString(7, r.getEstado().name());
            bindPropios(ps, 8, r);
            ps.executeUpdate();
        } catch (SQLException e) { throw new PersistenciaException("No se pudo registrar la reserva", e); }
    }

    @Override public void actualizar(Reserva r) {
        String sql = "UPDATE reserva SET rut_huesped=?, fecha_llegada=?, noches=?, personas=?, estado=?, "
                   + "cantidad_carpas=?, electricidad=?, dormitorios=?, tinaja=?, largo_m=?, conexion=? "
                   + "WHERE codigo=?";
        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, r.getHuesped().getRut());
            ps.setDate(2, java.sql.Date.valueOf(r.getFechaLlegada()));
            ps.setInt(3, r.getNoches());
            ps.setInt(4, r.getPersonas());
            ps.setString(5, r.getEstado().name());
            bindPropios(ps, 6, r);
            ps.setString(12, r.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) { throw new PersistenciaException("No se pudo actualizar la reserva", e); }
    }

    @Override public void eliminar(String codigo) {
        try (PreparedStatement ps = cx.prepareStatement("DELETE FROM reserva WHERE codigo = ?")) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) { throw new PersistenciaException("No se pudo eliminar la reserva", e); }
    }

    @Override public Optional<Reserva> buscar(String codigo) {
        try (PreparedStatement ps = cx.prepareStatement(SELECT + " WHERE r.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(mapear(rs)) : Optional.empty(); }
        } catch (SQLException e) { throw new PersistenciaException("No se pudo leer la reserva", e); }
    }

    @Override public List<Reserva> listar() {
        List<Reserva> lista = new ArrayList<>();
        try (Statement st = cx.createStatement(); ResultSet rs = st.executeQuery(SELECT + " ORDER BY r.codigo")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) { throw new PersistenciaException("No se pudieron leer las reservas", e); }
        return lista;
    }

    private int contar(String sql, String parametro) {
        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new PersistenciaException("Error al contar registros", e); }
    }

    private void bindPropios(PreparedStatement ps, int i, Reserva r) throws SQLException {
        ps.setNull(i, Types.INTEGER);   ps.setNull(i + 1, Types.BOOLEAN);
        ps.setNull(i + 2, Types.INTEGER); ps.setNull(i + 3, Types.BOOLEAN);
        ps.setNull(i + 4, Types.INTEGER); ps.setNull(i + 5, Types.VARCHAR);
        if (r instanceof ReservaCarpa c) {
            ps.setInt(i, c.getCantidadCarpas()); ps.setBoolean(i + 1, c.isConElectricidad());
        } else if (r instanceof ReservaCabana c) {
            ps.setInt(i + 2, c.getDormitorios()); ps.setBoolean(i + 3, c.isConTinaja());
        } else if (r instanceof ReservaCasaRodante c) {
            ps.setInt(i + 4, c.getLargoMetros()); ps.setString(i + 5, c.getConexion().name());
        }
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        try {
            Huesped h = new Huesped(rs.getString("rut_huesped"), rs.getString("nombre"), rs.getString("telefono"));
            String codigo = rs.getString("codigo");
            LocalDate fecha = rs.getDate("fecha_llegada").toLocalDate();
            int noches = rs.getInt("noches"), personas = rs.getInt("personas");
            Reserva r = switch (TipoReserva.valueOf(rs.getString("tipo"))) {
                case CARPA -> new ReservaCarpa(codigo, h, fecha, noches, personas,
                        rs.getInt("cantidad_carpas"), rs.getBoolean("electricidad"));
                case CABANA -> new ReservaCabana(codigo, h, fecha, noches, personas,
                        rs.getInt("dormitorios"), rs.getBoolean("tinaja"));
                case CASA_RODANTE -> new ReservaCasaRodante(codigo, h, fecha, noches, personas,
                        rs.getInt("largo_m"), ConexionRodante.valueOf(rs.getString("conexion")));
            };
            r.setEstado(Estado.valueOf(rs.getString("estado")));
            return r;
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay datos inválidos guardados en la base de datos", e);
        }
    }
}
