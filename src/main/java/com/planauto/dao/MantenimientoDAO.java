package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Mantenimiento;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MantenimientoDAO {

    public void insertar(Mantenimiento mantenimiento) throws SQLException {
        String sql = "INSERT INTO Mantenimiento (FK_taller, FK_vehiculo, Fecha, Tipo, Coste) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        String sql = "SELECT * FROM Mantenimiento";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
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
        String sql = "SELECT * FROM Mantenimiento WHERE FK_taller = ? AND FK_vehiculo = ? AND Fecha = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        String sql = "UPDATE Mantenimiento SET Tipo = ?, Coste = ? WHERE FK_taller = ? AND FK_vehiculo = ? AND Fecha = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mantenimiento.getTipo());
            ps.setDouble(2, mantenimiento.getCoste());
            ps.setInt(3, mantenimiento.getFkTaller());
            ps.setString(4, mantenimiento.getFkVehiculo());
            ps.setTimestamp(5, mantenimiento.getFecha());
            ps.executeUpdate();
        }
    }

    public void eliminar(int fkTaller, String fkVehiculo, Timestamp fecha) throws SQLException {
        String sql = "DELETE FROM Mantenimiento WHERE FK_taller = ? AND FK_vehiculo = ? AND Fecha = ?";
        try (Connection conn = MySQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fkTaller);
            ps.setString(2, fkVehiculo);
            ps.setTimestamp(3, fecha);
            ps.executeUpdate();
        }
    }
}