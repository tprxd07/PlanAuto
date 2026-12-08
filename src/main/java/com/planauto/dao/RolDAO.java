package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Rol;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RolDAO {
    private static final String SQL_INSERT = "INSERT INTO Rol (ID_usuario, ID_garaje, Rol) VALUES (?, ?, ?)";
    private static final String SQL_GET_ALL = "SELECT * FROM Rol";
    private static final String SQL_GET_BY_ID = "SELECT * FROM Rol WHERE ID_usuario = ? AND ID_garaje = ?";
    private static final String SQL_UPDATE = "UPDATE Rol SET Rol = ? WHERE ID_usuario = ? AND ID_garaje = ?";
    private static final String SQL_DELETE = "DELETE FROM Rol WHERE ID_usuario = ? AND ID_garaje = ?";

    public void insertar(Rol rol) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, rol.getIdUsuario());
            ps.setInt(2, rol.getIdGaraje());
            ps.setString(3, rol.getRol());
            ps.executeUpdate();
        }
    }

    public List<Rol> listarTodos() throws SQLException {
        List<Rol> lista = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return lista;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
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
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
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
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, rol.getRol());
            ps.setInt(2, rol.getIdUsuario());
            ps.setInt(3, rol.getIdGaraje());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idUsuario, int idGaraje) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idGaraje);
            ps.executeUpdate();
        }
    }
}