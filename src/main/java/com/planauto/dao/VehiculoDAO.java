package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Vehiculo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {
    private static final String SQL_INSERT = "INSERT INTO Vehiculos (Matricula, Marca, Modelo, Tipo, Anio, FK_Garaje) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_GET_ALL = "SELECT * FROM Vehiculos";
    private static final String SQL_GET_BY_ID = "SELECT * FROM Vehiculos WHERE Matricula = ?";
    private static final String SQL_UPDATE = "UPDATE Vehiculos SET Marca = ?, Modelo = ?, Tipo = ?, Anio = ?, FK_Garaje = ? WHERE Matricula = ?";
    private static final String SQL_DELETE = "DELETE FROM Vehiculos WHERE Matricula = ?";

    public void insertar(Vehiculo vehiculo) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, vehiculo.getMatricula());
            ps.setString(2, vehiculo.getMarca());
            ps.setString(3, vehiculo.getModelo());
            ps.setString(4, vehiculo.getTipo());
            ps.setInt(5, vehiculo.getAnio());
            ps.setInt(6, vehiculo.getFkGaraje());
            ps.executeUpdate();
        }
    }

    public List<Vehiculo> listarTodos() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return lista;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vehiculo vehiculo = new Vehiculo();
                vehiculo.setMatricula(rs.getString("Matricula"));
                vehiculo.setMarca(rs.getString("Marca"));
                vehiculo.setModelo(rs.getString("Modelo"));
                vehiculo.setTipo(rs.getString("Tipo"));
                vehiculo.setAnio(rs.getInt("Anio"));
                vehiculo.setFkGaraje(rs.getInt("FK_Garaje"));
                lista.add(vehiculo);
            }
        }
        return lista;
    }

    public Vehiculo obtenerPorId(String matricula) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setString(1, matricula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Vehiculo vehiculo = new Vehiculo();
                    vehiculo.setMatricula(rs.getString("Matricula"));
                    vehiculo.setMarca(rs.getString("Marca"));
                    vehiculo.setModelo(rs.getString("Modelo"));
                    vehiculo.setTipo(rs.getString("Tipo"));
                    vehiculo.setAnio(rs.getInt("Anio"));
                    vehiculo.setFkGaraje(rs.getInt("FK_Garaje"));
                    return vehiculo;
                }
            }
        }
        return null;
    }

    public void actualizar(Vehiculo vehiculo) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, vehiculo.getMarca());
            ps.setString(2, vehiculo.getModelo());
            ps.setString(3, vehiculo.getTipo());
            ps.setInt(4, vehiculo.getAnio());
            ps.setInt(5, vehiculo.getFkGaraje());
            ps.setString(6, vehiculo.getMatricula());
            ps.executeUpdate();
        }
    }

    public void eliminar(String matricula) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setString(1, matricula);
            ps.executeUpdate();
        }
    }
}