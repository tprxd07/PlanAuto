package com.planauto.controller;

import com.planauto.view.SceneManager;
import javafx.fxml.FXML;

public class AjustesController {

    @FXML
    private void onCerrarSesion() {
        SceneManager.mostrarLogin();
    }
}