package com.planauto.controller;

import com.planauto.dao.*;
import com.planauto.model.*;
import com.planauto.utils.SesionActual;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

public class VehiculosController {

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_HORA_INPUT = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter FMT_HORA_TEXTO = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private StackPane rootVehiculos;
    @FXML private Label lblSubtituloVista;

    @FXML private VBox panelModoUsuario;
    @FXML private ComboBox<Garaje> cbGarajes;
    @FXML private Button btnRenombrarGaraje, btnEliminarGaraje, btnAnadirMiembro, btnAnadirVehiculo;
    @FXML private HBox boxMiembrosGaraje;
    @FXML private VBox boxPropuestasUsuario;
    @FXML private Button btnTabEnGaraje, btnTabEnTaller;
    @FXML private FlowPane flowVehiculosUsuario;

    @FXML private VBox panelModoMecanico;
    @FXML private Label lblNombreTaller, lblUbicacionTaller;
    @FXML private FlowPane flowMecanicosTaller;
    @FXML private Button btnTabPeticiones, btnTabEnMantenimiento;
    @FXML private FlowPane flowMantenimientosTaller;

    private final GarajeDAO garajeDAO = new GarajeDAO();
    private final RolDAO rolDAO = new RolDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final MantenimientoDAO mantenimientoDAO = new MantenimientoDAO();
    private final TallerDAO tallerDAO = new TallerDAO();
    private final MecanicoDAO mecanicoDAO = new MecanicoDAO();

    private Garaje garajeActual;
    private boolean esAdminGarajeActual = false;
    private boolean tabUsuarioEnGaraje = true;
    private boolean tabMecanicoPeticiones = true;
    private boolean recargandoCombo = false;

    @FXML
    public void initialize() {
        boolean esMec = SesionActual.esMecanico();
        panelModoUsuario.setVisible(!esMec);
        panelModoUsuario.setManaged(!esMec);
        panelModoMecanico.setVisible(esMec);
        panelModoMecanico.setManaged(esMec);

        if (esMec) {
            lblSubtituloVista.setText("Gestiona las peticiones de cita y los vehículos actualmente en tu taller.");
            inicializarModoMecanico();
        } else if (SesionActual.esUsuario()) {
            lblSubtituloVista.setText("Revisa toda la información de tus vehículos y garajes en un solo sitio.");
            inicializarModoUsuario();
        }
    }

    private String normalizarMatricula(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }

    private boolean esIgual(String actual, String esperado) {
        return actual != null && actual.equalsIgnoreCase(esperado);
    }

    private boolean esMiGaraje(Garaje g) {
        return g != null && "Mi garaje".equalsIgnoreCase(g.getNombre());
    }

    // ================= MODO USUARIO =================

    private void inicializarModoUsuario() {
        cbGarajes.setConverter(new StringConverter<>() {
            @Override public String toString(Garaje g) { return g == null ? "" : g.getNombre(); }
            @Override public Garaje fromString(String s) { return null; }
        });
        cbGarajes.valueProperty().addListener((obs, ant, sel) -> {
            if (!recargandoCombo && sel != null) {
                garajeActual = sel;
                cargarDetalleGarajeActual();
            }
        });
        recargarGarajesUsuario(null);
    }

    private void recargarGarajesUsuario(Integer idSeleccionar) {
        Usuario u = SesionActual.getUsuario();
        if (u == null) return;

        recargandoCombo = true;
        try {
            List<Rol> roles = obtenerRolesUsuario(u.getIdUsuario());
            if (roles.isEmpty()) {
                crearGarajeConAdmin("Mi garaje", u.getIdUsuario());
                roles = obtenerRolesUsuario(u.getIdUsuario());
            }

            List<Garaje> garajes = new ArrayList<>();
            for (Rol r : roles) {
                Garaje g = garajeDAO.obtenerPorId(r.getIdGaraje());
                if (g != null) garajes.add(g);
            }

            cbGarajes.setItems(FXCollections.observableArrayList(garajes));
            if (garajes.isEmpty()) {
                garajeActual = null;
                boxMiembrosGaraje.getChildren().clear();
                boxPropuestasUsuario.setVisible(false);
                boxPropuestasUsuario.setManaged(false);
                flowVehiculosUsuario.getChildren().clear();
                return;
            }

            Garaje elegido = garajes.stream()
                    .filter(g -> idSeleccionar != null && g.getIdGaraje() == idSeleccionar)
                    .findFirst()
                    .orElse(garajes.get(0));

            cbGarajes.setValue(elegido);
            garajeActual = elegido;
            cargarDetalleGarajeActual();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar tus garajes.");
        } finally {
            recargandoCombo = false;
        }
    }

    private Garaje crearGarajeConAdmin(String nombre, int idUsuario) throws SQLException {
        Garaje g = new Garaje();
        g.setNombre(nombre);
        garajeDAO.insertar(g);

        Garaje creado = garajeDAO.listarTodos().stream()
                .max(Comparator.comparingInt(Garaje::getIdGaraje))
                .orElse(null);

        if (creado != null) {
            rolDAO.insertar(new Rol(idUsuario, creado.getIdGaraje(), "Admin"));
        }
        return creado;
    }

    private List<Rol> obtenerRolesUsuario(int idUsuario) throws SQLException {
        return rolDAO.listarTodos().stream()
                .filter(r -> r.getIdUsuario() == idUsuario)
                .collect(Collectors.toList());
    }

