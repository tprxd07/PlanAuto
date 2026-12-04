package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Garaje;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GarajeDAO {

    public void insertar(Garaje garaje) throws SQLException {
        String sql = "INSERT INTO Garaje (Nombre) VALUES (?)";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, garaje.getNombre());
            ps.executeUpdate();
        }
    }

    public List<Garaje> listarTodos() throws SQLException {
        List<Garaje> lista = new ArrayList<>();
        String sql = "SELECT * FROM Garaje";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Garaje garaje = new Garaje();
                garaje.setIdGaraje(rs.getInt("ID_garaje"));
                garaje.setNombre(rs.getString("Nombre"));
                lista.add(garaje);
            }
        }
        return lista;
    }

    public Garaje obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Garaje WHERE ID_garaje = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Garaje garaje = new Garaje();
                    garaje.setIdGaraje(rs.getInt("ID_garaje"));
                    garaje.setNombre(rs.getString("Nombre"));
                    return garaje;
                }
            }
        }
        return null;
    }

    public void actualizar(Garaje garaje) throws SQLException {
        String sql = "UPDATE Garaje SET Nombre = ? WHERE ID_garaje = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, garaje.getNombre());
            ps.setInt(2, garaje.getIdGaraje());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Garaje WHERE ID_garaje = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}