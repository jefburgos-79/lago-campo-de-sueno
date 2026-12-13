package ui;

import excepcion.ReglaNegocioException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.*;
import modelo.Reserva;
import modelo.TipoReserva;
import servicio.ReservaService;

public class VistaPrincipal {
    private final ReservaService servicio;
    private final ObservableList<Reserva> datos = FXCollections.observableArrayList();
    private final FilteredList<Reserva> filtrados = new FilteredList<>(datos, r -> true);
    private final TableView<Reserva> tabla = new TableView<>(filtrados);
    private final TextField txtBuscar = new TextField();
    private final ComboBox<String> cmbTipo = new ComboBox<>();
    private final Label lblCantidad = new Label();
    private final Label lblTotal = new Label();
    private final BorderPane root = new BorderPane();
    private Map<String, Long> reservasPorHuesped = Map.of();

    public VistaPrincipal(ReservaService servicio) {
        this.servicio = servicio;
        construirTabla();

        txtBuscar.setPromptText("Buscar por código, RUT o nombre del huésped");
        cmbTipo.getItems().add("Todos");
        for (TipoReserva t : TipoReserva.values()) cmbTipo.getItems().add(t.toString());
        cmbTipo.setValue("Todos");
        txtBuscar.textProperty().addListener((o, a, b) -> aplicarFiltro());
        cmbTipo.valueProperty().addListener((o, a, b) -> aplicarFiltro());

        Button btnNueva = new Button("Nueva reserva");
        Button btnEditar = new Button("Editar");
        Button btnEliminar = new Button("Eliminar");
        Button btnAvanzar = new Button("Avanzar estado");
        btnNueva.setOnAction(e -> nueva());
        btnEditar.setOnAction(e -> editar());
        btnEliminar.setOnAction(e -> eliminar());
        btnAvanzar.setOnAction(e -> avanzar());

        HBox barra = new HBox(10, txtBuscar, cmbTipo, btnNueva, btnEditar, btnEliminar, btnAvanzar);
        HBox.setHgrow(txtBuscar, Priority.ALWAYS);
        barra.setPadding(new Insets(10));
        HBox indicadores = new HBox(30, lblCantidad, lblTotal);
        indicadores.setPadding(new Insets(10));
        indicadores.getStyleClass().add("indicadores");

        root.setTop(new VBox(construirMenu(), barra)); root.setCenter(tabla); root.setBottom(indicadores);
        recargar();
    }

    public BorderPane getRoot() { return root; }

    private MenuBar construirMenu() {
        MenuItem miNueva = new MenuItem("Nueva reserva");
        miNueva.setAccelerator(KeyCombination.keyCombination("Ctrl+N"));
        miNueva.setOnAction(e -> nueva());
        MenuItem miEditar = new MenuItem("Editar reserva");
        miEditar.setAccelerator(KeyCombination.keyCombination("Ctrl+E"));
        miEditar.setOnAction(e -> editar());
        MenuItem miEliminar = new MenuItem("Eliminar reserva");
        miEliminar.setAccelerator(KeyCombination.keyCombination("Delete"));
        miEliminar.setOnAction(e -> eliminar());
        MenuItem miAvanzar = new MenuItem("Avanzar estado");
        miAvanzar.setAccelerator(KeyCombination.keyCombination("Ctrl+A"));
        miAvanzar.setOnAction(e -> avanzar());
        Menu mReservas = new Menu("Reservas", null, miNueva, miEditar, miEliminar, new SeparatorMenuItem(), miAvanzar);

        ToggleGroup grupo = new ToggleGroup();
        Menu mFiltro = new Menu("Filtrar por tipo");
        for (String opcion : cmbTipo.getItems()) {
            RadioMenuItem item = new RadioMenuItem(opcion);
            item.setToggleGroup(grupo);
            item.setSelected(opcion.equals(cmbTipo.getValue()));
            item.setOnAction(e -> cmbTipo.setValue(opcion));
            mFiltro.getItems().add(item);
        }
        cmbTipo.valueProperty().addListener((o, a, nuevo) -> grupo.getToggles().stream()
                .filter(t -> ((RadioMenuItem) t).getText().equals(nuevo))
                .findFirst().ifPresent(t -> t.setSelected(true)));
        MenuItem miLimpiar = new MenuItem("Limpiar búsqueda");
        miLimpiar.setOnAction(e -> { txtBuscar.clear(); cmbTipo.setValue("Todos"); });
        MenuItem miActualizar = new MenuItem("Actualizar tabla");
        miActualizar.setOnAction(e -> recargar());
        Menu mVer = new Menu("Ver", null, mFiltro, miLimpiar, miActualizar);

        MenuItem miSalir = new MenuItem("Salir");
        miSalir.setOnAction(e -> Platform.exit());
        Menu mArchivo = new Menu("Archivo", null, miSalir);
        return new MenuBar(mArchivo, mReservas, mVer);
    }

