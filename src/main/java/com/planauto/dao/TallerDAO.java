package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Taller;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TallerDAO {

    public void insertar(Taller taller) throws SQLException {
        String sql = "INSERT INTO Taller (Nombre, Ubicacion) VALUES (?, ?)";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, taller.getNombre());
            ps.setString(2, taller.getUbicacion());
            ps.executeUpdate();
        }
    }

    public List<Taller> listarTodos() throws SQLException {
        List<Taller> lista = new ArrayList<>();
        String sql = "SELECT * FROM Taller";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Taller taller = new Taller();
                taller.setIdTaller(rs.getInt("ID_taller"));
                taller.setNombre(rs.getString("Nombre"));
                taller.setUbicacion(rs.getString("Ubicacion"));
                lista.add(taller);
            }
        }
        return lista;
    }

    public Taller obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Taller WHERE ID_taller = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Taller taller = new Taller();
                    taller.setIdTaller(rs.getInt("ID_taller"));
                    taller.setNombre(rs.getString("Nombre"));
                    taller.setUbicacion(rs.getString("Ubicacion"));
                    return taller;
                }
            }
        }
        return null;
    }

    public void actualizar(Taller taller) throws SQLException {
        String sql = "UPDATE Taller SET Nombre = ?, Ubicacion = ? WHERE ID_taller = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, taller.getNombre());
            ps.setString(2, taller.getUbicacion());
            ps.setInt(3, taller.getIdTaller());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Taller WHERE ID_taller = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}