    private void cargarDetalleGarajeActual() {
        Usuario actual = SesionActual.getUsuario();
        if (garajeActual == null || actual == null) return;

        try {
            Rol miRol = rolDAO.obtenerPorId(actual.getIdUsuario(), garajeActual.getIdGaraje());
            esAdminGarajeActual = miRol != null && esIgual(miRol.getRol(), "Admin");
            boolean protegido = esMiGaraje(garajeActual);

            mostrarBoton(btnRenombrarGaraje, esAdminGarajeActual && !protegido);
            mostrarBoton(btnEliminarGaraje, esAdminGarajeActual && !protegido);
            mostrarBoton(btnAnadirMiembro, esAdminGarajeActual && !protegido);
            mostrarBoton(btnAnadirVehiculo, esAdminGarajeActual);

            pintarMiembros(actual.getIdUsuario());
            List<Vehiculo> vehiculos = vehiculoDAO.listarTodos().stream()
                    .filter(v -> v.getFkGaraje() == garajeActual.getIdGaraje())
                    .collect(Collectors.toList());

            pintarPropuestasUsuario(vehiculos);
            pintarVehiculosUsuario(vehiculos);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error al cargar los datos del garaje.");
        }
    }

    private void pintarMiembros(int idUsuarioActual) throws SQLException {
        boxMiembrosGaraje.getChildren().clear();
        for (Rol r : rolDAO.listarTodos()) {
            if (r.getIdGaraje() != garajeActual.getIdGaraje()) continue;
            Usuario u = usuarioDAO.obtenerPorId(r.getIdUsuario());
            if (u == null) continue;

            boolean esAdmin = esIgual(r.getRol(), "Admin");
            Label lbl = new Label(esAdmin ? u.getNombre() + " (Admin)" : u.getNombre());
            lbl.setStyle("-fx-text-fill: #5b1ee6; -fx-font-weight: bold; -fx-font-size: 12px;");

            HBox chip = new HBox(6, lbl);
            chip.setAlignment(Pos.CENTER);
            chip.getStyleClass().add("veh-chip-miembro");

            if (esAdminGarajeActual && !esAdmin) {
                Button btnX = new Button("×");
                btnX.setStyle("-fx-background-color: transparent; -fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-padding: 0 2;");
                btnX.setOnAction(e -> confirmarSalidaMiembro(u,
                        "¿Estás seguro que quieres eliminar a \"" + u.getNombre() + "\" del garaje?",
                        "Eliminar miembro", "Eliminar", false));
                chip.getChildren().add(btnX);
            } else if (!esAdmin && u.getIdUsuario() == idUsuarioActual) {
                Button btnSalir = new Button("Salir del garaje");
                btnSalir.getStyleClass().add("veh-btn-peligro-mini");
                btnSalir.setStyle("-fx-padding: 2 8; -fx-font-size: 11px;");
                btnSalir.setOnAction(e -> confirmarSalidaMiembro(u,
                        "¿Estás seguro que quieres salir de \"" + garajeActual.getNombre() + "\"?",
                        "Salir del garaje", "Salir", true));
                chip.getChildren().add(btnSalir);
            }
            boxMiembrosGaraje.getChildren().add(chip);
        }
    }

