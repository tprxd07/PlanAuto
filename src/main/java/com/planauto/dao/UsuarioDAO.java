package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Usuario;
import com.planauto.utils.PasswordUtils;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public void insertar(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO Usuario (Nombre, Correo_electronico, Contrasena) VALUES (?, ?, ?)";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreoElectronico());
            ps.setString(3, PasswordUtils.hashPassword(usuario.getContrasena()));
            ps.executeUpdate();
        }
    }

    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM Usuario";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setIdUsuario(rs.getInt("ID_usuario"));
                usuario.setNombre(rs.getString("Nombre"));
                usuario.setCorreoElectronico(rs.getString("Correo_electronico"));
                usuario.setContrasena(rs.getString("Contrasena"));
                lista.add(usuario);
            }
        }
        return lista;
    }

    public Usuario obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Usuario WHERE ID_usuario = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(rs.getInt("ID_usuario"));
                    usuario.setNombre(rs.getString("Nombre"));
                    usuario.setCorreoElectronico(rs.getString("Correo_electronico"));
                    usuario.setContrasena(rs.getString("Contrasena"));
                    return usuario;
                }
            }
        }
        return null;
    }

    public void actualizar(Usuario usuario) throws SQLException {
        String sql = "UPDATE Usuario SET Nombre = ?, Correo_electronico = ? WHERE ID_usuario = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreoElectronico());
            ps.setInt(3, usuario.getIdUsuario());
            ps.executeUpdate();
        }
    }

    public void actualizarContrasena(int id, String nuevaContrasena) throws SQLException {
        String sql = "UPDATE Usuario SET Contrasena = ? WHERE ID_usuario = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtils.hashPassword(nuevaContrasena));
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Usuario WHERE ID_usuario = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}