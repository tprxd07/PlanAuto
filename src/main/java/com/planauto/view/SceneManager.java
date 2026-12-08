package com.planauto.view;

import com.planauto.utils.FondoOndasMoradas;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneManager {

    private static Stage stage;

    public static void init(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("PlanAuto");
        stage.setMinWidth(420);
        stage.setMinHeight(600);
    }

    public static void mostrarLogin() {
        setScene("/fxml/login.fxml", 480, 760, false);
    }

    public static void mostrarRegistro() {
        setScene("/fxml/registro.fxml", 480, 760, false);
    }

    public static void mostrarRecuperarContrasenia() {
        setScene("/fxml/recuperarContrasenia.fxml", 480, 760, false);
    }

    public static void mostrarMainLayout() {
        setScene("/fxml/mainLayout.fxml", 1150, 740, true);
    }

    public static Parent cargarVista(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxmlPath));
            return loader.load();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo cargar la vista: " + fxmlPath, e);
        }
    }

    private static void setScene(String fxmlPath, double width, double height, boolean redimensionable) {
        Parent vista = cargarVista(fxmlPath);
        StackPane raizConFondo = new StackPane(new FondoOndasMoradas(), vista);

        boolean primeraCarga = (stage.getScene() == null);
        boolean cambioDeModo = (!primeraCarga && stage.isResizable() != redimensionable);

        if (primeraCarga) {
            stage.setScene(new Scene(raizConFondo, width, height));
        } else {
            stage.getScene().setRoot(raizConFondo);
        }

        stage.setMinWidth(420);
        stage.setMinHeight(600);
        stage.setResizable(redimensionable);

        if (primeraCarga || cambioDeModo) {
            stage.setWidth(width);
            stage.setHeight(height);
            stage.centerOnScreen();
        }

        stage.show();
    }
}