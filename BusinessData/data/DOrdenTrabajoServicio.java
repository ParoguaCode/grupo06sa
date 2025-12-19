package data;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DOrdenTrabajoServicio {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS = {"id", "orden_trabajo_id", "servicio", "cantidad", "precio", "subtotal"};

    private final SqlConnection connection;

    public DOrdenTrabajoServicio() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int ordenTrabajoId, int servicioId, int cantidad, double precio) throws SQLException {
        double subtotal = cantidad * precio;
        String insert = "INSERT INTO orden_trabajo_servicios (orden_trabajo_id, servicio_id, cantidad, precio, subtotal, created_at, updated_at) VALUES (?, ?, ?, ?, ?, NOW(), NOW())";
        try (Connection conn = connection.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setInt(1, ordenTrabajoId);
                ps.setInt(2, servicioId);
                ps.setInt(3, cantidad);
                ps.setDouble(4, precio);
                ps.setDouble(5, subtotal);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No se insertó ninguna fila en orden_trabajo_servicios");
                }
            }
            String updateTotal = "UPDATE orden_trabajos SET total = COALESCE(total, 0) + ? WHERE id = ?";
            try (PreparedStatement ps2 = conn.prepareStatement(updateTotal)) {
                ps2.setDouble(1, subtotal);
                ps2.setInt(2, ordenTrabajoId);
                ps2.executeUpdate();
            }
            conn.commit();
        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajoServicio.class.getName()).log(Level.SEVERE, "Error al guardar ots", ex);
            throw ex;
        }
    }

    public void modificar(int id, int ordenTrabajoId, int servicioId, int cantidad, double precio) throws SQLException {
        double oldSubtotal = 0;
        int oldOrdenId = 0;
        String getOld = "SELECT orden_trabajo_id, subtotal FROM orden_trabajo_servicios WHERE id = ?";
        try (Connection conn = connection.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(getOld)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("No existe el registro OTS con id: " + id);
                    oldOrdenId = rs.getInt("orden_trabajo_id");
                    oldSubtotal = rs.getDouble("subtotal");
                }
            }
            double newSubtotal = cantidad * precio;
            String updateRow = "UPDATE orden_trabajo_servicios SET orden_trabajo_id=?, servicio_id=?, cantidad=?, precio=?, subtotal=?, updated_at=NOW() WHERE id=?";
            try (PreparedStatement psUp = conn.prepareStatement(updateRow)) {
                psUp.setInt(1, ordenTrabajoId);
                psUp.setInt(2, servicioId);
                psUp.setInt(3, cantidad);
                psUp.setDouble(4, precio);
                psUp.setDouble(5, newSubtotal);
                psUp.setInt(6, id);
                if (psUp.executeUpdate() == 0) {
                    throw new SQLException("No se modificó ninguna fila en orden_trabajo_servicios");
                }
            }
            if (oldOrdenId == ordenTrabajoId) {
                String updateTotal = "UPDATE orden_trabajos SET total = COALESCE(total, 0) - ? + ? WHERE id = ?";
                try (PreparedStatement psTot = conn.prepareStatement(updateTotal)) {
                    psTot.setDouble(1, oldSubtotal);
                    psTot.setDouble(2, newSubtotal);
                    psTot.setInt(3, ordenTrabajoId);
                    psTot.executeUpdate();
                }
            } else {
                String updateOld = "UPDATE orden_trabajos SET total = COALESCE(total, 0) - ? WHERE id = ?";
                try (PreparedStatement psOld = conn.prepareStatement(updateOld)) {
                    psOld.setDouble(1, oldSubtotal);
                    psOld.setInt(2, oldOrdenId);
                    psOld.executeUpdate();
                }
                String updateNew = "UPDATE orden_trabajos SET total = COALESCE(total, 0) + ? WHERE id = ?";
                try (PreparedStatement psNew = conn.prepareStatement(updateNew)) {
                    psNew.setDouble(1, newSubtotal);
                    psNew.setInt(2, ordenTrabajoId);
                    psNew.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajoServicio.class.getName()).log(Level.SEVERE, "Error al modificar ots", ex);
            throw ex;
        }
    }

    public void eliminar(int id) throws SQLException {
        double subtotal = 0;
        int ordenId = 0;
        String getRow = "SELECT orden_trabajo_id, subtotal FROM orden_trabajo_servicios WHERE id = ?";
        try (Connection conn = connection.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(getRow)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("No existe el registro OTS con id: " + id);
                    ordenId = rs.getInt("orden_trabajo_id");
                    subtotal = rs.getDouble("subtotal");
                }
            }
            String delete = "DELETE FROM orden_trabajo_servicios WHERE id = ?";
            try (PreparedStatement psDel = conn.prepareStatement(delete)) {
                psDel.setInt(1, id);
                if (psDel.executeUpdate() == 0) {
                    throw new SQLException("No se eliminó ninguna fila en orden_trabajo_servicios");
                }
            }
            String updateTotal = "UPDATE orden_trabajos SET total = COALESCE(total, 0) - ? WHERE id = ?";
            try (PreparedStatement psTot = conn.prepareStatement(updateTotal)) {
                psTot.setDouble(1, subtotal);
                psTot.setInt(2, ordenId);
                psTot.executeUpdate();
            }
            conn.commit();
        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajoServicio.class.getName()).log(Level.SEVERE, "Error al eliminar ots", ex);
            throw ex;
        }
    }

    public List<String[]> listar() {
        List<String[]> filas = new ArrayList<>();
        String query = "SELECT ots.id, ots.orden_trabajo_id, s.nombre AS servicio, ots.cantidad, ots.precio, ots.subtotal FROM orden_trabajo_servicios ots JOIN servicios s ON ots.servicio_id = s.id ORDER BY ots.id ASC";
        try (PreparedStatement ps = connection.connect().prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        String.valueOf(rs.getInt("orden_trabajo_id")),
                        rs.getString("servicio"),
                        String.valueOf(rs.getInt("cantidad")),
                        String.valueOf(rs.getDouble("precio")),
                        String.valueOf(rs.getDouble("subtotal"))
                });
            }
        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajoServicio.class.getName()).log(Level.SEVERE, "Error al listar ots", ex);
        }
        return filas;
    }

    public List<String[]> listarPorOrden(int ordenId) {
        List<String[]> filas = new ArrayList<>();
        String query = "SELECT ots.id, ots.orden_trabajo_id, s.nombre AS servicio, ots.cantidad, ots.precio, ots.subtotal FROM orden_trabajo_servicios ots JOIN servicios s ON ots.servicio_id = s.id WHERE ots.orden_trabajo_id = ? ORDER BY ots.id ASC";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, ordenId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            String.valueOf(rs.getInt("orden_trabajo_id")),
                            rs.getString("servicio"),
                            String.valueOf(rs.getInt("cantidad")),
                            String.valueOf(rs.getDouble("precio")),
                            String.valueOf(rs.getDouble("subtotal"))
                    });
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajoServicio.class.getName()).log(Level.SEVERE, "Error al listar ots por orden", ex);
        }
        return filas;
    }

    public String[] ver(int id) {
        String[] fila = null;
        String query = "SELECT ots.id, ots.orden_trabajo_id, s.nombre AS servicio, ots.cantidad, ots.precio, ots.subtotal FROM orden_trabajo_servicios ots JOIN servicios s ON ots.servicio_id = s.id WHERE ots.id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    fila = new String[]{
                            String.valueOf(rs.getInt("id")),
                            String.valueOf(rs.getInt("orden_trabajo_id")),
                            rs.getString("servicio"),
                            String.valueOf(rs.getInt("cantidad")),
                            String.valueOf(rs.getDouble("precio")),
                            String.valueOf(rs.getDouble("subtotal"))
                    };
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajoServicio.class.getName()).log(Level.SEVERE, "Error al ver ots", ex);
        }
        return fila;
    }

    public List<String[]> ayuda() {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar OTS", " ordentrabajoservicio agregar [orden_trabajo_id; servicio_id; cantidad; precio]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar OTS", " ordentrabajoservicio modificar [id; orden_trabajo_id; servicio_id; cantidad; precio]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar OTS", " ordentrabajoservicio eliminar [id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver OTS", " ordentrabajoservicio ver [id]"});
        ayudas.add(new String[]{String.valueOf(5), "Listar OTS", " ordentrabajoservicio mostrar"});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos OTS", " ordentrabajoservicio ayuda"});
        return ayudas;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}
