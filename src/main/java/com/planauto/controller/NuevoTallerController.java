package com.planauto.controller;

import com.planauto.dao.TallerDAO;
import com.planauto.model.Taller;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.function.Consumer;

public class NuevoTallerController {

    @FXML private TextField txtNombreTaller;
    @FXML private TextField txtUbicacionTaller;
    @FXML private Label lblError;

    private final TallerDAO tallerDAO = new TallerDAO();
    private Consumer<Taller> onTallerCreado;

    public void setOnTallerCreado(Consumer<Taller> onTallerCreado) {
        this.onTallerCreado = onTallerCreado;
    }

    @FXML
    private void handleGuardar() {
        String nombre = txtNombreTaller.getText().trim();
        String ubicacion = txtUbicacionTaller.getText().trim();
        lblError.setText("");

        if (nombre.isEmpty() || ubicacion.isEmpty()) {
            lblError.setText("Completa el nombre y la ubicación del taller.");
            return;
        }

        try {
            Taller nuevo = new Taller();
            nuevo.setNombre(nombre);
            nuevo.setUbicacion(ubicacion);
            tallerDAO.insertar(nuevo);

            Taller creado = tallerDAO.listarTodos().stream()
                    .filter(t -> t.getNombre().equalsIgnoreCase(nombre) && t.getUbicacion().equalsIgnoreCase(ubicacion))
                    .reduce((primero, segundo) -> segundo)
                    .orElse(null);

            if (onTallerCreado != null) {
                onTallerCreado.accept(creado);
            }
            cerrarVentana();
        } catch (SQLException e) {
            lblError.setText("Error al guardar el taller en la base de datos.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombreTaller.getScene().getWindow();
        stage.close();
    }
}