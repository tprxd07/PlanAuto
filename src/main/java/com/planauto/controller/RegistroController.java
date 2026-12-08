package com.planauto.controller;

import com.planauto.dao.GarajeDAO;
import com.planauto.dao.MecanicoDAO;
import com.planauto.dao.RolDAO;
import com.planauto.dao.TallerDAO;
import com.planauto.dao.UsuarioDAO;
import com.planauto.model.Garaje;
import com.planauto.model.Mecanico;
import com.planauto.model.Rol;
import com.planauto.model.Taller;
import com.planauto.model.Usuario;
import com.planauto.utils.FondoOndasMoradas;
import com.planauto.view.SceneManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

public class RegistroController {

    private static final int ID_OPCION_NUEVO_TALLER = -1;

    @FXML private RadioButton rbUsuario;
    @FXML private RadioButton rbMecanico;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private PasswordField txtContrasena;
    @FXML private TextField txtContrasenaVisible;
    @FXML private Button btnTogglePass1;
    @FXML private PasswordField txtConfirmar;
    @FXML private TextField txtConfirmarVisible;
    @FXML private Button btnTogglePass2;
    @FXML private HBox boxTaller;
    @FXML private ComboBox<Taller> cbTaller;
    @FXML private Label lblMensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final MecanicoDAO mecanicoDAO = new MecanicoDAO();
    private final TallerDAO tallerDAO = new TallerDAO();
    private final GarajeDAO garajeDAO = new GarajeDAO();
    private final RolDAO rolDAO = new RolDAO();

    private Taller opcionNuevoTaller;
    private boolean pass1Visible = false;
    private boolean pass2Visible = false;

