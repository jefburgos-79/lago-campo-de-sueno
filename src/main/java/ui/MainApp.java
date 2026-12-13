package ui;

import dao.ConexionBD;
import dao.ReservaDAO;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import servicio.ReservaService;

public class MainApp extends Application {
    @Override public void start(Stage stage) {
        try {
            ReservaService servicio = new ReservaService(new ReservaDAO(ConexionBD.obtener()));
            VistaPrincipal vista = new VistaPrincipal(servicio);
            Scene escena = new Scene(vista.getRoot(), 1000, 560);
            escena.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            stage.setTitle("Lago Campo de Sueño - Reservas");
            stage.setScene(escena);
            stage.show();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "No se pudo conectar a la base de datos: " + e.getMessage()).showAndWait();
        }
    }
    public static void main(String[] args) { launch(args); }
}