    private void nueva() {
        new FormularioReserva(servicio, null, this::recargar).mostrar();
    }

    private void construirTabla() {
        tabla.getColumns().add(columna("Código", 110, r -> r.getCodigo()));
        tabla.getColumns().add(columna("Tipo", 130, r -> r.getTipo().toString()));
        tabla.getColumns().add(columna("Huésped", 260, r -> r.getHuesped().getNombre() + " (" + r.getHuesped().getRut() + ")"));
        tabla.getColumns().add(columna("Estado", 120, r -> r.getEstado().toString()));
        tabla.getColumns().add(columna("Valor estimado", 140, r -> dinero(valor(r))));
        tabla.setRowFactory(t -> new TableRow<Reserva>() {
            @Override protected void updateItem(Reserva r, boolean vacia) {
                super.updateItem(r, vacia);
                getStyleClass().removeAll("fila-reservada", "fila-estadia", "fila-finalizada");
                if (!vacia && r != null) {
                    getStyleClass().add(switch (r.getEstado()) {
                        case RESERVADA -> "fila-reservada";
                        case EN_ESTADIA -> "fila-estadia";
                        case FINALIZADA -> "fila-finalizada";
                    });
                }
            }
        });
    }

    private TableColumn<Reserva, String> columna(String titulo, int ancho,
            java.util.function.Function<Reserva, String> f) {
        TableColumn<Reserva, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(ancho);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    private long valor(Reserva r) {
        return servicio.valorFinal(r, reservasPorHuesped.getOrDefault(r.getHuesped().getRut(), 0L).intValue());
    }

    private static String dinero(long v) { return "$" + String.format("%,d", v).replace(',', '.'); }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbTipo.getValue();
        filtrados.setPredicate(r ->
            (tipo == null || tipo.equals("Todos") || r.getTipo().toString().equals(tipo))
            && (texto.isEmpty()
                || r.getCodigo().toLowerCase().contains(texto)
                || r.getHuesped().getRut().toLowerCase().contains(texto)
                || r.getHuesped().getNombre().toLowerCase().contains(texto)));
    }

    void recargar() {
        List<Reserva> todas = servicio.listar();
        reservasPorHuesped = todas.stream().collect(
            Collectors.groupingBy(r -> r.getHuesped().getRut(), Collectors.counting()));
        datos.setAll(todas);
        tabla.refresh();
        lblCantidad.setText("Reservas registradas: " + todas.size());
        lblTotal.setText("Valor total: " + dinero(todas.stream().mapToLong(this::valor).sum()));
    }

    private Reserva seleccionada() {
        Reserva r = tabla.getSelectionModel().getSelectedItem();
        if (r == null) new Alert(Alert.AlertType.INFORMATION, "Primero seleccione una reserva de la tabla.").showAndWait();
        return r;
    }

    private void editar() {
        Reserva r = seleccionada();
        if (r == null) return;
        try {
            new FormularioReserva(servicio, servicio.buscar(r.getCodigo()), this::recargar).mostrar();
        } catch (ReglaNegocioException e) { new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait(); }
    }

    private void eliminar() {
        Reserva r = seleccionada();
        if (r == null) return;
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, servicio.mensajeEliminar(r), ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmar eliminación");
        if (a.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        try { servicio.eliminar(r.getCodigo()); recargar(); }
        catch (ReglaNegocioException e) { new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait(); }
    }

    private void avanzar() {
        Reserva r = seleccionada();
        if (r == null) return;
        try { servicio.avanzarEstado(r.getCodigo()); recargar(); }
        catch (ReglaNegocioException e) { new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait(); }
    }
}
