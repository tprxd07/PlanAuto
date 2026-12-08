package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Garaje;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GarajeDAO {
    private static final String SQL_INSERT = "INSERT INTO Garaje (Nombre) VALUES (?)";
    private static final String SQL_GET_ALL = "SELECT * FROM Garaje";
    private static final String SQL_GET_BY_ID = "SELECT * FROM Garaje WHERE ID_garaje = ?";
    private static final String SQL_GET_BY_USUARIO =
            "SELECT g.ID_garaje, g.Nombre " +
                    "FROM Garaje g " +
                    "INNER JOIN Rol r ON g.ID_garaje = r.ID_garaje " +
                    "WHERE r.ID_usuario = ?";
    private static final String SQL_UPDATE = "UPDATE Garaje SET Nombre = ? WHERE ID_garaje = ?";
    private static final String SQL_DELETE = "DELETE FROM Garaje WHERE ID_garaje = ?";

    public void insertar(Garaje garaje) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, garaje.getNombre());
            ps.executeUpdate();
        }
    }

    public List<Garaje> listarTodos() throws SQLException {
        List<Garaje> lista = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return lista;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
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

    public List<Garaje> listarPorUsuario(int idUsuario) throws SQLException {
        List<Garaje> lista = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return lista;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_USUARIO)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Garaje garaje = new Garaje();
                    garaje.setIdGaraje(rs.getInt("ID_garaje"));
                    garaje.setNombre(rs.getString("Nombre"));
                    lista.add(garaje);
                }
            }
        }
        return lista;
    }

    public Garaje obtenerPorId(int id) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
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
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, garaje.getNombre());
            ps.setInt(2, garaje.getIdGaraje());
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