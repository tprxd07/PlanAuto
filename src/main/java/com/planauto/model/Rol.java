package com.planauto.model;

public class Rol {
    private int idUsuario;
    private int idGaraje;
    private String rol;


    // ===== CONSTRUCTORES ===== \\
    public Rol() {}

    public Rol(int idUsuario, int idGaraje, String rol) {
        this.idUsuario = idUsuario;
        this.idGaraje = idGaraje;
        this.rol = rol;
    }


    // ===== GETTERS && SETTERS ===== \\
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public int getIdGaraje() { return idGaraje; }
    public void setIdGaraje(int idGaraje) { this.idGaraje = idGaraje; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }


    // ===== TO STRING ===== \\
    @Override
    public String toString() {
        return "ROL:\n" +
                " - ID Usuario: " + idUsuario + "\n" +
                " - ID Garaje: " + idGaraje + "\n" +
                " - Rol: " + rol;
    }
}