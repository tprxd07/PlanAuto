package com.planauto.controller;

import com.planauto.view.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

public class RecuperarContraseniaController {

    @FXML
    private Label lblBienvenida;

    @FXML
    private PasswordField txtNuevaPassword;

    @FXML
    private PasswordField txtRepetirPassword;

    @FXML
    private Label lblMensaje;

    private String correoUsuario;

    public void setDatosUsuario(String nombreUsuario, String correo) {
        this.correoUsuario = correo;
        lblBienvenida.setText("Bienvenido de nuevo, " + nombreUsuario);
    }

    @FXML
    private void onConfirmar() {
        String nueva = txtNuevaPassword.getText();
        String repetir = txtRepetirPassword.getText();

        if (nueva == null || nueva.isBlank() || !nueva.equals(repetir)) {
            lblMensaje.setText("Las contraseñas no coinciden o están vacías.");
            return;
        }

        //Por aqui iria lo del sha-256  para no guardar las contraseñas en texto plano

        SceneManager.mostrarLogin();
    }

    @FXML
    private void onVolver() {
        SceneManager.mostrarLogin();
    }
}