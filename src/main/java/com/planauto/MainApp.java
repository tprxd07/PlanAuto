package com.planauto;

import com.planauto.view.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        SceneManager.init(stage);
        SceneManager.mostrarLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}