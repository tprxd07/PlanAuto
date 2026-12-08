package com.planauto.controller;

import com.planauto.dao.TallerDAO;
import com.planauto.model.Mecanico;
import com.planauto.model.Taller;
import com.planauto.model.Usuario;
import com.planauto.utils.FondoOndasMoradas;
import com.planauto.utils.SesionActual;
import com.planauto.view.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class PerfilController {

    @FXML private StackPane rootPerfil;
    @FXML private HBox contenedorResponsive;
    @FXML private VBox boxAvatar;
    @FXML private VBox boxInfoYAcciones;
    @FXML private ImageView imgAvatar;
    @FXML private Label lblRolBadge;
    @FXML private Label lblNombreActual;
    @FXML private Label lblCorreoActual;
    @FXML private Label lblFeedback;

    private final TallerDAO tallerDAO = new TallerDAO();

    @FXML
    public void initialize() {
        lblFeedback.setText("");
        cargarDatosSesion();

        rootPerfil.widthProperty().addListener((obs, oldW, newW) -> adaptarLayout(newW.doubleValue()));
        adaptarLayout(rootPerfil.getWidth() > 0 ? rootPerfil.getWidth() : 480);
    }

    private void adaptarLayout(double ancho) {
        boolean modoEscritorio = ancho >= 720;
        contenedorResponsive.getChildren().clear();

        if (modoEscritorio) {
            imgAvatar.setFitWidth(165);
            imgAvatar.setFitHeight(165);
            boxInfoYAcciones.setAlignment(Pos.CENTER_LEFT);
            contenedorResponsive.getChildren().addAll(boxAvatar, boxInfoYAcciones);
        } else {
            imgAvatar.setFitWidth(105);
            imgAvatar.setFitHeight(105);
            boxInfoYAcciones.setAlignment(Pos.CENTER);

            VBox columnaVertical = new VBox(16, boxAvatar, boxInfoYAcciones);
            columnaVertical.setAlignment(Pos.CENTER);
            contenedorResponsive.getChildren().add(columnaVertical);
        }
    }

    public void cargarDatosSesion() {
        if (SesionActual.esUsuario()) {
            Usuario u = SesionActual.getUsuario();
            lblRolBadge.setText("Usuario");
            lblNombreActual.setText(u.getNombre());
            lblCorreoActual.setText(u.getCorreoElectronico());
        } else if (SesionActual.esMecanico()) {
            Mecanico m = SesionActual.getMecanico();
            lblNombreActual.setText(m.getNombre());
            lblCorreoActual.setText(m.getCorreoElectronico());
            try {
                Taller t = tallerDAO.obtenerPorId(m.getFkTaller());
                String nombreTaller = (t != null) ? t.getNombre() : "Taller #" + m.getFkTaller();
                lblRolBadge.setText("Mecánico · " + nombreTaller);
            } catch (SQLException e) {
                lblRolBadge.setText("Mecánico");
            }
        }
    }

    @FXML
    private void abrirModalNombre(ActionEvent event) {
        abrirModalDato(event, true);
    }

    @FXML
    private void abrirModalCorreo(ActionEvent event) {
        abrirModalDato(event, false);
    }

    private void abrirModalDato(ActionEvent event, boolean esNombre) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/editarDatoPerfil.fxml"));
            Parent vista = loader.load();

            EditarDatoPerfilController controller = loader.getController();
            controller.configurar(esNombre, () -> {
                cargarDatosSesion();
                lblFeedback.setText(esNombre ? "Nombre actualizado correctamente." : "Correo actualizado correctamente.");
            });

            Stage owner = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Stage modal = new Stage();
            modal.setTitle(esNombre ? "Cambiar nombre" : "Cambiar correo");
            modal.initOwner(owner);
            modal.initModality(Modality.WINDOW_MODAL);
            modal.setResizable(false);
            modal.setScene(new Scene(new StackPane(new FondoOndasMoradas(), vista), 420, 290));
            modal.centerOnScreen();
            modal.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirModalContrasena(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/cambiarContraseniaPerfil.fxml"));
            Parent vista = loader.load();

            CambiarContraseniaPerfilController controller = loader.getController();
            controller.setOnSuccess(() -> lblFeedback.setText("Contraseña actualizada correctamente."));

            Stage owner = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Stage modal = new Stage();
            modal.setTitle("Cambiar contraseña");
            modal.initOwner(owner);
            modal.initModality(Modality.WINDOW_MODAL);
            modal.setResizable(false);
            modal.setScene(new Scene(new StackPane(new FondoOndasMoradas(), vista), 420, 340));
            modal.centerOnScreen();
            modal.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCerrarSesion(ActionEvent event) {
        SesionActual.cerrarSesion();
        SceneManager.mostrarLogin();
    }
}