    @FXML
    public void initialize() {
        lblMensaje.setText("");
        txtContrasenaVisible.textProperty().bindBidirectional(txtContrasena.textProperty());
        txtConfirmarVisible.textProperty().bindBidirectional(txtConfirmar.textProperty());

        opcionNuevoTaller = new Taller();
        opcionNuevoTaller.setIdTaller(ID_OPCION_NUEVO_TALLER);
        opcionNuevoTaller.setNombre("+ Añadir un nuevo taller");

        cbTaller.setConverter(new StringConverter<>() {
            @Override
            public String toString(Taller t) {
                if (t == null) return "";
                if (t.getIdTaller() == ID_OPCION_NUEVO_TALLER) {
                    return "+ Añadir un nuevo taller";
                }
                return t.getNombre() + " (" + t.getUbicacion() + ")";
            }

            @Override
            public Taller fromString(String string) {
                return null;
            }
        });

        cbTaller.valueProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null && seleccionado.getIdTaller() == ID_OPCION_NUEVO_TALLER) {
                Platform.runLater(() -> {
                    cbTaller.setValue(anterior != null && anterior.getIdTaller() != ID_OPCION_NUEVO_TALLER ? anterior : null);
                    abrirModalNuevoTaller();
                });
            }
        });

        recargarTalleres(null);
    }

    private void recargarTalleres(Taller seleccionarTrasCarga) {
        try {
            List<Taller> talleresBD = tallerDAO.listarTodos();
            ObservableList<Taller> items = FXCollections.observableArrayList();
            items.add(opcionNuevoTaller);
            items.addAll(talleresBD);
            cbTaller.setItems(items);

            if (seleccionarTrasCarga != null) {
                for (Taller t : items) {
                    if (t.getIdTaller() == seleccionarTrasCarga.getIdTaller()) {
                        cbTaller.setValue(t);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            lblMensaje.setText("No se pudieron cargar los talleres.");
        }
    }

    private void abrirModalNuevoTaller() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/nuevoTaller.fxml"));
            Parent vistaModal = loader.load();

            NuevoTallerController controller = loader.getController();
            controller.setOnTallerCreado(tallerCreado -> recargarTalleres(tallerCreado));

            Stage owner = (Stage) cbTaller.getScene().getWindow();
            Stage modal = new Stage();
            modal.setTitle("Añadir nuevo taller");
            modal.initOwner(owner);
            modal.initModality(Modality.WINDOW_MODAL);
            modal.setResizable(false);
            modal.setScene(new Scene(new StackPane(new FondoOndasMoradas(), vistaModal), 420, 340));
            modal.centerOnScreen();
            modal.showAndWait();
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir la ventana de nuevo taller.");
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleTipoCuenta() {
        boolean esMec = rbMecanico.isSelected();
        boxTaller.setVisible(esMec);
        boxTaller.setManaged(esMec);
    }

    @FXML
    private void toggleMostrarContrasena1() {
        pass1Visible = !pass1Visible;
        txtContrasenaVisible.setVisible(pass1Visible);
        txtContrasenaVisible.setManaged(pass1Visible);
        txtContrasena.setVisible(!pass1Visible);
        txtContrasena.setManaged(!pass1Visible);
        btnTogglePass1.setOpacity(pass1Visible ? 0.55 : 1.0);
    }

    @FXML
    private void toggleMostrarContrasena2() {
        pass2Visible = !pass2Visible;
        txtConfirmarVisible.setVisible(pass2Visible);
        txtConfirmarVisible.setManaged(pass2Visible);
        txtConfirmar.setVisible(!pass2Visible);
        txtConfirmar.setManaged(!pass2Visible);
        btnTogglePass2.setOpacity(pass2Visible ? 0.55 : 1.0);
    }

    @FXML
    private void handleRegistro(ActionEvent event) {
        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();
        String pass = txtContrasena.getText();
        String confirm = txtConfirmar.getText();
        lblMensaje.setText("");

        if (nombre.isEmpty() || correo.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            lblMensaje.setText("Todos los campos son obligatorios.");
            return;
        }
        if (!esCorreoValido(correo)) {
            lblMensaje.setText("El correo debe tener formato válido terminado en .com o .es");
            return;
        }
        if (!pass.equals(confirm)) {
            lblMensaje.setText("Las contraseñas no coinciden.");
            return;
        }

        try {
            if (rbUsuario.isSelected()) {
                Usuario nuevo = new Usuario();
                nuevo.setNombre(nombre);
                nuevo.setCorreoElectronico(correo);
                nuevo.setContrasena(pass);
                usuarioDAO.insertar(nuevo);

                crearGarajeInicialParaUsuario(correo);
            } else {
                Taller tallerSel = cbTaller.getValue();
                if (tallerSel == null || tallerSel.getIdTaller() == ID_OPCION_NUEVO_TALLER) {
                    lblMensaje.setText("Debes seleccionar un taller.");
                    return;
                }
                Mecanico nuevo = new Mecanico();
                nuevo.setNombre(nombre);
                nuevo.setCorreoElectronico(correo);
                nuevo.setContrasena(pass);
                nuevo.setFkTaller(tallerSel.getIdTaller());
                mecanicoDAO.insertar(nuevo);
            }
            SceneManager.mostrarLogin();
        } catch (SQLException e) {
            lblMensaje.setText("Error al registrar (¿correo ya existente?).");
            e.printStackTrace();
        }
    }

    private void crearGarajeInicialParaUsuario(String correoUsuario) throws SQLException {
        Usuario creado = null;
        for (Usuario u : usuarioDAO.listarTodos()) {
            if (u.getCorreoElectronico().equalsIgnoreCase(correoUsuario)) {
                creado = u;
                break;
            }
        }
        if (creado == null) return;

        Garaje miGaraje = new Garaje();
        miGaraje.setNombre("Mi garaje");
        garajeDAO.insertar(miGaraje);

        Garaje garajeRecienCreado = null;
        for (Garaje g : garajeDAO.listarTodos()) {
            if (garajeRecienCreado == null || g.getIdGaraje() > garajeRecienCreado.getIdGaraje()) {
                garajeRecienCreado = g;
            }
        }

        if (garajeRecienCreado != null) {
            rolDAO.insertar(new Rol(creado.getIdUsuario(), garajeRecienCreado.getIdGaraje(), "Admin"));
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