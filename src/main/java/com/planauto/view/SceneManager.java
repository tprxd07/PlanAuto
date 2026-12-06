package com.planauto.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneManager {

    private static Stage stage;

    public static void init(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("PlanAuto");
    }

    public static void mostrarLogin() {
        setScene("/fxml/login.fxml", 450, 750);
    }

    public static void mostrarMainLayout() {
        setScene("/fxml/mainLayout.fxml", 1000, 700);
    }

    public static Parent cargarVista(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxmlPath));
            return loader.load();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo cargar la vista: " + fxmlPath, e);
        }
    }

    private static void setScene(String fxmlPath, double width, double height) {
        Parent root = cargarVista(fxmlPath);
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root, width, height));
        } else {
            stage.getScene().setRoot(root);
        }
        stage.show();
    }
}