package com.planauto.view;

import com.planauto.utils.FondoOndasMoradas;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneManager {

    private static final double ANCHO_BASE = 480;
    private static final double ALTO_BASE = 760;

    private static Stage stage;

    public static void init(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("PlanAuto");
        stage.setMinWidth(ANCHO_BASE);
        stage.setMinHeight(ALTO_BASE);
    }

    public static void mostrarLogin() {
        setScene("/fxml/login.fxml", ANCHO_BASE, ALTO_BASE, false);
    }

    public static void mostrarRegistro() {
        setScene("/fxml/registro.fxml", ANCHO_BASE, ALTO_BASE, false);
    }

    public static void mostrarRecuperarContrasenia() {
        setScene("/fxml/recuperarContrasenia.fxml", ANCHO_BASE, ALTO_BASE, false);
    }

    public static void mostrarMainLayout() {
        setScene("/fxml/mainLayout.fxml", ANCHO_BASE, ALTO_BASE, true);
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

        stage.setMinWidth(ANCHO_BASE);
        stage.setMinHeight(ALTO_BASE);
        stage.setResizable(redimensionable);

        if (primeraCarga || cambioDeModo) {
            stage.setWidth(width);
            stage.setHeight(height);
            stage.centerOnScreen();
        }

        stage.show();
    }
}