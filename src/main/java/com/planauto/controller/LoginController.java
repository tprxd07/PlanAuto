package com.planauto.controller;

import com.planauto.dao.MecanicoDAO;
import com.planauto.dao.UsuarioDAO;
import com.planauto.model.Mecanico;
import com.planauto.model.Usuario;
import com.planauto.utils.SesionActual;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML private StackPane rootAuth;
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
                    cambiarVista("/fxml/mainLayout.fxml", true);
                } else {
                    lblMensaje.setText("Correo o contraseña de usuario incorrectos.");
                }
            } else {
                Mecanico m = mecanicoDAO.verificarCredenciales(correo, pass);
                if (m != null) {
                    SesionActual.iniciarSesionMecanico(m);
                    cambiarVista("/fxml/mainLayout.fxml", true);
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
        cambiarVista("/fxml/registro.fxml", false);
    }

    @FXML
    private void irARecuperar(ActionEvent event) {
        cambiarVista("/fxml/recuperarContrasenia.fxml", false);
    }

    private void cambiarVista(String rutaFxml, boolean esAppPrincipal) {
        try {
            Parent nuevaVista = FXMLLoader.load(getClass().getResource(rutaFxml));
            Stage stage = (Stage) rootAuth.getScene().getWindow();

            if (esAppPrincipal) {
                stage.getScene().setRoot(nuevaVista);
                stage.setResizable(true);
                stage.setMinWidth(900);
                stage.setMinHeight(620);
                stage.setWidth(1150);
                stage.setHeight(740);
                stage.centerOnScreen();
            } else {
                Parent padre = rootAuth.getParent();
                if (padre instanceof StackPane contenedorStack) {
                    int idx = contenedorStack.getChildren().indexOf(rootAuth);
                    contenedorStack.getChildren().set(idx, nuevaVista);
                } else {
                    stage.getScene().setRoot(nuevaVista);
                }
                stage.setResizable(false);
            }
        } catch (IOException e) {
            lblMensaje.setText("No se pudo cargar la vista: " + rutaFxml);
            e.printStackTrace();
        }
    }
}