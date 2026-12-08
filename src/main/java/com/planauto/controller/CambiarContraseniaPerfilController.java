package com.planauto.controller;

import com.planauto.dao.MecanicoDAO;
import com.planauto.dao.UsuarioDAO;
import com.planauto.utils.SesionActual;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class CambiarContraseniaPerfilController {

    @FXML private PasswordField txtNuevaPass;
    @FXML private TextField txtNuevaPassVisible;
    @FXML private Button btnTogglePass1;
    @FXML private PasswordField txtConfirmarPass;
    @FXML private TextField txtConfirmarPassVisible;
    @FXML private Button btnTogglePass2;
    @FXML private Label lblError;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final MecanicoDAO mecanicoDAO = new MecanicoDAO();

    private boolean pass1Visible = false;
    private boolean pass2Visible = false;
    private Runnable onSuccess;

    @FXML
    public void initialize() {
        lblError.setText("");
        txtNuevaPassVisible.textProperty().bindBidirectional(txtNuevaPass.textProperty());
        txtConfirmarPassVisible.textProperty().bindBidirectional(txtConfirmarPass.textProperty());
    }

    public void setOnSuccess(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }

    @FXML
    private void togglePass1() {
        pass1Visible = !pass1Visible;
        txtNuevaPassVisible.setVisible(pass1Visible);
        txtNuevaPassVisible.setManaged(pass1Visible);
        txtNuevaPass.setVisible(!pass1Visible);
        txtNuevaPass.setManaged(!pass1Visible);
        btnTogglePass1.setOpacity(pass1Visible ? 0.55 : 1.0);
    }

    @FXML
    private void togglePass2() {
        pass2Visible = !pass2Visible;
        txtConfirmarPassVisible.setVisible(pass2Visible);
        txtConfirmarPassVisible.setManaged(pass2Visible);
        txtConfirmarPass.setVisible(!pass2Visible);
        txtConfirmarPass.setManaged(!pass2Visible);
        btnTogglePass2.setOpacity(pass2Visible ? 0.55 : 1.0);
    }

    @FXML
    private void handleAceptar() {
        String nueva = txtNuevaPass.getText();
        String confirmar = txtConfirmarPass.getText();
        lblError.setText("");

        if (nueva.isEmpty() || confirmar.isEmpty()) {
            lblError.setText("Completa ambos campos.");
            return;
        }
        if (!nueva.equals(confirmar)) {
            lblError.setText("Las contraseñas no coinciden.");
            return;
        }

        try {
            if (SesionActual.esUsuario()) {
                usuarioDAO.actualizarContrasena(SesionActual.getUsuario().getIdUsuario(), nueva);
            } else if (SesionActual.esMecanico()) {
                mecanicoDAO.actualizarContrasena(SesionActual.getMecanico().getIdMecanico(), nueva);
            }
            if (onSuccess != null) onSuccess.run();
            cerrarVentana();
        } catch (SQLException e) {
            lblError.setText("Error al actualizar la contraseña.");
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNuevaPass.getScene().getWindow();
        stage.close();
    }
}