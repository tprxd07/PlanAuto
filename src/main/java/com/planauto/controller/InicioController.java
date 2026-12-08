package com.planauto.controller;

import com.planauto.dao.*;
import com.planauto.model.*;
import com.planauto.utils.SesionActual;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InicioController {

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", new Locale("es", "ES"));

    @FXML private Label lblSaludo;
    @FXML private Label lblSubtitulo;
    @FXML private Label lblVacio;
    @FXML private FlowPane flowActividad;

    private final MantenimientoDAO mantenimientoDAO = new MantenimientoDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final GarajeDAO garajeDAO = new GarajeDAO();

    @FXML
    public void initialize() {
        if (SesionActual.esMecanico()) {
            Mecanico mec = SesionActual.getMecanico();
            lblSaludo.setText("Hola, " + (mec != null ? mec.getNombre() : "Mecánico"));
            lblSubtitulo.setText("Resumen de los últimos mantenimientos y citas de tu taller.");
        } else {
            Usuario u = SesionActual.getUsuario();
            lblSaludo.setText("Hola, " + (u != null ? u.getNombre() : "Usuario"));
        }
        cargarActividadReciente();
    }

    private void cargarActividadReciente() {
        flowActividad.getChildren().clear();
        try {
            List<Mantenimiento> visibles = obtenerMantenimientosVisibles();

            visibles.sort((a, b) -> {
                if (a.getFecha() == null && b.getFecha() == null) return 0;
                if (a.getFecha() == null) return 1;
                if (b.getFecha() == null) return -1;
                return b.getFecha().compareTo(a.getFecha());
            });

            if (visibles.isEmpty()) {
                lblVacio.setVisible(true);
                lblVacio.setManaged(true);
                flowActividad.setVisible(false);
                flowActividad.setManaged(false);
                return;
            }

            lblVacio.setVisible(false);
            lblVacio.setManaged(false);
            flowActividad.setVisible(true);
            flowActividad.setManaged(true);

            int limite = Math.min(5, visibles.size());
            for (int i = 0; i < limite; i++) {
                HBox card = crearTarjetaActividad(visibles.get(i));
                if (card != null) {
                    flowActividad.getChildren().add(card);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            lblVacio.setVisible(true);
            lblVacio.setManaged(true);
        }
    }

    private HBox crearTarjetaActividad(Mantenimiento m) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/tarjetaActividad.fxml"));
            HBox card = loader.load();

            String matricula = normalizar(m.getFkVehiculo());
            String nombreGaraje = "Sin garaje";
            String datosVehiculo = matricula;

            try {
                Vehiculo v = vehiculoDAO.obtenerPorId(matricula);
                if (v != null) {
                    datosVehiculo = v.getMarca() + " " + v.getModelo() + " (" + matricula + ")";
                    Garaje g = garajeDAO.obtenerPorId(v.getFkGaraje());
                    if (g != null) {
                        nombreGaraje = g.getNombre();
                    }
                }
            } catch (SQLException ignored) {
            }

            Label lblEstado = (Label) card.lookup("#lblEstado");
            Label lblServicio = (Label) card.lookup("#lblServicio");
            Label lblVehiculoGaraje = (Label) card.lookup("#lblVehiculoGaraje");
            Label lblFecha = (Label) card.lookup("#lblFecha");

            lblEstado.setText(textoEstado(m.getEstado()));
            lblServicio.setText(m.getTipo());
            lblVehiculoGaraje.setText(datosVehiculo + " · Garaje: " + nombreGaraje);
            lblFecha.setText(m.getFecha() != null ? m.getFecha().toLocalDateTime().format(FMT_FECHA) : "");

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

        List<Vehiculo> misVehiculos = vehiculoDAO.listarPorUsuario(u.getIdUsuario());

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

    private String textoEstado(String estado) {
        String est = normalizar(estado);
        if (est.equals("EN_MANTENIMIENTO")) return "Mantenimiento en curso";
        if (est.equals("FINALIZADO")) return "Mantenimiento finalizado";
        if (est.equals("CANCELADO")) return "Cita cancelada";
        return "Próximo mantenimiento";
    }

    @FXML
    private void irAAgenda() {
        pulsarBotonMenu("#btnAgenda");
    }

    private void pulsarBotonMenu(String selectorBoton) {
        if (flowActividad.getScene() == null) return;
        Node nodo = flowActividad.getScene().getRoot().lookup(selectorBoton);
        if (nodo instanceof javafx.scene.control.Button botonMenu) {
            botonMenu.fire();
        }
    }

    private String normalizar(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }
}
