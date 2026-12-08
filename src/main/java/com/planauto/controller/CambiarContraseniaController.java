package com.planauto.controller;

import com.planauto.dao.MecanicoDAO;
import com.planauto.dao.UsuarioDAO;
import com.planauto.view.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class CambiarContraseniaController {

    @FXML private Label lblBienvenida;
    @FXML private PasswordField txtNuevaContrasena;
    @FXML private TextField txtNuevaContrasenaVisible;
    @FXML private Button btnTogglePass1;
    @FXML private PasswordField txtConfirmarContrasena;
    @FXML private TextField txtConfirmarContrasenaVisible;
    @FXML private Button btnTogglePass2;
    @FXML private Label lblMensaje;
    @FXML private Button btnAceptar;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final MecanicoDAO mecanicoDAO = new MecanicoDAO();

    private boolean esUsuario;
    private int idCuenta;
    private boolean pass1Visible = false;
    private boolean pass2Visible = false;

    @FXML
    public void initialize() {
        lblMensaje.setText("");
        txtNuevaContrasenaVisible.textProperty().bindBidirectional(txtNuevaContrasena.textProperty());
        txtConfirmarContrasenaVisible.textProperty().bindBidirectional(txtConfirmarContrasena.textProperty());
    }

    public void inicializarDatos(boolean esUsuario, int idCuenta, String nombreUsuario) {
        this.esUsuario = esUsuario;
        this.idCuenta = idCuenta;
        lblBienvenida.setText("Bienvenido de nuevo, " + nombreUsuario);
    }

    @FXML
    private void toggleMostrarContrasena1() {
        pass1Visible = !pass1Visible;
        txtNuevaContrasenaVisible.setVisible(pass1Visible);
        txtNuevaContrasenaVisible.setManaged(pass1Visible);
        txtNuevaContrasena.setVisible(!pass1Visible);
        txtNuevaContrasena.setManaged(!pass1Visible);
        btnTogglePass1.setOpacity(pass1Visible ? 0.55 : 1.0);
    }

    @FXML
    private void toggleMostrarContrasena2() {
        pass2Visible = !pass2Visible;
        txtConfirmarContrasenaVisible.setVisible(pass2Visible);
        txtConfirmarContrasenaVisible.setManaged(pass2Visible);
        txtConfirmarContrasena.setVisible(!pass2Visible);
        txtConfirmarContrasena.setManaged(!pass2Visible);
        btnTogglePass2.setOpacity(pass2Visible ? 0.55 : 1.0);
    }

    @FXML
    private void handleAceptar() {
        String nueva = txtNuevaContrasena.getText();
        String confirmar = txtConfirmarContrasena.getText();
        lblMensaje.getStyleClass().remove("login-exito");
        if (!lblMensaje.getStyleClass().contains("login-error")) {
            lblMensaje.getStyleClass().add("login-error");
        }
        lblMensaje.setText("");

        if (nueva.isEmpty() || confirmar.isEmpty()) {
            lblMensaje.setText("Completa ambos campos de contraseña.");
            return;
        }
        if (!nueva.equals(confirmar)) {
            lblMensaje.setText("Las contraseñas no coinciden.");
            return;
        }

        try {
            if (esUsuario) {
                usuarioDAO.actualizarContrasena(idCuenta, nueva);
            } else {
                mecanicoDAO.actualizarContrasena(idCuenta, nueva);
            }

            lblMensaje.getStyleClass().remove("login-error");
            lblMensaje.getStyleClass().add("login-exito");
            lblMensaje.setText("¡Contraseña guardada correctamente! Ya puede cerrar la ventana");

            txtNuevaContrasena.setDisable(true);
            txtNuevaContrasenaVisible.setDisable(true);
            txtConfirmarContrasena.setDisable(true);
            txtConfirmarContrasenaVisible.setDisable(true);
            btnAceptar.setDisable(true);

            SceneManager.mostrarLogin();
        } catch (SQLException e) {
            lblMensaje.setText("Error al guardar la nueva contraseña.");
            e.printStackTrace();
        }
    }
}