    private void confirmarSalidaMiembro(Usuario u, String mensaje, String titulo, String textoConfirmar, boolean salir) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje);
        a.setTitle(titulo);
        a.setHeaderText(null);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType ok = new ButtonType(textoConfirmar, ButtonBar.ButtonData.OK_DONE);
        a.getButtonTypes().setAll(cancel, ok);

        if (a.showAndWait().orElse(cancel) == ok) {
            try {
                rolDAO.eliminar(u.getIdUsuario(), garajeActual.getIdGaraje());
                if (salir) recargarGarajesUsuario(null);
                else cargarDetalleGarajeActual();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", salir ? "No se pudo salir del garaje." : "No se pudo eliminar al miembro.");
            }
        }
    }

    private void pintarPropuestasUsuario(List<Vehiculo> vehiculos) throws SQLException {
        boxPropuestasUsuario.getChildren().clear();
        Set<String> mats = vehiculos.stream()
                .map(v -> normalizarMatricula(v.getMatricula()))
                .collect(Collectors.toSet());

        List<Mantenimiento> lista = mantenimientoDAO.listarTodos().stream()
                .filter(m -> mats.contains(normalizarMatricula(m.getFkVehiculo())))
                .filter(m -> esIgual(m.getEstado(), "PENDIENTE_USUARIO") || esIgual(m.getEstado(), "PENDIENTE_TALLER"))
                .collect(Collectors.toList());

        boxPropuestasUsuario.setVisible(!lista.isEmpty());
        boxPropuestasUsuario.setManaged(!lista.isEmpty());

        for (Mantenimiento m : lista) {
            Taller t = tallerDAO.obtenerPorId(m.getFkTaller());
            String nomT = t != null ? t.getNombre() : "Taller #" + m.getFkTaller();
            boolean propTaller = esIgual(m.getEstado(), "PENDIENTE_USUARIO");

            Label titulo = new Label((propTaller ? "Cambio de fecha propuesto por " : "Petición enviada a ")
                    + nomT + " (" + normalizarMatricula(m.getFkVehiculo()) + ")");
            titulo.setStyle("-fx-font-weight: bold; -fx-text-fill: #92400e; -fx-font-size: 13px;");

            Label desc = new Label("Servicio: " + m.getTipo() + " · Fecha: " + m.getFecha().toLocalDateTime().format(FMT_FECHA));
            desc.setStyle("-fx-text-fill: #78350f; -fx-font-size: 12px;");

            Region esp = new Region();
            HBox.setHgrow(esp, Priority.ALWAYS);
            HBox banner = new HBox(12, new VBox(3, titulo, desc), esp);
            banner.setAlignment(Pos.CENTER_LEFT);
            banner.getStyleClass().add("veh-banner-aviso");

            if (propTaller) {
                Button btnAc = new Button("Aceptar fecha");
                btnAc.getStyleClass().add("veh-btn-pildora-sec");
                btnAc.setOnAction(e -> actualizarEstados(m, "EN_MANTENIMIENTO", "EN_TALLER", true));

                Button btnCam = new Button("Cambiar fecha");
                btnCam.getStyleClass().add("veh-btn-pildora-sec");
                btnCam.setOnAction(e -> proponerNuevaFecha(m, true));
                banner.getChildren().addAll(btnAc, btnCam);
            }

            Button btnCanc = new Button("Cancelar");
            btnCanc.getStyleClass().add("veh-btn-peligro-mini");
            btnCanc.setOnAction(e -> cancelarMantenimiento(m));
            banner.getChildren().add(btnCanc);
            boxPropuestasUsuario.getChildren().add(banner);
        }
    }

    private void pintarVehiculosUsuario(List<Vehiculo> vehiculos) {
        flowVehiculosUsuario.getChildren().clear();
        List<Vehiculo> filtrados = vehiculos.stream()
                .filter(v -> tabUsuarioEnGaraje != esIgual(v.getEstado(), "EN_TALLER"))
                .collect(Collectors.toList());

        if (filtrados.isEmpty()) {
            Label vacio = new Label(tabUsuarioEnGaraje
                    ? "No hay vehículos estacionados actualmente en este garaje."
                    : "Ningún vehículo de este garaje está actualmente en el taller.");
            vacio.getStyleClass().add("login-subtitulo");
            vacio.setPadding(new Insets(16));
            flowVehiculosUsuario.getChildren().add(vacio);
            return;
        }
        filtrados.forEach(v -> flowVehiculosUsuario.getChildren().add(crearTarjetaVehiculo(v)));
    }

    private VBox crearTarjetaVehiculo(Vehiculo v) {
        String mStr = normalizarMatricula(v.getMatricula());
        Label icono = new Label(obtenerIconoTipo(v.getTipo()));
        icono.setStyle("-fx-font-size: 26px; -fx-text-fill: #5b1ee6;");
        StackPane boxIcono = new StackPane(icono);
        boxIcono.setPrefSize(78, 64);
        boxIcono.setStyle("-fx-background-color: #f3f0fc; -fx-background-radius: 16;");

        Label lblNom = new Label(v.getMarca() + " " + v.getModelo());
        lblNom.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1f1635;");
        Label lblSub = new Label(v.getAnio() + " · " + mStr + " (" + v.getTipo() + ")");
        lblSub.setStyle("-fx-text-fill: #6b6480; -fx-font-size: 13px;");

        HBox top = new HBox(14, boxIcono, new VBox(3, lblNom, lblSub));
        top.setAlignment(Pos.CENTER_LEFT);

        Button btnDet = crearBotonBarra("Detalles", () -> mostrarDetalles(v));
        Button btnHis = crearBotonBarra("Historial", () -> mostrarHistorial(v));
        Button btnCita = crearBotonBarra("Pedir cita", () -> abrirDialogoPedirCita(v));
        btnCita.setDisable(esIgual(v.getEstado(), "EN_TALLER"));

        HBox barra = new HBox(6, btnDet, btnHis, btnCita);
        barra.setAlignment(Pos.CENTER);
        barra.getStyleClass().add("veh-barra-acciones");

        VBox card = new VBox(12, top, barra);
        card.setPrefWidth(340);
        card.getStyleClass().add("veh-tarjeta");

        if (esAdminGarajeActual) {
            Button btnEd = new Button("Editar / Mover");
            btnEd.getStyleClass().add("veh-btn-pildora-sec");
            btnEd.setOnAction(e -> abrirDialogoVehiculo(v));

            Button btnDel = new Button("Eliminar");
            btnDel.getStyleClass().add("veh-btn-peligro-mini");
            btnDel.setOnAction(e -> eliminarVehiculo(v));

            HBox adminBar = new HBox(8, btnEd, btnDel);
            adminBar.setAlignment(Pos.CENTER_RIGHT);
            card.getChildren().add(adminBar);
        }
        return card;
    }

    @FXML private void mostrarTabEnGaraje() { cambiarTabUsuario(true); }
    @FXML private void mostrarTabEnTaller() { cambiarTabUsuario(false); }

    private void cambiarTabUsuario(boolean enGaraje) {
        tabUsuarioEnGaraje = enGaraje;
        btnTabEnGaraje.getStyleClass().setAll(enGaraje ? "veh-tab-btn-activo" : "veh-tab-btn");
        btnTabEnTaller.getStyleClass().setAll(!enGaraje ? "veh-tab-btn-activo" : "veh-tab-btn");
        cargarDetalleGarajeActual();
    }

    @FXML
    private void handleNuevoGaraje() {
        Usuario u = SesionActual.getUsuario();
        if (u == null) return;

        pedirTexto("Nuevo garaje", "Nombre del garaje:", "").filter(s -> !s.isBlank()).ifPresent(nombre -> {
            try {
                Garaje creado = crearGarajeConAdmin(nombre.trim(), u.getIdUsuario());
                recargarGarajesUsuario(creado != null ? creado.getIdGaraje() : null);
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo crear el garaje.");
            }
        });
    }

    @FXML
    private void handleRenombrarGaraje() {
        if (!esAdminGarajeActual || garajeActual == null || esMiGaraje(garajeActual)) return;
        pedirTexto("Renombrar garaje", "Nuevo nombre:", garajeActual.getNombre()).filter(s -> !s.isBlank()).ifPresent(nombre -> {
            try {
                garajeActual.setNombre(nombre.trim());
                garajeDAO.actualizar(garajeActual);
                recargarGarajesUsuario(garajeActual.getIdGaraje());
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo renombrar el garaje.");
            }
        });
    }

    @FXML
    private void handleEliminarGaraje() {
        if (!esAdminGarajeActual || garajeActual == null || esMiGaraje(garajeActual)) return;
        if (!confirmar("¿Eliminar el garaje \"" + garajeActual.getNombre() + "\" y sus vehículos?")) return;
        try {
            garajeDAO.eliminar(garajeActual.getIdGaraje());
            recargarGarajesUsuario(null);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar el garaje.");
        }
    }

    @FXML
    private void handleAnadirMiembro() {
        if (!esAdminGarajeActual || garajeActual == null || esMiGaraje(garajeActual)) return;
        pedirTexto("Añadir miembro", "Correo o nombre de usuario:", "")
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .ifPresent(buscado -> {
                    try {
                        Usuario u = usuarioDAO.listarTodos().stream()
                                .filter(x -> x.getCorreoElectronico().equalsIgnoreCase(buscado) || x.getNombre().equalsIgnoreCase(buscado))
                                .findFirst()
                                .orElse(null);

                        if (u == null) {
                            mostrarAlerta(Alert.AlertType.WARNING, "No encontrado", "No existe ningún usuario con ese correo o nombre.");
                            return;
                        }
                        if (rolDAO.obtenerPorId(u.getIdUsuario(), garajeActual.getIdGaraje()) != null) {
                            mostrarAlerta(Alert.AlertType.INFORMATION, "Ya es miembro", "Ese usuario ya pertenece a este garaje.");
                            return;
                        }
                        rolDAO.insertar(new Rol(u.getIdUsuario(), garajeActual.getIdGaraje(), "Miembro"));
                        cargarDetalleGarajeActual();
                    } catch (SQLException e) {
                        mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo añadir al usuario.");
                    }
                });
    }

    @FXML
    private void handleAnadirVehiculo() {
        abrirDialogoVehiculo(null);
    }

    private void abrirDialogoVehiculo(Vehiculo existente) {
        Usuario actual = SesionActual.getUsuario();
        if (!esAdminGarajeActual || garajeActual == null || actual == null) return;

        String mInit = existente != null ? normalizarMatricula(existente.getMatricula()) : "";
        int anioMaximo = LocalDate.now().getYear() + 1;

        Dialog<Vehiculo> dialog = new Dialog<>();
        dialog.setTitle(existente == null ? "Nuevo vehículo" : "Editar vehículo");
        dialog.setHeaderText(existente == null ? "Añadir vehículo a " + garajeActual.getNombre() : "Modificar " + mInit);
        ButtonType btnOk = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        TextField txtMat = new TextField(mInit);
        txtMat.setDisable(existente != null);
        TextField txtMarca = new TextField(existente != null ? existente.getMarca() : "");
        TextField txtModelo = new TextField(existente != null ? existente.getModelo() : "");
        ComboBox<String> cbTipo = new ComboBox<>(FXCollections.observableArrayList("Coche", "Moto", "Camion", "Furgoneta", "Quad"));
        cbTipo.setValue(existente != null ? existente.getTipo() : "Coche");
        TextField txtAnio = new TextField(existente != null ? String.valueOf(existente.getAnio()) : String.valueOf(LocalDate.now().getYear()));

        ComboBox<Garaje> cbDestino = new ComboBox<>();
        cbDestino.setConverter(cbGarajes.getConverter());
        try {
            List<Garaje> admins = new ArrayList<>();
            for (Rol r : obtenerRolesUsuario(actual.getIdUsuario())) {
                if (esIgual(r.getRol(), "Admin")) {
                    Garaje g = garajeDAO.obtenerPorId(r.getIdGaraje());
                    if (g != null) admins.add(g);
                }
            }
            cbDestino.setItems(FXCollections.observableArrayList(admins));
            int idAct = existente != null ? existente.getFkGaraje() : garajeActual.getIdGaraje();
            admins.stream().filter(g -> g.getIdGaraje() == idAct).findFirst().ifPresent(cbDestino::setValue);
        } catch (SQLException ignored) {}

        Label lblAviso = crearEtiquetaError();
        GridPane grid = crearFormulario(
                "Matrícula:", txtMat,
                "Marca:", txtMarca,
                "Modelo:", txtModelo,
                "Tipo:", cbTipo,
                "Año:", txtAnio,
                "Garaje:", cbDestino
        );
        grid.add(lblAviso, 0, 6, 2, 1);
        dialog.getDialogPane().setContent(grid);

        ((Button) dialog.getDialogPane().lookupButton(btnOk)).addEventFilter(ActionEvent.ACTION, ev -> {
            if (normalizarMatricula(txtMat.getText()).isEmpty() || txtMarca.getText().isBlank()
                    || txtModelo.getText().isBlank() || txtAnio.getText().isBlank()) {
                lblAviso.setText("Completa matrícula, marca, modelo y año.");
                ev.consume();
                return;
            }
            try {
                int a = Integer.parseInt(txtAnio.getText().trim());
                if (a < 1900 || a > anioMaximo) {
                    lblAviso.setText("Introduce un año entre 1900 y " + anioMaximo + ".");
                    ev.consume();
                }
            } catch (NumberFormatException ex) {
                lblAviso.setText("El año debe ser un número válido.");
                ev.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn != btnOk) return null;
            Vehiculo v = existente != null ? existente : new Vehiculo();
            v.setMatricula(normalizarMatricula(txtMat.getText()));
            v.setMarca(txtMarca.getText().trim());
            v.setModelo(txtModelo.getText().trim());
            v.setTipo(cbTipo.getValue() != null ? cbTipo.getValue() : "Coche");
            v.setAnio(Integer.parseInt(txtAnio.getText().trim()));
            v.setFkGaraje(cbDestino.getValue() != null ? cbDestino.getValue().getIdGaraje() : garajeActual.getIdGaraje());
            if (existente == null) v.setEstado("EN_GARAJE");
            return v;
        });

        dialog.showAndWait().ifPresent(v -> {
            try {
                if (existente == null) vehiculoDAO.insertar(v);
                else vehiculoDAO.actualizar(v);
                recargarGarajesUsuario(v.getFkGaraje());
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
            }
        });
    }

    private void eliminarVehiculo(Vehiculo v) {
        if (!esAdminGarajeActual) return;
        String mStr = normalizarMatricula(v.getMatricula());
        if (!confirmar("¿Eliminar el vehículo " + v.getMarca() + " " + v.getModelo() + " (" + mStr + ")?")) return;
        try {
            vehiculoDAO.eliminar(mStr);
            cargarDetalleGarajeActual();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar el vehículo.");
        }
    }

    private void mostrarDetalles(Vehiculo v) {
        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalles del vehículo",
                "Vehículo: " + v.getMarca() + " " + v.getModelo() + "\n"
                        + "Matrícula: " + normalizarMatricula(v.getMatricula()) + "\n"
                        + "Tipo: " + v.getTipo() + "\n"
                        + "Año: " + v.getAnio() + "\n"
                        + "Ubicación actual: " + (esIgual(v.getEstado(), "EN_TALLER") ? "En el taller" : "En el garaje"));
    }

    private void mostrarHistorial(Vehiculo v) {
        String mStr = normalizarMatricula(v.getMatricula());
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Historial de mantenimientos");
        dialog.setHeaderText(v.getMarca() + " " + v.getModelo() + " (" + mStr + ")");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        ListView<String> lista = new ListView<>();
        lista.setPrefSize(460, 260);
        try {
            List<Mantenimiento> hist = mantenimientoDAO.listarTodos().stream()
                    .filter(m -> normalizarMatricula(m.getFkVehiculo()).equalsIgnoreCase(mStr) && esIgual(m.getEstado(), "FINALIZADO"))
                    .sorted(Comparator.comparing(Mantenimiento::getFecha).reversed())
                    .collect(Collectors.toList());

            if (hist.isEmpty()) {
                lista.getItems().add("Este vehículo aún no tiene mantenimientos finalizados.");
            } else {
                for (Mantenimiento m : hist) {
                    Taller t = tallerDAO.obtenerPorId(m.getFkTaller());
                    String nomT = t != null ? t.getNombre() : "Taller #" + m.getFkTaller();
                    lista.getItems().add(m.getFecha().toLocalDateTime().format(FMT_FECHA)
                            + " · " + m.getTipo() + " (" + nomT + ") - " + String.format("%.2f €", m.getCoste()));
                }
            }
        } catch (SQLException e) {
            lista.getItems().add("Error al cargar el historial.");
        }
        dialog.getDialogPane().setContent(lista);
        dialog.showAndWait();
    }

    private void abrirDialogoPedirCita(Vehiculo v) {
        Usuario actual = SesionActual.getUsuario();
        if (actual == null) return;

        String mStr = normalizarMatricula(v.getMatricula());
        try {
            Mantenimiento enProceso = mantenimientoDAO.listarTodos().stream()
                    .filter(m -> normalizarMatricula(m.getFkVehiculo()).equalsIgnoreCase(mStr))
                    .filter(m -> esIgual(m.getEstado(), "PENDIENTE_TALLER") || esIgual(m.getEstado(), "PENDIENTE_USUARIO"))
                    .findFirst()
                    .orElse(null);

            if (enProceso != null) {
                Taller t = tallerDAO.obtenerPorId(enProceso.getFkTaller());
                String nomT = t != null ? t.getNombre() : "Taller #" + enProceso.getFkTaller();

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Petición en curso");
                alert.setHeaderText("Este vehículo ya tiene una petición pendiente");
                alert.setContentText("Vehículo: " + v.getMarca() + " " + v.getModelo() + " (" + mStr + ")\n"
                        + "Taller: " + nomT + "\nMantenimiento: " + enProceso.getTipo()
                        + "\nFecha: " + enProceso.getFecha().toLocalDateTime().format(FMT_FECHA));

                ButtonType btnCanc = new ButtonType("Cancelar petición", ButtonBar.ButtonData.LEFT);
                ButtonType btnCont = new ButtonType("Continuar", ButtonBar.ButtonData.LEFT);
                alert.getButtonTypes().setAll(btnCanc, btnCont);
                alert.getDialogPane().lookupAll(".button-bar").forEach(n -> {
                    if (n instanceof ButtonBar bar) bar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE);
                });

                if (alert.showAndWait().orElse(btnCont) == btnCanc) cancelarMantenimiento(enProceso);
                return;
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo comprobar el estado de las peticiones.");
            return;
        }

        Dialog<Mantenimiento> dialog = new Dialog<>();
        dialog.setTitle("Solicitar mantenimiento");
        dialog.setHeaderText("Pedir cita para " + v.getMarca() + " " + v.getModelo() + " (" + mStr + ")");
        ButtonType btnOk = new ButtonType("Enviar petición", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        ComboBox<Taller> cbTalleres = new ComboBox<>();
        cbTalleres.setConverter(new StringConverter<>() {
            @Override public String toString(Taller t) { return t == null ? "" : t.getNombre() + " (" + t.getUbicacion() + ")"; }
            @Override public Taller fromString(String s) { return null; }
        });
        try {
            cbTalleres.setItems(FXCollections.observableArrayList(tallerDAO.listarTodos()));
            if (!cbTalleres.getItems().isEmpty()) cbTalleres.getSelectionModel().selectFirst();
        } catch (SQLException ignored) {}

        TextField txtTipo = new TextField();
        txtTipo.setPromptText("Ej: Cambio de aceite y filtros");
        DatePicker dp = new DatePicker(LocalDate.now().plusDays(1));
        TextField txtHora = new TextField("10:00");
        Label lblAviso = crearEtiquetaError();

        GridPane grid = crearFormulario("Taller:", cbTalleres, "Mantenimiento:", txtTipo, "Fecha:", dp, "Hora (HH:mm):", txtHora);
        grid.add(lblAviso, 0, 4, 2, 1);
        dialog.getDialogPane().setContent(grid);

        ((Button) dialog.getDialogPane().lookupButton(btnOk)).addEventFilter(ActionEvent.ACTION, ev -> {
            if (cbTalleres.getValue() == null || txtTipo.getText().isBlank() || dp.getValue() == null) {
                lblAviso.setText("Completa taller, mantenimiento y fecha.");
                ev.consume();
                return;
            }
            if (parsearFechaHora(dp.getValue(), txtHora.getText()).isEmpty()) {
                lblAviso.setText("Hora inválida. Usa formato HH:mm (ejemplo 10:30).");
                ev.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn != btnOk) return null;
            Optional<Timestamp> ts = parsearFechaHora(dp.getValue(), txtHora.getText());
            if (ts.isEmpty()) return null;

            Mantenimiento m = new Mantenimiento();
            m.setFkTaller(cbTalleres.getValue().getIdTaller());
            m.setFkVehiculo(mStr);
            m.setFecha(ts.get());
            m.setTipo(txtTipo.getText().trim());
            m.setCoste(0.0);
            m.setEstado("PENDIENTE_TALLER");
            m.setFkUsuarioSolicitante(actual.getIdUsuario());
            return m;
        });

        dialog.showAndWait().ifPresent(m -> {
            try {
                mantenimientoDAO.insertar(m);
                cargarDetalleGarajeActual();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Petición enviada", "El taller ha recibido tu solicitud de mantenimiento.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo registrar la petición.");
            }
        });
    }

    // ================= MODO MECÁNICO =================

    private void inicializarModoMecanico() {
        Mecanico mec = SesionActual.getMecanico();
        if (mec == null) return;
        try {
            Taller t = tallerDAO.obtenerPorId(mec.getFkTaller());
            if (t != null) {
                lblNombreTaller.setText(t.getNombre());
                lblUbicacionTaller.setText("· " + t.getUbicacion());
            }

            flowMecanicosTaller.getChildren().clear();
            for (Mecanico comp : mecanicoDAO.listarTodos()) {
                if (comp.getFkTaller() != mec.getFkTaller()) continue;
                Label chip = new Label(comp.getIdMecanico() == mec.getIdMecanico() ? comp.getNombre() + " (Tú)" : comp.getNombre());
                chip.getStyleClass().add("veh-chip-miembro");
                flowMecanicosTaller.getChildren().add(chip);
            }
            cargarListaMantenimientosTaller();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo cargar la información del taller.");
        }
    }

    private void cargarListaMantenimientosTaller() {
        Mecanico mec = SesionActual.getMecanico();
        if (mec == null) return;
        flowMantenimientosTaller.getChildren().clear();
        try {
            List<Mantenimiento> lista = mantenimientoDAO.listarTodos().stream()
                    .filter(m -> m.getFkTaller() == mec.getFkTaller())
                    .filter(m -> tabMecanicoPeticiones
                            ? (esIgual(m.getEstado(), "PENDIENTE_TALLER") || esIgual(m.getEstado(), "PENDIENTE_USUARIO"))
                            : esIgual(m.getEstado(), "EN_MANTENIMIENTO"))
                    .sorted(Comparator.comparing(Mantenimiento::getFecha))
                    .collect(Collectors.toList());

            if (lista.isEmpty()) {
                Label vacio = new Label(tabMecanicoPeticiones
                        ? "No hay peticiones de cita pendientes para este taller."
                        : "No hay vehículos en mantenimiento actualmente.");
                vacio.getStyleClass().add("login-subtitulo");
                vacio.setPadding(new Insets(16));
                flowMantenimientosTaller.getChildren().add(vacio);
                return;
            }
            for (Mantenimiento m : lista) {
                flowMantenimientosTaller.getChildren().add(crearTarjetaTaller(m));
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error al cargar los mantenimientos del taller.");
        }
    }

    private VBox crearTarjetaTaller(Mantenimiento m) throws SQLException {
        String mStr = normalizarMatricula(m.getFkVehiculo());
        Vehiculo v = vehiculoDAO.obtenerPorId(mStr);
        String nomVeh = v != null ? v.getMarca() + " " + v.getModelo() + " (" + mStr + ")" : mStr;

        String nomProp = "Desconocido";
        if (m.getFkUsuarioSolicitante() != null) {
            Usuario u = usuarioDAO.obtenerPorId(m.getFkUsuarioSolicitante());
            if (u != null) nomProp = u.getNombre() + " (" + u.getCorreoElectronico() + ")";
        }

        Label lblVeh = new Label(nomVeh);
        lblVeh.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1f1635;");
        Label lblProp = new Label("Propietario / Solicitante: " + nomProp);
        lblProp.setStyle("-fx-text-fill: #5b1ee6; -fx-font-weight: bold; -fx-font-size: 12px;");
        Label lblTipo = new Label("Mantenimiento: " + m.getTipo());
        lblTipo.setStyle("-fx-text-fill: #241b35; -fx-font-size: 13px;");
        lblTipo.setWrapText(true);
        Label lblFecha = new Label("Fecha: " + m.getFecha().toLocalDateTime().format(FMT_FECHA));
        lblFecha.setStyle("-fx-text-fill: #6b6480; -fx-font-size: 12px;");

        VBox card = new VBox(10, lblVeh, lblProp, lblTipo, lblFecha);
        card.setPrefWidth(360);
        card.getStyleClass().add("veh-tarjeta");

        HBox acc = new HBox(8);
        acc.setAlignment(Pos.CENTER_LEFT);

        if (tabMecanicoPeticiones) {
            boolean espUsuario = esIgual(m.getEstado(), "PENDIENTE_USUARIO");
            Label lblEst = new Label(espUsuario ? "Esperando respuesta del usuario al cambio de fecha" : "Nueva petición pendiente de aceptar");
            lblEst.setStyle("-fx-text-fill: #b45309; -fx-font-size: 12px; -fx-font-weight: bold;");

            if (!espUsuario) {
                Button btnAc = new Button("Aceptar");
                btnAc.getStyleClass().add("veh-btn-pildora-sec");
                btnAc.setOnAction(e -> actualizarEstados(m, "EN_MANTENIMIENTO", "EN_TALLER", false));
                acc.getChildren().add(btnAc);
            }
            Button btnMover = new Button("Mover fecha");
            btnMover.getStyleClass().add("veh-btn-pildora-sec");
            btnMover.setOnAction(e -> proponerNuevaFecha(m, false));

            Button btnCanc = new Button("Cancelar");
            btnCanc.getStyleClass().add("veh-btn-peligro-mini");
            btnCanc.setOnAction(e -> cancelarMantenimiento(m));

            acc.getChildren().addAll(btnMover, btnCanc);
            card.getChildren().addAll(lblEst, acc);
        } else {
            Label lblCoste = new Label("Coste estimado / actual: " + String.format("%.2f €", m.getCoste()));
            lblCoste.setStyle("-fx-text-fill: #241b35; -fx-font-size: 12px;");

            Button btnEd = new Button("Editar");
            btnEd.getStyleClass().add("veh-btn-pildora-sec");
            btnEd.setOnAction(e -> editarEnCurso(m));

            Button btnFec = new Button("Cambiar fecha");
            btnFec.getStyleClass().add("veh-btn-pildora-sec");
            btnFec.setOnAction(e -> pedirNuevaFechaHora(m.getFecha()).ifPresent(ts -> {
                try {
                    mantenimientoDAO.actualizarFechaYEstado(m.getFkTaller(), mStr, m.getFecha(), ts, "EN_MANTENIMIENTO");
                    cargarListaMantenimientosTaller();
                } catch (SQLException ex) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo cambiar la fecha.");
                }
            }));

            Button btnFin = new Button("Finalizar");
            btnFin.getStyleClass().add("login-btn-principal");
            btnFin.setStyle("-fx-padding: 7 14 7 14; -fx-font-size: 12px;");
            btnFin.setOnAction(e -> {
                if (confirmar("¿Finalizar mantenimiento de " + mStr + "?\nEl vehículo volverá al garaje y quedará en el historial.")) {
                    actualizarEstados(m, "FINALIZADO", "EN_GARAJE", false);
                }
            });

            acc.getChildren().addAll(btnEd, btnFec, btnFin);
            card.getChildren().addAll(lblCoste, acc);
        }
        return card;
    }

    @FXML private void mostrarTabPeticiones() { cambiarTabMecanico(true); }
    @FXML private void mostrarTabEnMantenimiento() { cambiarTabMecanico(false); }

    private void cambiarTabMecanico(boolean peticiones) {
        tabMecanicoPeticiones = peticiones;
        btnTabPeticiones.getStyleClass().setAll(peticiones ? "veh-tab-btn-activo" : "veh-tab-btn");
        btnTabEnMantenimiento.getStyleClass().setAll(!peticiones ? "veh-tab-btn-activo" : "veh-tab-btn");
        cargarListaMantenimientosTaller();
    }

    private void editarEnCurso(Mantenimiento m) {
        String mStr = normalizarMatricula(m.getFkVehiculo());
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Editar mantenimiento");
        dialog.setHeaderText("Actualizar tarea realizada y coste (" + mStr + ")");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField txtTipo = new TextField(m.getTipo());
        TextField txtCoste = new TextField(String.valueOf(m.getCoste()));
        dialog.getDialogPane().setContent(crearFormulario("Mantenimiento:", txtTipo, "Coste (€):", txtCoste));

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                m.setFkVehiculo(mStr);
                m.setTipo(txtTipo.getText().trim());
                m.setCoste(Double.parseDouble(txtCoste.getText().trim().replace(",", ".")));
                mantenimientoDAO.actualizar(m);
                cargarListaMantenimientosTaller();
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.WARNING, "Coste inválido", "Introduce un importe numérico válido.");
            } catch (SQLException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar el mantenimiento.");
            }
        }
    }

    // ================= COMUNES =================

    private void actualizarEstados(Mantenimiento m, String estadoMant, String estadoVeh, boolean refrescarUsuario) {
        try {
            String mStr = normalizarMatricula(m.getFkVehiculo());
            m.setFkVehiculo(mStr);
            m.setEstado(estadoMant);
            mantenimientoDAO.actualizar(m);
            vehiculoDAO.actualizarEstado(mStr, estadoVeh);
            if (refrescarUsuario) cargarDetalleGarajeActual();
            else cargarListaMantenimientosTaller();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar el estado.");
        }
    }

    private void proponerNuevaFecha(Mantenimiento m, boolean esUsuario) {
        pedirNuevaFechaHora(m.getFecha()).ifPresent(ts -> {
            try {
                String sig = esUsuario ? "PENDIENTE_TALLER" : "PENDIENTE_USUARIO";
                mantenimientoDAO.actualizarFechaYEstado(m.getFkTaller(), normalizarMatricula(m.getFkVehiculo()), m.getFecha(), ts, sig);
                if (esUsuario) cargarDetalleGarajeActual();
                else cargarListaMantenimientosTaller();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar la fecha.");
            }
        });
    }

    private Optional<Timestamp> pedirNuevaFechaHora(Timestamp actual) {
        Dialog<Timestamp> dialog = new Dialog<>();
        dialog.setTitle("Proponer nueva fecha");
        dialog.setHeaderText("Selecciona la nueva fecha y hora");
        ButtonType btnOk = new ButtonType("Confirmar fecha", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        LocalDateTime ldt = actual.toLocalDateTime();
        DatePicker dp = new DatePicker(ldt.toLocalDate());
        TextField txtHora = new TextField(ldt.toLocalTime().format(FMT_HORA_TEXTO));
        Label lblAviso = crearEtiquetaError();

        GridPane grid = crearFormulario("Fecha:", dp, "Hora (HH:mm):", txtHora);
        grid.add(lblAviso, 0, 2, 2, 1);
        dialog.getDialogPane().setContent(grid);

        ((Button) dialog.getDialogPane().lookupButton(btnOk)).addEventFilter(ActionEvent.ACTION, ev -> {
            if (dp.getValue() == null || parsearFechaHora(dp.getValue(), txtHora.getText()).isEmpty()) {
                lblAviso.setText("Hora inválida. Usa formato HH:mm (ejemplo 10:30).");
                ev.consume();
            }
        });

        dialog.setResultConverter(btn -> btn == btnOk && dp.getValue() != null
                ? parsearFechaHora(dp.getValue(), txtHora.getText()).orElse(null)
                : null);
        return dialog.showAndWait();
    }

    private Optional<Timestamp> parsearFechaHora(LocalDate fecha, String horaStr) {
        try {
            LocalTime hora = LocalTime.parse(horaStr.trim(), FMT_HORA_INPUT);
            return Optional.of(Timestamp.valueOf(LocalDateTime.of(fecha, hora)));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    private void cancelarMantenimiento(Mantenimiento m) {
        try {
            mantenimientoDAO.eliminar(m.getFkTaller(), normalizarMatricula(m.getFkVehiculo()), m.getFecha());
            if (SesionActual.esMecanico()) cargarListaMantenimientosTaller();
            else cargarDetalleGarajeActual();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo cancelar la petición.");
        }
    }

    private GridPane crearFormulario(Object... pares) {
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(20));
        for (int i = 0; i + 1 < pares.length; i += 2) {
            g.addRow(i / 2, new Label(String.valueOf(pares[i])), (Node) pares[i + 1]);
        }
        return g;
    }

    private Label crearEtiquetaError() {
        Label lbl = new Label();
        lbl.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px; -fx-font-weight: bold;");
        return lbl;
    }

    private Button crearBotonBarra(String texto, Runnable accion) {
        Button b = new Button(texto);
        b.getStyleClass().add("veh-btn-mini");
        b.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(b, Priority.ALWAYS);
        b.setOnAction(e -> accion.run());
        return b;
    }

    private void mostrarBoton(Button b, boolean visible) {
        b.setVisible(visible);
        b.setManaged(visible);
    }

    private Optional<String> pedirTexto(String titulo, String etiqueta, String valorInicial) {
        TextInputDialog d = new TextInputDialog(valorInicial);
        d.setTitle(titulo);
        d.setHeaderText(null);
        d.setContentText(etiqueta);
        return d.showAndWait();
    }

    private boolean confirmar(String texto) {
        return new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.OK, ButtonType.CANCEL)
                .showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private String obtenerIconoTipo(String tipo) {
        if (tipo == null) return "🚗";
        switch (tipo) {
            case "Moto": return "🏍";
            case "Camion": return "🚚";
            case "Furgoneta": return "🚐";
            case "Quad": return "🛞";
            default: return "🚗";
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}