package com.planauto.dao;

import com.planauto.conection.MySQLConnection;
import com.planauto.model.Mecanico;
import com.planauto.utils.PasswordUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MecanicoDAO {
    private static final String SQL_INSERT = "INSERT INTO Mecanico (Nombre, Correo_electronico, Contrasena, FK_Taller) VALUES (?, ?, ?, ?)";
    private static final String SQL_GET_ALL = "SELECT * FROM Mecanico";
    private static final String SQL_GET_BY_ID = "SELECT * FROM Mecanico WHERE ID_mecanico = ?";
    private static final String SQL_GET_BY_EMAIL_OR_NAME = "SELECT * FROM Mecanico WHERE Correo_electronico = ? OR Nombre = ?";
    private static final String SQL_UPDATE = "UPDATE Mecanico SET Nombre = ?, Correo_electronico = ?, FK_Taller = ? WHERE ID_mecanico = ?";
    private static final String SQL_UPDATE_PASSWORD = "UPDATE Mecanico SET Contrasena = ? WHERE ID_mecanico = ?";
    private static final String SQL_DELETE = "DELETE FROM Mecanico WHERE ID_mecanico = ?";

    public void insertar(Mecanico mecanico) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, mecanico.getNombre());
            ps.setString(2, mecanico.getCorreoElectronico());
            ps.setString(3, PasswordUtils.hashPassword(mecanico.getContrasena()));
            ps.setInt(4, mecanico.getFkTaller());
            ps.executeUpdate();
        }
    }

    public List<Mecanico> listarTodos() throws SQLException {
        List<Mecanico> lista = new ArrayList<>();
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return lista;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL);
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
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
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

    public Mecanico verificarCredenciales(String correoONombre, String contrasenaPlana) throws SQLException {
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
                        Mecanico mecanico = new Mecanico();
                        mecanico.setIdMecanico(rs.getInt("ID_mecanico"));
                        mecanico.setNombre(rs.getString("Nombre"));
                        mecanico.setCorreoElectronico(rs.getString("Correo_electronico"));
                        mecanico.setContrasena(hashGuardado);
                        mecanico.setFkTaller(rs.getInt("FK_Taller"));
                        return mecanico;
                    }
                }
            }
        }
        return null;
    }

    public void actualizar(Mecanico mecanico) throws SQLException {
        Connection conn = MySQLConnection.getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, mecanico.getNombre());
            ps.setString(2, mecanico.getCorreoElectronico());
            ps.setInt(3, mecanico.getFkTaller());
            ps.setInt(4, mecanico.getIdMecanico());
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