package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Vehiculo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    public void insertar(Vehiculo vehiculo) throws SQLException {
        String sql = "INSERT INTO Vehiculos (Matricula, Marca, Modelo, Tipo, Anio, FK_Garaje) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehiculo.getMatricula());
            ps.setString(2, vehiculo.getMarca());
            ps.setString(3, vehiculo.getModelo());
            ps.setString(4, vehiculo.getTipo());
            ps.setInt(5, vehiculo.getAnio());
            ps.setInt(6, vehiculo.getFkGaraje());
            ps.executeUpdate();
        }
    }

    public List<Vehiculo> listarTodos() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Vehiculos";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vehiculo vehiculo = new Vehiculo();
                vehiculo.setMatricula(rs.getString("Matricula"));
                vehiculo.setMarca(rs.getString("Marca"));
                vehiculo.setModelo(rs.getString("Modelo"));
                vehiculo.setTipo(rs.getString("Tipo"));
                vehiculo.setAnio(rs.getInt("Anio"));
                vehiculo.setFkGaraje(rs.getInt("FK_Garaje"));
                lista.add(vehiculo);
            }
        }
        return lista;
    }

    public Vehiculo obtenerPorId(String matricula) throws SQLException {
        String sql = "SELECT * FROM Vehiculos WHERE Matricula = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Vehiculo vehiculo = new Vehiculo();
                    vehiculo.setMatricula(rs.getString("Matricula"));
                    vehiculo.setMarca(rs.getString("Marca"));
                    vehiculo.setModelo(rs.getString("Modelo"));
                    vehiculo.setTipo(rs.getString("Tipo"));
                    vehiculo.setAnio(rs.getInt("Anio"));
                    vehiculo.setFkGaraje(rs.getInt("FK_Garaje"));
                    return vehiculo;
                }
            }
        }
        return null;
    }

    public void actualizar(Vehiculo vehiculo) throws SQLException {
        String sql = "UPDATE Vehiculos SET Marca = ?, Modelo = ?, Tipo = ?, Anio = ?, FK_Garaje = ? WHERE Matricula = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehiculo.getMarca());
            ps.setString(2, vehiculo.getModelo());
            ps.setString(3, vehiculo.getTipo());
            ps.setInt(4, vehiculo.getAnio());
            ps.setInt(5, vehiculo.getFkGaraje());
            ps.setString(6, vehiculo.getMatricula());
            ps.executeUpdate();
        }
    }

    public void eliminar(String matricula) throws SQLException {
        String sql = "DELETE FROM Vehiculos WHERE Matricula = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricula);
            ps.executeUpdate();
        }
    }
}