package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Usuario;
import com.planauto.utils.PasswordUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private static final String SQL_INSERT = "INSERT INTO Usuario (Nombre, Correo_electronico, Contrasena) VALUES (?, ?, ?)";
    private static final String SQL_GET_ALL = "SELECT * FROM Usuario";
    private static final String SQL_GET_BY_ID = "SELECT * FROM Usuario WHERE ID_usuario = ?";
    private static final String SQL_GET_BY_EMAIL_OR_NAME = "SELECT * FROM Usuario WHERE Correo_electronico = ? OR Nombre = ?";
    private static final String SQL_UPDATE = "UPDATE Usuario SET Nombre = ?, Correo_electronico = ? WHERE ID_usuario = ?";
    private static final String SQL_UPDATE_PASSWORD = "UPDATE Usuario SET Contrasena = ? WHERE ID_usuario = ?";
    private static final String SQL_DELETE = "DELETE FROM Usuario WHERE ID_usuario = ?";

    public void insertar(Usuario usuario) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreoElectronico());
            ps.setString(3, PasswordUtils.hashPassword(usuario.getContrasena()));
            ps.executeUpdate();
        }
    }

    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return lista;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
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
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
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

    public Usuario verificarCredenciales(String correoONombre, String contrasenaPlana) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_EMAIL_OR_NAME)) {
            ps.setString(1, correoONombre);
            ps.setString(2, correoONombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashGuardado = rs.getString("Contrasena");
                    String hashIngresado = PasswordUtils.hashPassword(contrasenaPlana);
                    if (hashGuardado != null && (hashGuardado.equals(hashIngresado) || hashGuardado.equals(contrasenaPlana))) {
                        Usuario usuario = new Usuario();
                        usuario.setIdUsuario(rs.getInt("ID_usuario"));
                        usuario.setNombre(rs.getString("Nombre"));
                        usuario.setCorreoElectronico(rs.getString("Correo_electronico"));
                        usuario.setContrasena(hashGuardado);
                        return usuario;
                    }
                }
            }
        }
        return null;
    }

    public void actualizar(Usuario usuario) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreoElectronico());
            ps.setInt(3, usuario.getIdUsuario());
            ps.executeUpdate();
        }
    }

    public void actualizarContrasena(int id, String nuevaContrasena) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PASSWORD)) {
            ps.setString(1, PasswordUtils.hashPassword(nuevaContrasena));
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}