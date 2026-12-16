package cl.duoc.footballstore;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        // Cargar vista inicial
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/view/VistaCotizaciones.fxml")
        );

        Parent vistaInicial = loader.load();

        // Contenedor principal
        BorderPane contenedor = new BorderPane();

        // Crear opciones de navegación
        Menu menuModulos = new Menu("Módulos");

        MenuItem opcionClientes = new MenuItem("Gestión de clientes");
        MenuItem opcionCotizaciones = new MenuItem("Gestión de cotizaciones");

        menuModulos.getItems().addAll(
                opcionClientes,
                opcionCotizaciones
        );

        // Crear barra de navegación
        MenuBar barraMenu = new MenuBar();
        barraMenu.getMenus().add(menuModulos);

        contenedor.setTop(barraMenu);
        contenedor.setCenter(vistaInicial);

        // Eventos de navegación
        opcionClientes.setOnAction(event ->
                cambiarVista(contenedor, "/view/VistaClientes.fxml")
        );

        opcionCotizaciones.setOnAction(event ->
                cambiarVista(contenedor, "/view/VistaCotizaciones.fxml")
        );

        // Crear escena
        Scene scene = new Scene(contenedor);

        scene.getStylesheets().add(
                App.class.getResource("/css/estilos.css").toExternalForm()
        );

        stage.setTitle("Tarjeta Roja Store");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(750);
        stage.show();
    }

    // Método para cambiar entre pantallas
    private void cambiarVista(BorderPane contenedor, String ruta) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    App.class.getResource(ruta)
            );

            Parent vista = loader.load();

            contenedor.setCenter(vista);

        } catch (IOException e) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de navegación");
            alerta.setHeaderText("No se pudo cargar la pantalla");
            alerta.setContentText("Verifica el archivo: " + ruta);
            alerta.showAndWait();

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}