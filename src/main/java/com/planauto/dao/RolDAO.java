package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Rol;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RolDAO {

    public void insertar(Rol rol) throws SQLException {
        String sql = "INSERT INTO Rol (ID_usuario, ID_garaje, Rol) VALUES (?, ?, ?)";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rol.getIdUsuario());
            ps.setInt(2, rol.getIdGaraje());
            ps.setString(3, rol.getRol());
            ps.executeUpdate();
        }
    }

    public List<Rol> listarTodos() throws SQLException {
        List<Rol> lista = new ArrayList<>();
        String sql = "SELECT * FROM Rol";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Rol rol = new Rol();
                rol.setIdUsuario(rs.getInt("ID_usuario"));
                rol.setIdGaraje(rs.getInt("ID_garaje"));
                rol.setRol(rs.getString("Rol"));
                lista.add(rol);
            }
        }
        return lista;
    }

    public Rol obtenerPorId(int idUsuario, int idGaraje) throws SQLException {
        String sql = "SELECT * FROM Rol WHERE ID_usuario = ? AND ID_garaje = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idGaraje);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Rol rol = new Rol();
                    rol.setIdUsuario(rs.getInt("ID_usuario"));
                    rol.setIdGaraje(rs.getInt("ID_garaje"));
                    rol.setRol(rs.getString("Rol"));
                    return rol;
                }
            }
        }
        return null;
    }

    public void actualizar(Rol rol) throws SQLException {
        String sql = "UPDATE Rol SET Rol = ? WHERE ID_usuario = ? AND ID_garaje = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rol.getRol());
            ps.setInt(2, rol.getIdUsuario());
            ps.setInt(3, rol.getIdGaraje());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idUsuario, int idGaraje) throws SQLException {
        String sql = "DELETE FROM Rol WHERE ID_usuario = ? AND ID_garaje = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idGaraje);
            ps.executeUpdate();
        }
    }
}