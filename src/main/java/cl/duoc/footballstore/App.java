package cl.duoc.footballstore;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {

        Label mensaje = new Label(
                "Football Store - Gestión de cotizaciones"
        );

        StackPane root = new StackPane(mensaje);

        Scene scene = new Scene(root, 800, 500);

        stage.setTitle("Football Store");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}