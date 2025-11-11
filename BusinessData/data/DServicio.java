package data;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DServicio {

    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS = {"id", "orden_trabajo_id", "motor_id", "nombre", "descripcion", "precio"};

    private final SqlConnection connection;

    public DServicio() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    // GUARDAR
    public void guardar(int ordenTrabajoId, int motorId, String nombre, String descripcion, double precio) throws SQLException {
        String query = "INSERT INTO servicio (orden_trabajo_id, motor_id, nombre, descripcion, precio) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, ordenTrabajoId);
            ps.setInt(2, motorId);
            ps.setString(3, nombre);
            ps.setString(4, descripcion);
            ps.setDouble(5, precio);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se insertó ninguna fila en servicio");
            }

            System.out.println("✔ Servicio registrado correctamente");

            // Actualizar total de la orden
            DOrdenTrabajo dOrden = new DOrdenTrabajo();
            dOrden.actualizarTotal(ordenTrabajoId);

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al guardar servicio", ex);
            throw ex;
        }
    }

    //  MODIFICAR
    public void modificar(int id, String nombre, String descripcion, double precio) throws SQLException {
        int ordenId = getOrdenIdByServicio(id);

        String query = "UPDATE servicio SET nombre=?, descripcion=?, precio=? WHERE id=?";
        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setDouble(3, precio);
            ps.setInt(4, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se modificó ninguna fila en servicio");
            }

            System.out.println("✔ Servicio modificado correctamente");

            // Recalcular total
            if (ordenId > 0) {
                DOrdenTrabajo dOrden = new DOrdenTrabajo();
                dOrden.actualizarTotal(ordenId);
            }

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al modificar servicio", ex);
            throw ex;
        }
    }

    // ELIMINAR
    public void eliminar(int id) throws SQLException {
        int ordenId = getOrdenIdByServicio(id);

        String query = "DELETE FROM servicio WHERE id=?";
        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se eliminó ninguna fila en servicio");
            }

            System.out.println("✔ Servicio eliminado correctamente");

            // Recalcular total
            if (ordenId > 0) {
                DOrdenTrabajo dOrden = new DOrdenTrabajo();
                dOrden.actualizarTotal(ordenId);
            }

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al eliminar servicio", ex);
            throw ex;
        }
    }

    // LISTAR (todos los servicios con orden y motor)
    public List<String[]> listar() {
        List<String[]> servicios = new ArrayList<>();
        String query = """
            SELECT s.id, ot.id AS orden_id, m.numero_serie AS motor, s.nombre, s.descripcion, s.costo AS precio
            FROM Servicio s
            JOIN OrdenTrabajo ot ON s.orden_trabajo_id = ot.id
            JOIN Motor m ON s.motor_id = m.id
            ORDER BY s.id DESC
        """;

        try (Connection conn = connection.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                servicios.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        String.valueOf(rs.getInt("orden_id")),
                        rs.getString("motor"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        String.valueOf(rs.getDouble("precio"))
                });
            }

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al listar servicios", ex);
        }

        return servicios;
    }

    // LISTAR POR ORDEN
    public List<String[]> listarPorOrden(int ordenId) {
        List<String[]> servicios = new ArrayList<>();
        String query = """
            SELECT id, nombre, descripcion, precio
            FROM servicio
            WHERE orden_trabajo_id = ?
            ORDER BY id
        """;

        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, ordenId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                servicios.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        String.valueOf(rs.getDouble("precio"))
                });
            }

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al listar servicios por orden", ex);
        }

        return servicios;
    }
    // Método ayuda para servicios
    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();

        String registrar = " servicio agregar [orden_id; descripcion; precio] ";
        String editar = " servicio modificar [servicio_id; orden_id; descripcion; precio]";
        String eliminar = " servicio eliminar [servicio_id]";
        String ver = " servicio ver [servicio_id]";
        String mostrar = " servicio mostrar";
        String ayuda = " servicio ayuda";

        ayudas.add(new String[]{String.valueOf(1), "Registrar SERVICIO", registrar});
        ayudas.add(new String[]{String.valueOf(2), "Editar SERVICIO", editar});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar SERVICIO", eliminar});
        ayudas.add(new String[]{String.valueOf(4), "Ver SERVICIO", ver});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar SERVICIOS", mostrar});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: SERVICIO", ayuda});

        return ayudas;
    }

    // Método listarGrafica para los servicios
    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> datosGrafica = new ArrayList<>();
        java.sql.Connection conn = null;
        PreparedStatement ps = null;
        ResultSet set = null;

        try {
            String query = """
            SELECT
                tipo,
                COUNT(id) AS cantidad_servicios
            FROM servicio
            GROUP BY tipo
            ORDER BY cantidad_servicios DESC;
        """;

            conn = connection.connect();
            ps = conn.prepareStatement(query);
            set = ps.executeQuery();

            while (set.next()) {
                String tipoServicio = set.getString("tipo");
                String cantidad = set.getString("cantidad_servicios");
                datosGrafica.add(new String[] {tipoServicio, cantidad});
            }

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error en listarGrafica", ex);
        } finally {
            try {
                if (set != null) set.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al cerrar recursos", ex);
            }
        }
        return datosGrafica;
    }



    //  VER UN SERVICIO
    public String[] ver(int id) {
        String[] servicio = null;
        String query = "SELECT * FROM servicio WHERE id=?";

        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                servicio = new String[]{
                        String.valueOf(rs.getInt("id")),
                        String.valueOf(rs.getInt("orden_trabajo_id")),
                        String.valueOf(rs.getInt("motor_id")),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        String.valueOf(rs.getDouble("precio"))
                };
            }

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al ver servicio", ex);
        }

        return servicio;
    }

    // Obtener ID de la orden según el servicio
    private int getOrdenIdByServicio(int servicioId) throws SQLException {
        String query = "SELECT orden_trabajo_id FROM servicio WHERE id=?";
        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, servicioId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("orden_trabajo_id");
            }
        }
        return -1;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}
