package com.planauto.controller;

import com.planauto.dao.*;
import com.planauto.model.*;
import com.planauto.utils.SesionActual;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AgendaController {

    private static final DateTimeFormatter FMT_CITA = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", new Locale("es", "ES"));
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("H:mm");

    @FXML private Label lblSubtitulo;
    @FXML private Label lblVacio;
    @FXML private Button btnTabProximas, btnTabHistorial, btnNuevaCita;
    @FXML private FlowPane flowCitas;

    private final MantenimientoDAO mantenimientoDAO = new MantenimientoDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final GarajeDAO garajeDAO = new GarajeDAO();
    private final TallerDAO tallerDAO = new TallerDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private String tabActual = "PROXIMAS";

    @FXML
    public void initialize() {
        boolean esMec = SesionActual.esMecanico();
        btnNuevaCita.setVisible(!esMec);
        btnNuevaCita.setManaged(!esMec);
        if (esMec) {
            lblSubtitulo.setText("Consulta las citas próximas y el historial de servicios de tu taller.");
        }
        cargarCitas();
    }

    @FXML private void mostrarProximas() { cambiarTab("PROXIMAS"); }
    @FXML private void mostrarHistorial() { cambiarTab("HISTORIAL"); }

    private void cambiarTab(String tab) {
        tabActual = tab;
        btnTabProximas.getStyleClass().setAll(tab.equals("PROXIMAS") ? "veh-tab-btn-activo" : "veh-tab-btn");
        btnTabHistorial.getStyleClass().setAll(tab.equals("HISTORIAL") ? "veh-tab-btn-activo" : "veh-tab-btn");
        cargarCitas();
    }

    private void cargarCitas() {
        if (flowCitas != null) flowCitas.getChildren().clear();

        String textoVacio = "HISTORIAL".equals(tabActual)
                ? "Aún no tienes citas en tu historial."
                : "No tienes citas próximas programadas.";

        try {
            List<Mantenimiento> visibles = obtenerMantenimientosVisibles();
            List<Mantenimiento> filtrados = new ArrayList<>();

            for (Mantenimiento m : visibles) {
                if (perteneceATab(m)) {
                    filtrados.add(m);
                }
            }

            filtrados.sort((a, b) -> {
                if (a.getFecha() == null && b.getFecha() == null) return 0;
                if (a.getFecha() == null) return 1;
                if (b.getFecha() == null) return -1;
                return "HISTORIAL".equals(tabActual)
                        ? b.getFecha().compareTo(a.getFecha())
                        : a.getFecha().compareTo(b.getFecha());
            });

            if (filtrados.isEmpty()) {
                if (lblVacio != null) {
                    lblVacio.setText(textoVacio);
                    lblVacio.setVisible(true);
                    lblVacio.setManaged(true);
                }
                if (flowCitas != null) {
                    flowCitas.setVisible(false);
                    flowCitas.setManaged(false);
                }
                return;
            }

            if (lblVacio != null) {
                lblVacio.setVisible(false);
                lblVacio.setManaged(false);
            }
            if (flowCitas != null) {
                flowCitas.setVisible(true);
                flowCitas.setManaged(true);
                for (Mantenimiento m : filtrados) {
                    HBox card = crearTarjetaDesdeFXML(m);
                    if (card != null) {
                        flowCitas.getChildren().add(card);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (lblVacio != null) {
                lblVacio.setText(textoVacio);
                lblVacio.setVisible(true);
                lblVacio.setManaged(true);
            }
        }
    }

    private HBox crearTarjetaDesdeFXML(Mantenimiento m) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/tarjetaCita.fxml"));
            HBox card = loader.load();

            String mat = normalizar(m.getFkVehiculo());
            String est = normalizar(m.getEstado());

            Label lblEstado = (Label) card.lookup("#lblEstado");
            Label lblServicio = (Label) card.lookup("#lblServicio");
            Label lblFecha = (Label) card.lookup("#lblFecha");
            Label lblMatricula = (Label) card.lookup("#lblMatricula");

            lblServicio.setText(m.getTipo());
            lblFecha.setText(m.getFecha() != null ? m.getFecha().toLocalDateTime().format(FMT_CITA) : "");
            lblMatricula.setText(mat);

            if (est.equals("EN_MANTENIMIENTO")) {
                lblEstado.setText("Confirmado");
                lblEstado.getStyleClass().setAll("agenda-badge", "agenda-badge-confirmado");
            } else if (est.equals("FINALIZADO")) {
                lblEstado.setText("Finalizado");
                lblEstado.getStyleClass().setAll("agenda-badge", "agenda-badge-finalizado");
            } else {
                lblEstado.setText("Pendiente");
                lblEstado.getStyleClass().setAll("agenda-badge", "agenda-badge-pendiente");
            }

            card.setOnMouseClicked(e -> verDetalle(m, mat));
            return card;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private List<Mantenimiento> obtenerMantenimientosVisibles() throws SQLException {
        List<Mantenimiento> todos = mantenimientoDAO.listarTodos();
        List<Mantenimiento> resultado = new ArrayList<>();

        if (SesionActual.esMecanico()) {
            Mecanico mec = SesionActual.getMecanico();
            if (mec == null) return resultado;

            for (Mantenimiento m : todos) {
                if (m.getFkTaller() == mec.getFkTaller()) {
                    resultado.add(m);
                }
            }
            return resultado;
        }

        Usuario u = SesionActual.getUsuario();
        if (u == null) return resultado;

        List<Vehiculo> misVehiculos = obtenerVehiculosUsuario(u.getIdUsuario());
        for (Mantenimiento m : todos) {
            boolean esMiSolicitada = m.getFkUsuarioSolicitante() != null
                    && m.getFkUsuarioSolicitante() == u.getIdUsuario();
            boolean esDeMiGaraje = false;

            String matCita = normalizar(m.getFkVehiculo());
            for (Vehiculo v : misVehiculos) {
                if (normalizar(v.getMatricula()).equals(matCita)) {
                    esDeMiGaraje = true;
                    break;
                }
            }

            if (esMiSolicitada || esDeMiGaraje) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    private List<Vehiculo> obtenerVehiculosUsuario(int idUsuario) throws SQLException {
        return vehiculoDAO.listarPorUsuario(idUsuario);
    }

    private boolean perteneceATab(Mantenimiento m) {
        String est = normalizar(m.getEstado());
        if (tabActual.equals("HISTORIAL")) {
            return est.equals("FINALIZADO");
        }
        return !est.equals("FINALIZADO") && !est.equals("CANCELADO");
    }

    private void verDetalle(Mantenimiento m, String mat) {
        try {
            Vehiculo v = vehiculoDAO.obtenerPorId(mat);
            Taller t = tallerDAO.obtenerPorId(m.getFkTaller());
            String nombreTaller = t != null ? t.getNombre() + " (" + t.getUbicacion() + ")" : "Taller #" + m.getFkTaller();

            String texto = "Servicio: " + m.getTipo()
                    + "\nFecha: " + (m.getFecha() != null ? m.getFecha().toLocalDateTime().format(FMT_CITA) : "-")
                    + "\nTaller: " + nombreTaller;

            if (m.getCoste() > 0) {
                texto += "\nCoste: " + String.format("%.2f €", m.getCoste());
            }
            if (v != null) {
                Garaje g = garajeDAO.obtenerPorId(v.getFkGaraje());
                texto += "\n\nVehículo: " + v.getMarca() + " " + v.getModelo()
                        + "\nMatrícula: " + mat
                        + "\nTipo / Año: " + v.getTipo() + " · " + v.getAnio()
                        + "\nGaraje: " + (g != null ? g.getNombre() : "Desconocido");
            }
            if (m.getFkUsuarioSolicitante() != null) {
                Usuario u = usuarioDAO.obtenerPorId(m.getFkUsuarioSolicitante());
                if (u != null) {
                    texto += "\nSolicitante: " + u.getNombre();
                }
            }
            alerta(Alert.AlertType.INFORMATION, "Detalle de la cita", texto);
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar los detalles.");
        }
    }

    @FXML
    private void handleNuevaCita() {
        Usuario actual = SesionActual.getUsuario();
        if (actual == null) return;

        List<Vehiculo> disponibles = new ArrayList<>();
        List<Taller> talleres;
        try {
            for (Vehiculo v : obtenerVehiculosUsuario(actual.getIdUsuario())) {
                if (!"EN_TALLER".equalsIgnoreCase(v.getEstado())) {
                    disponibles.add(v);
                }
            }
            talleres = tallerDAO.listarTodos();
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar tus vehículos o talleres.");
            return;
        }

        if (disponibles.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Sin vehículos", "No tienes vehículos disponibles en tus garajes.");
            return;
        }
        if (talleres.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Sin talleres", "No hay talleres registrados en el sistema.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Añadir nueva cita");
        dialog.setHeaderText("Solicitar cita de mantenimiento");
        ButtonType btnOk = new ButtonType("Guardar cita", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        ComboBox<String> cbVeh = new ComboBox<>();
        for (Vehiculo v : disponibles) {
            cbVeh.getItems().add(v.getMarca() + " " + v.getModelo() + " (" + normalizar(v.getMatricula()) + ")");
        }
        cbVeh.getSelectionModel().selectFirst();

        ComboBox<String> cbTal = new ComboBox<>();
        for (Taller t : talleres) {
            cbTal.getItems().add(t.getNombre() + " (" + t.getUbicacion() + ")");
        }
        cbTal.getSelectionModel().selectFirst();

        TextField txtServ = new TextField();
        txtServ.setPromptText("Ej: Revisión ITV");
        DatePicker dp = new DatePicker(LocalDate.now().plusDays(1));
        TextField txtHora = new TextField("10:00");
        Label lblAviso = new Label();
        lblAviso.getStyleClass().add("login-error");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.addRow(0, new Label("Vehículo:"), cbVeh);
        grid.addRow(1, new Label("Taller:"), cbTal);
        grid.addRow(2, new Label("Servicio:"), txtServ);
        grid.addRow(3, new Label("Fecha:"), dp);
        grid.addRow(4, new Label("Hora (HH:mm):"), txtHora);
        grid.add(lblAviso, 0, 5, 2, 1);
        dialog.getDialogPane().setContent(grid);

        Button botonGuardar = (Button) dialog.getDialogPane().lookupButton(btnOk);
        botonGuardar.addEventFilter(ActionEvent.ACTION, ev -> {
            if (txtServ.getText().isBlank() || dp.getValue() == null) {
                lblAviso.setText("Completa todos los campos.");
                ev.consume();
            } else if (convertirFechaHora(dp.getValue(), txtHora.getText()) == null) {
                lblAviso.setText("Hora inválida. Usa formato HH:mm.");
                ev.consume();
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) == btnOk) {
            int idxVeh = cbVeh.getSelectionModel().getSelectedIndex();
            int idxTal = cbTal.getSelectionModel().getSelectedIndex();
            Vehiculo vehElegido = disponibles.get(idxVeh);
            Taller talElegido = talleres.get(idxTal);
            Timestamp fechaHora = convertirFechaHora(dp.getValue(), txtHora.getText());

            Mantenimiento nueva = new Mantenimiento();
            nueva.setFkTaller(talElegido.getIdTaller());
            nueva.setFkVehiculo(normalizar(vehElegido.getMatricula()));
            nueva.setFecha(fechaHora);
            nueva.setTipo(txtServ.getText().trim());
            nueva.setCoste(0.0);
            nueva.setEstado("PENDIENTE_TALLER");
            nueva.setFkUsuarioSolicitante(actual.getIdUsuario());

            try {
                mantenimientoDAO.insertar(nueva);
                cargarCitas();
                alerta(Alert.AlertType.INFORMATION, "Cita solicitada", "La petición se ha enviado al taller.");
            } catch (SQLException e) {
                alerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar la cita.");
            }
        }
    }

    private Timestamp convertirFechaHora(LocalDate fecha, String horaTexto) {
        try {
            LocalTime hora = LocalTime.parse(horaTexto.trim(), FMT_HORA);
            return Timestamp.valueOf(LocalDateTime.of(fecha, hora));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String normalizar(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }

    private void alerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}