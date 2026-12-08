package com.planauto.model;

public class Garaje {
    private int idGaraje;
    private String nombre;

    // ===== CONSTRUCTORES ===== \\
    public Garaje() {}

    public Garaje(int idGaraje, String nombre) {
        this.idGaraje = idGaraje;
        this.nombre = nombre;
    }

    // ===== GETTERS && SETTERS ===== \\
    public int getIdGaraje() { return idGaraje; }
    public void setIdGaraje(int idGaraje) { this.idGaraje = idGaraje; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    // ===== TO STRING ===== \\
    @Override
    public String toString() {
        return "GARAJE:\n" +
                " - ID: " + idGaraje + "\n" +
                " - Nombre: " + nombre;
    }
}