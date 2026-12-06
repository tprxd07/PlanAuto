package com.planauto.controller;

import com.planauto.view.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

public class MainLayoutController {

    @FXML
    private BorderPane rootPane;

    @FXML
    public void initialize() {
        onInicio();
    }

    @FXML
    private void onInicio() {
        rootPane.setCenter(SceneManager.cargarVista("/fxml/inicio.fxml"));
    }

    @FXML
    private void onCalendario() {
        rootPane.setCenter(SceneManager.cargarVista("/fxml/agenda.fxml"));
    }

    @FXML
    private void onVehiculos() {
        rootPane.setCenter(SceneManager.cargarVista("/fxml/vehiculos.fxml"));
    }

    @FXML
    private void onAjustes() {
        rootPane.setCenter(SceneManager.cargarVista("/fxml/ajustes.fxml"));
    }
}