package com.planauto.controller;

import com.planauto.dao.MecanicoDAO;
import com.planauto.dao.UsuarioDAO;
import com.planauto.model.Mecanico;
import com.planauto.model.Usuario;
import com.planauto.utils.SesionActual;
import com.planauto.view.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class LoginController {

    @FXML private RadioButton rbUsuario;
    @FXML private RadioButton rbMecanico;
    @FXML private TextField txtCorreo;
    @FXML private PasswordField txtContrasena;
    @FXML private TextField txtContrasenaVisible;
    @FXML private Button btnTogglePass;
    @FXML private Label lblMensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final MecanicoDAO mecanicoDAO = new MecanicoDAO();
    private boolean contrasenaVisible = false;

    @FXML
    public void initialize() {
        lblMensaje.setText("");
        txtContrasenaVisible.textProperty().bindBidirectional(txtContrasena.textProperty());
    }

    @FXML
    private void toggleMostrarContrasena() {
        contrasenaVisible = !contrasenaVisible;
        txtContrasenaVisible.setVisible(contrasenaVisible);
        txtContrasenaVisible.setManaged(contrasenaVisible);
        txtContrasena.setVisible(!contrasenaVisible);
        txtContrasena.setManaged(!contrasenaVisible);
        btnTogglePass.setOpacity(contrasenaVisible ? 0.55 : 1.0);
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String correo = txtCorreo.getText().trim();
        String pass = txtContrasena.getText();
        lblMensaje.setText("");

        if (correo.isEmpty() || pass.isEmpty()) {
            lblMensaje.setText("Rellena todos los campos.");
            return;
        }

        try {
            if (rbUsuario.isSelected()) {
                Usuario u = usuarioDAO.verificarCredenciales(correo, pass);
                if (u != null) {
                    SesionActual.iniciarSesionUsuario(u);
                    SceneManager.mostrarMainLayout();
                } else {
                    lblMensaje.setText("Correo o contraseña de usuario incorrectos.");
                }
            } else {
                Mecanico m = mecanicoDAO.verificarCredenciales(correo, pass);
                if (m != null) {
                    SesionActual.iniciarSesionMecanico(m);
                    SceneManager.mostrarMainLayout();
                } else {
                    lblMensaje.setText("Correo o contraseña de mecánico incorrectos.");
                }
            }
        } catch (SQLException e) {
            lblMensaje.setText("Error de conexión con la base de datos.");
            e.printStackTrace();
        }
    }

    @FXML
    private void irACrearCuenta(ActionEvent event) {
        SceneManager.mostrarRegistro();
    }

    @FXML
    private void irARecuperar(ActionEvent event) {
        SceneManager.mostrarRecuperarContrasenia();
    }
}