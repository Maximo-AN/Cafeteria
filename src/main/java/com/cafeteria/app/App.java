package com.cafeteria.app;

import com.cafeteria.bd.ControladorBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        ControladorBD.getInstancia().inicializarBD();

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double ancho = Math.min(1200, bounds.getWidth() * 0.94);
        double alto = Math.min(740, bounds.getHeight() * 0.90);

        scene = new Scene(loadFXML("login"), ancho, alto);

        URL urlCss = App.class.getResource("/com/max/cafeteria/css/cafeteria.css");
        if (urlCss != null) {
            scene.getStylesheets().add(urlCss.toExternalForm());
        }

        stage.setTitle("Cafetería Espresso & Crema - Sistema POS");
        stage.setMinWidth(920);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/max/cafeteria/fxml/" + fxml + ".fxml"));
        return loader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}