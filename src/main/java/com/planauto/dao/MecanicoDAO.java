package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Mecanico;
import com.planauto.utils.PasswordUtils;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MecanicoDAO {

    public void insertar(Mecanico mecanico) throws SQLException {
        String sql = "INSERT INTO Mecanico (Nombre, Correo_electronico, Contrasena, FK_Taller) VALUES (?, ?, ?, ?)";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mecanico.getNombre());
            ps.setString(2, mecanico.getCorreoElectronico());
            ps.setString(3, PasswordUtils.hashPassword(mecanico.getContrasena()));
            ps.setInt(4, mecanico.getFkTaller());
            ps.executeUpdate();
        }
    }

    public List<Mecanico> listarTodos() throws SQLException {
        List<Mecanico> lista = new ArrayList<>();
        String sql = "SELECT * FROM Mecanico";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mecanico mecanico = new Mecanico();
                mecanico.setIdMecanico(rs.getInt("ID_mecanico"));
                mecanico.setNombre(rs.getString("Nombre"));
                mecanico.setCorreoElectronico(rs.getString("Correo_electronico"));
                mecanico.setContrasena(rs.getString("Contrasena"));
                mecanico.setFkTaller(rs.getInt("FK_Taller"));
                lista.add(mecanico);
            }
        }
        return lista;
    }

    public Mecanico obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Mecanico WHERE ID_mecanico = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Mecanico mecanico = new Mecanico();
                    mecanico.setIdMecanico(rs.getInt("ID_mecanico"));
                    mecanico.setNombre(rs.getString("Nombre"));
                    mecanico.setCorreoElectronico(rs.getString("Correo_electronico"));
                    mecanico.setContrasena(rs.getString("Contrasena"));
                    mecanico.setFkTaller(rs.getInt("FK_Taller"));
                    return mecanico;
                }
            }
        }
        return null;
    }

    public void actualizar(Mecanico mecanico) throws SQLException {
        String sql = "UPDATE Mecanico SET Nombre = ?, Correo_electronico = ?, FK_Taller = ? WHERE ID_mecanico = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mecanico.getNombre());
            ps.setString(2, mecanico.getCorreoElectronico());
            ps.setInt(3, mecanico.getFkTaller());
            ps.setInt(4, mecanico.getIdMecanico());
            ps.executeUpdate();
        }
    }

    public void actualizarContrasena(int id, String nuevaContrasena) throws SQLException {
        String sql = "UPDATE Mecanico SET Contrasena = ? WHERE ID_mecanico = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtils.hashPassword(nuevaContrasena));
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Mecanico WHERE ID_mecanico = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}