package com.planauto.model;

import java.sql.Timestamp;

public class Mantenimiento {
    private int fkTaller;
    private String fkVehiculo;
    private Timestamp fecha;
    private String tipo;
    private double coste;
    private String estado = "FINALIZADO";
    private Integer fkUsuarioSolicitante;

    // ===== CONSTRUCTORES ===== \\
    public Mantenimiento() {}

    public Mantenimiento(int fkTaller, String fkVehiculo, Timestamp fecha, String tipo, double coste) {
        this.fkTaller = fkTaller;
        this.fkVehiculo = fkVehiculo;
        this.fecha = fecha;
        this.tipo = tipo;
        this.coste = coste;
    }

    // ===== GETTERS && SETTERS ===== \\
    public int getFkTaller() { return fkTaller; }
    public void setFkTaller(int fkTaller) { this.fkTaller = fkTaller; }
    public String getFkVehiculo() { return fkVehiculo; }
    public void setFkVehiculo(String fkVehiculo) { this.fkVehiculo = fkVehiculo; }
    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public double getCoste() { return coste; }
    public void setCoste(double coste) { this.coste = coste; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getFkUsuarioSolicitante() { return fkUsuarioSolicitante; }
    public void setFkUsuarioSolicitante(Integer fkUsuarioSolicitante) { this.fkUsuarioSolicitante = fkUsuarioSolicitante; }

    // ===== TO STRING ===== \\
    @Override
    public String toString() {
        return "MANTENIMIENTO:\n" +
                " - ID Taller: " + fkTaller + "\n" +
                " - Matrícula Vehículo: " + fkVehiculo + "\n" +
                " - Fecha: " + fecha + "\n" +
                " - Tipo: " + tipo + "\n" +
                " - Coste: " + coste + " €";
    }
}