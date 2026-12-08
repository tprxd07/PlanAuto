package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Taller;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TallerDAO {
    private static final String SQL_INSERT = "INSERT INTO Taller (Nombre, Ubicacion) VALUES (?, ?)";
    private static final String SQL_GET_ALL = "SELECT * FROM Taller";
    private static final String SQL_GET_BY_ID = "SELECT * FROM Taller WHERE ID_taller = ?";
    private static final String SQL_UPDATE = "UPDATE Taller SET Nombre = ?, Ubicacion = ? WHERE ID_taller = ?";
    private static final String SQL_DELETE = "DELETE FROM Taller WHERE ID_taller = ?";

    public void insertar(Taller taller) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, taller.getNombre());
            ps.setString(2, taller.getUbicacion());
            ps.executeUpdate();
        }
    }

    public List<Taller> listarTodos() throws SQLException {
        List<Taller> lista = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return lista;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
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
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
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
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, taller.getNombre());
            ps.setString(2, taller.getUbicacion());
            ps.setInt(3, taller.getIdTaller());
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