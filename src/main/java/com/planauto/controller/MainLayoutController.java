package com.planauto.controller;

import com.planauto.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.io.IOException;
import java.net.URL;
import java.util.List;

public class MainLayoutController {

    private static final String CLASE_ACTIVA = "nav-activo";
    private static final String RUTA_AVATAR_DEFECTO = "/imagenes/perfil_default.png";

    @FXML private StackPane rootPane;
    @FXML private Label lblTituloPagina;
    @FXML private Button btnPerfil;
    @FXML private StackPane contenedorVistas;
    @FXML private HBox navInferior;
    @FXML private VBox navLateral;

    @FXML private Button btnInicio;
    @FXML private Button btnAgenda;
    @FXML private Button btnVehiculos;
    @FXML private Button btnAjustes;

    private List<Button> botones;
    private ImageView avatarView;

    @FXML
    public void initialize() {
        var fondo = MainApp.getFondoGlobal();
        if (fondo != null && rootPane != null) {
            if (fondo.getParent() instanceof Pane anterior) {
                anterior.getChildren().remove(fondo);
            }
            rootPane.getChildren().add(0, fondo);
        }

        configurarAvatarPerfil();

        botones = List.of(btnInicio, btnAgenda, btnVehiculos, btnAjustes);

        if (rootPane != null) {
            rootPane.widthProperty().addListener((obs, a, b) -> actualizarBarra());
            rootPane.heightProperty().addListener((obs, a, b) -> actualizarBarra());
            actualizarBarra();
        }

        irInicio();
    }

    private void configurarAvatarPerfil() {
        if (btnPerfil == null) return;

        int tamBoton = 44;
        int tamIcono = 26;

        btnPerfil.setText("");
        btnPerfil.setMinSize(tamBoton, tamBoton);
        btnPerfil.setPrefSize(tamBoton, tamBoton);
        btnPerfil.setMaxSize(tamBoton, tamBoton);
        javafx.scene.layout.HBox.setHgrow(btnPerfil, javafx.scene.layout.Priority.NEVER);

        if (lblTituloPagina != null) {
            lblTituloPagina.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
            lblTituloPagina.setEllipsisString("...");
        }

        ImageView iv = (btnPerfil.getGraphic() instanceof ImageView existente)
                ? existente
                : new ImageView();

        URL url = getClass().getResource(RUTA_AVATAR_DEFECTO);
        if (url != null) {
            iv.setImage(new Image(url.toExternalForm()));
        }

        iv.setFitWidth(tamIcono);
        iv.setFitHeight(tamIcono);
        iv.setPreserveRatio(true);
        iv.setSmooth(true);
        iv.setClip(new Circle(tamIcono / 2.0, tamIcono / 2.0, tamIcono / 2.0));

        btnPerfil.setGraphic(iv);
        avatarView = iv;
    }

    public void setImagenPerfil(Image nuevaImagen) {
        if (avatarView != null && nuevaImagen != null) {
            avatarView.setImage(nuevaImagen);
        }
    }

    private void actualizarBarra() {
        if (rootPane == null || navInferior == null || navLateral == null) return;

        boolean horizontal = rootPane.getWidth() > rootPane.getHeight();
        navLateral.setVisible(horizontal);
        navLateral.setManaged(horizontal);
        navInferior.setVisible(!horizontal);
        navInferior.setManaged(!horizontal);

        Pane destino = horizontal ? navLateral : navInferior;
        double tamBoton = horizontal ? 62 : 52;
        double tamIcono = horizontal ? 32 : 26;

        for (Button btn : botones) {
            if (btn == null) continue;
            if (btn.getParent() instanceof Pane origen && origen != destino) {
                origen.getChildren().remove(btn);
            }
            if (!destino.getChildren().contains(btn)) {
                destino.getChildren().add(btn);
            }

            btn.setMinSize(tamBoton, tamBoton);
            btn.setPrefSize(tamBoton, tamBoton);
            btn.setMaxSize(tamBoton, tamBoton);

            if (btn.getGraphic() instanceof ImageView iv) {
                iv.setFitWidth(tamIcono);
                iv.setFitHeight(tamIcono);
            }
        }
    }

    private void marcarActivo(Button activo) {
        if (botones == null) return;
        for (Button btn : botones) {
            if (btn != null) {
                btn.getStyleClass().remove(CLASE_ACTIVA);
            }
        }
        if (activo != null && !activo.getStyleClass().contains(CLASE_ACTIVA)) {
            activo.getStyleClass().add(CLASE_ACTIVA);
        }
    }

    private void mostrarSeccion(String titulo, String fxml, Button botonActivo) {
        lblTituloPagina.setText(titulo);
        marcarActivo(botonActivo);

        URL url = getClass().getResource(fxml);
        if (url == null) {
            contenedorVistas.getChildren().setAll(new Label(titulo));
            return;
        }
        try {
            Node vista = FXMLLoader.load(url);
            contenedorVistas.getChildren().setAll(vista);
        } catch (IOException e) {
            contenedorVistas.getChildren().setAll(new Label("Error cargando " + titulo));
        }
    }

    @FXML private void irInicio() { mostrarSeccion("Inicio", "/fxml/inicioView.fxml", btnInicio); }
    @FXML private void irAgenda() { mostrarSeccion("Agenda", "/fxml/agendaView.fxml", btnAgenda); }
    @FXML private void irVehiculos() { mostrarSeccion("Vehículos", "/fxml/vehiculosView.fxml", btnVehiculos); }
    @FXML private void irAjustes() { mostrarSeccion("Ajustes", "/fxml/ajustesView.fxml", btnAjustes); }
    @FXML private void abrirPerfil() { mostrarSeccion("Perfil", "/fxml/perfilView.fxml", null); }
}