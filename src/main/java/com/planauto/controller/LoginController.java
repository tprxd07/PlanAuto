package com.planauto.controller;

import com.planauto.view.SceneManager;
import javafx.fxml.FXML;

public class LoginController {

    @FXML
    private void onIniciarSesion() {
        SceneManager.mostrarMainLayout();
    }
}