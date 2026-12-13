package ui;

import excepcion.ReglaNegocioException;
import excepcion.ValidacionException;
import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.*;
import servicio.ReservaService;

public class FormularioReserva {
    private final ReservaService servicio;
    private final Reserva editando;
    private final Runnable alTerminar;
    private final Stage stage = new Stage();

    private final TextField txtCodigo = new TextField();
    private final ComboBox<TipoReserva> cmbTipo = new ComboBox<>();
    private final DatePicker dpFecha = new DatePicker(LocalDate.now());
    private final TextField txtNoches = new TextField();
    private final TextField txtPersonas = new TextField();
    private final ComboBox<Huesped> cmbHuesped = new ComboBox<>();
    private final TextField txtRut = new TextField();
    private final TextField txtNombre = new TextField();
    private final TextField txtTelefono = new TextField();

    private final TextField txtCarpas = new TextField();
    private final CheckBox chkElectricidad = new CheckBox("Con conexión eléctrica");
    private final TextField txtDormitorios = new TextField();
    private final CheckBox chkTinaja = new CheckBox("Con tinaja");
    private final TextField txtLargo = new TextField();
    private final ComboBox<ConexionRodante> cmbConexion = new ComboBox<>();

    public FormularioReserva(ReservaService servicio, Reserva editando, Runnable alTerminar) {
        this.servicio = servicio; this.editando = editando; this.alTerminar = alTerminar;
        cmbTipo.getItems().addAll(TipoReserva.values());
        cmbConexion.getItems().addAll(ConexionRodante.values());
        cmbHuesped.getItems().addAll(servicio.listarHuespedes());
        cmbHuesped.setPromptText("Huésped ya registrado (o complete los datos abajo)");
        cmbHuesped.setOnAction(e -> cargarHuesped());
        cmbTipo.setOnAction(e -> habilitarPorTipo(cmbTipo.getValue()));
        habilitarPorTipo(null);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(8); g.setPadding(new Insets(15));
        int f = 0;
        g.addRow(f++, new Label("Código"), txtCodigo);
        g.addRow(f++, new Label("Tipo"), cmbTipo);
        g.addRow(f++, new Label("Fecha de llegada"), dpFecha);
        g.addRow(f++, new Label("Noches (1 a 30)"), txtNoches);
        g.addRow(f++, new Label("Personas (1 a 10)"), txtPersonas);
        g.addRow(f++, new Label("Huésped"), cmbHuesped);
        g.addRow(f++, new Label("RUT"), txtRut);
        g.addRow(f++, new Label("Nombre completo"), txtNombre);
        g.addRow(f++, new Label("Teléfono (9 dígitos)"), txtTelefono);
        g.addRow(f++, new Label("Cantidad de carpas (1 a 3)"), txtCarpas);
        g.add(chkElectricidad, 1, f++);
        g.addRow(f++, new Label("Dormitorios (1 a 3)"), txtDormitorios);
        g.add(chkTinaja, 1, f++);
        g.addRow(f++, new Label("Largo del vehículo m (3 a 12)"), txtLargo);
        g.addRow(f++, new Label("Conexión"), cmbConexion);
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setOnAction(e -> guardar());
        g.add(btnGuardar, 1, f);

        if (editando != null) cargarReserva();
        stage.setTitle(editando == null ? "Nueva reserva" : "Editar reserva " + editando.getCodigo());
        stage.initModality(Modality.APPLICATION_MODAL);
        Scene escena = new Scene(g);
        escena.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setScene(escena);
    }

    public void mostrar() { stage.showAndWait(); }

    private void habilitarPorTipo(TipoReserva t) {
        boolean carpa = t == TipoReserva.CARPA, cabana = t == TipoReserva.CABANA, rodante = t == TipoReserva.CASA_RODANTE;
        txtCarpas.setDisable(!carpa);       chkElectricidad.setDisable(!carpa);
        txtDormitorios.setDisable(!cabana); chkTinaja.setDisable(!cabana);
        txtLargo.setDisable(!rodante);      cmbConexion.setDisable(!rodante);
    }

