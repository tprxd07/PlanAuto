package com.planauto;

import com.planauto.utils.FondoOndasMoradas;
import com.planauto.view.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static FondoOndasMoradas fondoGlobal;

    @Override
    public void start(Stage stage) {
        fondoGlobal = new FondoOndasMoradas();
        SceneManager.init(stage);
        stage.setMinWidth(420);
        stage.setMinHeight(720);
        SceneManager.mostrarLogin();
    }

    public static FondoOndasMoradas getFondoGlobal() {
        if (fondoGlobal == null) {
            fondoGlobal = new FondoOndasMoradas();
        }
        return fondoGlobal;
    }

    public static void main(String[] args) {
        launch(args);
    }
}