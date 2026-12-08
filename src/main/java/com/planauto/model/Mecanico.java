package com.planauto.model;

public class Mecanico {
    private int idMecanico;
    private String nombre;
    private String correoElectronico;
    private String contrasena;
    private int fkTaller;


    // ===== CONSTRUCTORES ===== \\
    public Mecanico() {}

    public Mecanico(int idMecanico, String nombre, String correoElectronico, String contrasena, int fkTaller) {
        this.idMecanico = idMecanico;
        this.nombre = nombre;
        this.correoElectronico = correoElectronico;
        this.contrasena = contrasena;
        this.fkTaller = fkTaller;
    }


    // ===== GETTERS && SETTERS ===== \\
    public int getIdMecanico() { return idMecanico; }
    public void setIdMecanico(int idMecanico) { this.idMecanico = idMecanico; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreoElectronico() { return correoElectronico; }
    public void setCorreoElectronico(String correoElectronico) { this.correoElectronico = correoElectronico; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public int getFkTaller() { return fkTaller; }
    public void setFkTaller(int fkTaller) { this.fkTaller = fkTaller; }


    // ===== TO STRING ===== \\
    @Override
    public String toString() {
        return "MECÁNICO:\n" +
                " - ID: " + idMecanico + "\n" +
                " - Nombre: " + nombre + "\n" +
                " - Correo: " + correoElectronico + "\n" +
                " - Password: ********\n" +
                " - ID Taller: " + fkTaller;
    }
}