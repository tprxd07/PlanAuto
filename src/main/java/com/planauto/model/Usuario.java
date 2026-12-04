package com.planauto.model;

public class Usuario {
    private int idUsuario;
    private String nombre;
    private String correoElectronico;
    private String contrasena;


    // ===== CONSTRUCTORES ===== \\
    public Usuario() {}

    public Usuario(int idUsuario, String nombre, String correoElectronico, String contrasena) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correoElectronico = correoElectronico;
        this.contrasena = contrasena;
    }


    // ===== GETTERS && SETTERS ===== \\
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreoElectronico() { return correoElectronico; }
    public void setCorreoElectronico(String correoElectronico) { this.correoElectronico = correoElectronico; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }


    // ===== TO STRING ===== \\
    @Override
    public String toString() {
        return "USUARIO:\n" +
                " - ID: " + idUsuario + "\n" +
                " - Nombre: " + nombre + "\n" +
                " - Correo: " + correoElectronico + "\n" +
                " - Password: ********";
    }
}