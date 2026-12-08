package com.planauto.model;

public class Vehiculo {
    private String matricula;
    private String marca;
    private String modelo;
    private String tipo;
    private int anio;
    private int fkGaraje;
    private String estado = "EN_GARAJE";


    // ===== CONSTRUCTORES ===== \\
    public Vehiculo() {}

    public Vehiculo(String matricula, String marca, String modelo, String tipo, int anio, int fkGaraje) {
        this.matricula = matricula;
        this.marca = marca;
        this.modelo = modelo;
        this.tipo = tipo;
        this.anio = anio;
        this.fkGaraje = fkGaraje;
    }


    // ===== GETTERS && SETTERS ===== \\
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }
    public int getFkGaraje() { return fkGaraje; }
    public void setFkGaraje(int fkGaraje) { this.fkGaraje = fkGaraje; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }


    // ===== TO STRING ===== \\
    @Override
    public String toString() {
        return "VEHÍCULO:\n" +
                " - Matrícula: " + matricula + "\n" +
                " - Marca: " + marca + "\n" +
                " - Modelo: " + modelo + "\n" +
                " - Tipo: " + tipo + "\n" +
                " - Año: " + anio + "\n" +
                " - ID Garaje: " + fkGaraje;
    }
}