    private void cargarHuesped() {
        Huesped h = cmbHuesped.getValue();
        if (h == null) return;
        txtRut.setText(h.getRut()); txtNombre.setText(h.getNombre()); txtTelefono.setText(h.getTelefono());
    }

    private void cargarReserva() {
        txtCodigo.setText(editando.getCodigo()); txtCodigo.setDisable(true);
        cmbTipo.setValue(editando.getTipo());   cmbTipo.setDisable(true);
        habilitarPorTipo(editando.getTipo());
        dpFecha.setValue(editando.getFechaLlegada());
        txtNoches.setText(String.valueOf(editando.getNoches()));
        txtPersonas.setText(String.valueOf(editando.getPersonas()));
        txtRut.setText(editando.getHuesped().getRut());
        txtNombre.setText(editando.getHuesped().getNombre());
        txtTelefono.setText(editando.getHuesped().getTelefono());
        if (editando instanceof ReservaCarpa c) {
            txtCarpas.setText(String.valueOf(c.getCantidadCarpas())); chkElectricidad.setSelected(c.isConElectricidad());
        } else if (editando instanceof ReservaCabana c) {
            txtDormitorios.setText(String.valueOf(c.getDormitorios())); chkTinaja.setSelected(c.isConTinaja());
        } else if (editando instanceof ReservaCasaRodante c) {
            txtLargo.setText(String.valueOf(c.getLargoMetros())); cmbConexion.setValue(c.getConexion());
        }
    }

    private static int entero(TextField campo, String nombre) throws ValidacionException {
        try { return Integer.parseInt(campo.getText().trim()); }
        catch (NumberFormatException e) { throw new ValidacionException(nombre + " debe ser un número entero."); }
    }

    private void guardar() {
        try {
            TipoReserva t = cmbTipo.getValue();
            if (t == null) throw new ValidacionException("Debe elegir el tipo de reserva.");
            Huesped h = new Huesped(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            LocalDate fecha = dpFecha.getValue();
            int noches = entero(txtNoches, "Noches"), personas = entero(txtPersonas, "Personas");
            if (editando == null) {
                Reserva r = switch (t) {
                    case CARPA -> new ReservaCarpa(txtCodigo.getText(), h, fecha, noches, personas,
                            entero(txtCarpas, "Cantidad de carpas"), chkElectricidad.isSelected());
                    case CABANA -> new ReservaCabana(txtCodigo.getText(), h, fecha, noches, personas,
                            entero(txtDormitorios, "Dormitorios"), chkTinaja.isSelected());
                    case CASA_RODANTE -> new ReservaCasaRodante(txtCodigo.getText(), h, fecha, noches, personas,
                            entero(txtLargo, "Largo del vehículo"), cmbConexion.getValue());
                };
                servicio.registrar(r);
            } else {
                editando.setHuesped(h); editando.setFechaLlegada(fecha);
                editando.setNoches(noches); editando.setPersonas(personas);
                if (editando instanceof ReservaCarpa c) {
                    c.setCantidadCarpas(entero(txtCarpas, "Cantidad de carpas")); c.setConElectricidad(chkElectricidad.isSelected());
                } else if (editando instanceof ReservaCabana c) {
                    c.setDormitorios(entero(txtDormitorios, "Dormitorios")); c.setConTinaja(chkTinaja.isSelected());
                } else if (editando instanceof ReservaCasaRodante c) {
                    c.setLargoMetros(entero(txtLargo, "Largo del vehículo")); c.setConexion(cmbConexion.getValue());
                }
                servicio.actualizar(editando);
            }
            alTerminar.run();
            stage.close();
        } catch (ValidacionException | ReglaNegocioException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        }
    }
}
