package com.planauto.model;

public class Taller {
    private int idTaller;
    private String nombre;
    private String ubicacion;


    // ===== CONSTRUCTORES ===== \\
    public Taller() {}

    public Taller(int idTaller, String nombre, String ubicacion) {
        this.idTaller = idTaller;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
    }


    // ===== GETTERS && SETTERS ===== \\
    public int getIdTaller() { return idTaller; }
    public void setIdTaller(int idTaller) { this.idTaller = idTaller; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }


    // ===== TO STRING ===== \\
    @Override
    public String toString() {
        return "TALLER:\n" +
                " - ID: " + idTaller + "\n" +
                " - Nombre: " + nombre + "\n" +
                " - Ubicación: " + ubicacion;
    }
}