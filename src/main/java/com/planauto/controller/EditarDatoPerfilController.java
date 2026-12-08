package com.planauto.controller;

import com.planauto.dao.MecanicoDAO;
import com.planauto.dao.UsuarioDAO;
import com.planauto.model.Mecanico;
import com.planauto.model.Usuario;
import com.planauto.utils.SesionActual;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.sql.SQLException;

public class EditarDatoPerfilController {

    @FXML private Label lblTituloModal;
    @FXML private SVGPath iconoCampo;
    @FXML private TextField txtNuevoValor;
    @FXML private Label lblError;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final MecanicoDAO mecanicoDAO = new MecanicoDAO();

    private boolean esNombre;
    private Runnable onSuccess;

    public void configurar(boolean esNombre, Runnable onSuccess) {
        this.esNombre = esNombre;
        this.onSuccess = onSuccess;
        lblError.setText("");

        if (esNombre) {
            lblTituloModal.setText("Cambiar nombre");
            txtNuevoValor.setPromptText("Nuevo nombre de usuario");
            iconoCampo.setContent("M12 12c2.7 0 4.5-1.8 4.5-4.5S14.7 3 12 3 7.5 4.8 7.5 7.5 9.3 12 12 12zm0 2.5c-4.2 0-7.5 2.1-7.5 4.5v1h15v-1c0-2.4-3.3-4.5-7.5-4.5z");
        } else {
            lblTituloModal.setText("Cambiar correo");
            txtNuevoValor.setPromptText("Nuevo correo electrónico");
            iconoCampo.setContent("M3 7a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7zm0 1 9 6 9-6");
        }
    }

    @FXML
    private void handleAceptar() {
        String valor = txtNuevoValor.getText().trim();
        lblError.setText("");

        if (valor.isEmpty()) {
            lblError.setText("El campo no puede estar vacío.");
            return;
        }
        if (!esNombre && !valor.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|es)$")) {
            lblError.setText("El correo debe terminar en .com o .es");
            return;
        }

        try {
            if (SesionActual.esUsuario()) {
                Usuario u = SesionActual.getUsuario();
                if (esNombre) u.setNombre(valor);
                else u.setCorreoElectronico(valor);
                usuarioDAO.actualizar(u);
            } else if (SesionActual.esMecanico()) {
                Mecanico m = SesionActual.getMecanico();
                if (esNombre) m.setNombre(valor);
                else m.setCorreoElectronico(valor);
                mecanicoDAO.actualizar(m);
            }
            if (onSuccess != null) onSuccess.run();
            cerrarVentana();
        } catch (SQLException e) {
            lblError.setText("Error al guardar (¿dato ya registrado?).");
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNuevoValor.getScene().getWindow();
        stage.close();
    }
}