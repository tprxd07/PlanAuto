package com.planauto.controller;

import com.planauto.dao.MecanicoDAO;
import com.planauto.dao.UsuarioDAO;
import com.planauto.model.Mecanico;
import com.planauto.model.Usuario;
import com.planauto.utils.FondoOndasMoradas;
import com.planauto.view.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class RecuperarContraseniaController {

    @FXML private RadioButton rbUsuario;
    @FXML private RadioButton rbMecanico;
    @FXML private TextField txtCorreo;
    @FXML private Label lblMensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final MecanicoDAO mecanicoDAO = new MecanicoDAO();

    @FXML
    public void initialize() {
        lblMensaje.setText("");
    }

    @FXML
    private void handleBuscarCorreo(ActionEvent event) {
        String correo = txtCorreo.getText().trim();
        lblMensaje.setText("");

        if (correo.isEmpty()) {
            lblMensaje.setText("Introduce tu correo electrónico.");
            return;
        }
        if (!esCorreoValido(correo)) {
            lblMensaje.setText("El correo debe tener formato válido terminado en .com o .es");
            return;
        }

        try {
            if (rbUsuario.isSelected()) {
                Usuario encontrado = usuarioDAO.listarTodos().stream()
                        .filter(u -> u.getCorreoElectronico().equalsIgnoreCase(correo))
                        .findFirst()
                        .orElse(null);

                if (encontrado == null) {
                    lblMensaje.setText("No existe ningún usuario con ese correo.");
                    return;
                }
                abrirVentanaCambiarContrasena(event, true, encontrado.getIdUsuario(), encontrado.getNombre());
            } else {
                Mecanico encontrado = mecanicoDAO.listarTodos().stream()
                        .filter(m -> m.getCorreoElectronico().equalsIgnoreCase(correo))
                        .findFirst()
                        .orElse(null);

                if (encontrado == null) {
                    lblMensaje.setText("No existe ningún mecánico con ese correo.");
                    return;
                }
                abrirVentanaCambiarContrasena(event, false, encontrado.getIdMecanico(), encontrado.getNombre());
            }
        } catch (SQLException e) {
            lblMensaje.setText("Error de conexión con la base de datos.");
            e.printStackTrace();
        }
    }

    private void abrirVentanaCambiarContrasena(ActionEvent event, boolean esUsuario, int idCuenta, String nombreCuenta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/cambiarContrasenia.fxml"));
            Parent vistaModal = loader.load();

            CambiarContraseniaController controller = loader.getController();
            controller.inicializarDatos(esUsuario, idCuenta, nombreCuenta);

            StackPane raizModal = new StackPane(new FondoOndasMoradas(), vistaModal);

            Stage owner = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Stage modalStage = new Stage();
            modalStage.setTitle("Cambiar contraseña");
            modalStage.initOwner(owner);
            modalStage.initModality(Modality.WINDOW_MODAL);
            modalStage.setResizable(false);
            modalStage.setScene(new Scene(raizModal, 440, 460));
            modalStage.centerOnScreen();
            modalStage.showAndWait();
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir la ventana de cambio de contraseña.");
            e.printStackTrace();
        }
    }

    @FXML
    private void volverLogin(ActionEvent event) {
        SceneManager.mostrarLogin();
    }

    private boolean esCorreoValido(String correo) {
        return correo != null && correo.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|es)$");
    }
}