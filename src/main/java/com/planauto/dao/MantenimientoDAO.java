package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Mantenimiento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MantenimientoDAO {
    private static final String SQL_INSERT = "INSERT INTO Mantenimiento (FK_taller, FK_vehiculo, Fecha, Tipo, Coste) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_GET_ALL = "SELECT * FROM Mantenimiento";
    private static final String SQL_GET_BY_ID = "SELECT * FROM Mantenimiento WHERE FK_taller = ? AND FK_vehiculo = ? AND Fecha = ?";
    private static final String SQL_UPDATE = "UPDATE Mantenimiento SET Tipo = ?, Coste = ? WHERE FK_taller = ? AND FK_vehiculo = ? AND Fecha = ?";
    private static final String SQL_DELETE = "DELETE FROM Mantenimiento WHERE FK_taller = ? AND FK_vehiculo = ? AND Fecha = ?";

    public void insertar(Mantenimiento mantenimiento) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, mantenimiento.getFkTaller());
            ps.setString(2, mantenimiento.getFkVehiculo());
            ps.setTimestamp(3, mantenimiento.getFecha());
            ps.setString(4, mantenimiento.getTipo());
            ps.setDouble(5, mantenimiento.getCoste());
            ps.executeUpdate();
        }
    }

    public List<Mantenimiento> listarTodos() throws SQLException {
        List<Mantenimiento> lista = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return lista;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mantenimiento mantenimiento = new Mantenimiento();
                mantenimiento.setFkTaller(rs.getInt("FK_taller"));
                mantenimiento.setFkVehiculo(rs.getString("FK_vehiculo"));
                mantenimiento.setFecha(rs.getTimestamp("Fecha"));
                mantenimiento.setTipo(rs.getString("Tipo"));
                mantenimiento.setCoste(rs.getDouble("Coste"));
                lista.add(mantenimiento);
            }
        }
        return lista;
    }

    public Mantenimiento obtenerPorId(int fkTaller, String fkVehiculo, Timestamp fecha) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, fkTaller);
            ps.setString(2, fkVehiculo);
            ps.setTimestamp(3, fecha);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Mantenimiento mantenimiento = new Mantenimiento();
                    mantenimiento.setFkTaller(rs.getInt("FK_taller"));
                    mantenimiento.setFkVehiculo(rs.getString("FK_vehiculo"));
                    mantenimiento.setFecha(rs.getTimestamp("Fecha"));
                    mantenimiento.setTipo(rs.getString("Tipo"));
                    mantenimiento.setCoste(rs.getDouble("Coste"));
                    return mantenimiento;
                }
            }
        }
        return null;
    }

    public void actualizar(Mantenimiento mantenimiento) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, mantenimiento.getTipo());
            ps.setDouble(2, mantenimiento.getCoste());
            ps.setInt(3, mantenimiento.getFkTaller());
            ps.setString(4, mantenimiento.getFkVehiculo());
            ps.setTimestamp(5, mantenimiento.getFecha());
            ps.executeUpdate();
        }
    }

    public void eliminar(int fkTaller, String fkVehiculo, Timestamp fecha) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, fkTaller);
            ps.setString(2, fkVehiculo);
            ps.setTimestamp(3, fecha);
            ps.executeUpdate();
        }
    }
}