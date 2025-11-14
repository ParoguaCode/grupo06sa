package data;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DIncidencia {

    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS = {"id", "orden_trabajo_id", "fecha", "estado", "descripcion"};

    private final SqlConnection connection;

    public DIncidencia() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    // GUARDAR
    public void guardar(int ordenTrabajoId, String estado, String descripcion) throws SQLException {
    String query = "INSERT INTO Incidencia (descripcion, fecha, estado, orden_trabajo_id) VALUES (?, CURRENT_DATE, ?, ?)";

        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, descripcion);
            ps.setString(2, estado);
            ps.setInt(3, ordenTrabajoId);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se insertó ninguna fila en Incidencia");
            }

            System.out.println("✔ Incidencia registrada correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DIncidencia.class.getName()).log(Level.SEVERE, "Error al guardar incidencia", ex);
            throw ex;
        }
    }

    // MODIFICAR
    public void modificar(int id, String estado, String descripcion) throws SQLException {
        String query = "UPDATE Incidencia SET estado=?, descripcion=? WHERE id=?";

        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, estado);
            ps.setString(2, descripcion);
            ps.setInt(3, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se modificó ninguna fila en Incidencia");
            }

            System.out.println("✔ Incidencia modificada correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DIncidencia.class.getName()).log(Level.SEVERE, "Error al modificar incidencia", ex);
            throw ex;
        }
    }

    // ELIMINAR
    public void eliminar(int id) throws SQLException {
        String query = "DELETE FROM incidencia WHERE id=?";
        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se eliminó ninguna fila en incidencia");
            }

            System.out.println("✔ Incidencia eliminada correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DIncidencia.class.getName()).log(Level.SEVERE, "Error al eliminar incidencia", ex);
            throw ex;
        }
    }

    //LISTAR TODAS
    public List<String[]> listar() {
        List<String[]> incidencias = new ArrayList<>();
        String query = """
            SELECT i.id, i.orden_trabajo_id, i.fecha AS fecha, i.estado AS estado, i.descripcion AS descripcion,
                   u1.nombre AS cliente, u2.nombre AS mecanico
            FROM Incidencia i
            JOIN OrdenTrabajo ot ON i.orden_trabajo_id = ot.id
            JOIN Usuarios u1 ON ot.cliente_id = u1.id
            JOIN Usuarios u2 ON ot.mecanico_id = u2.id
            ORDER BY i.fecha DESC
        """;

        try (Connection conn = connection.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
        incidencias.add(new String[]{
            String.valueOf(rs.getInt("id")),
            String.valueOf(rs.getInt("orden_trabajo_id")),
            rs.getString("fecha"),
            rs.getString("estado"),
            rs.getString("descripcion"),
            rs.getString("cliente"),
            rs.getString("mecanico")
        });
            }

        } catch (SQLException ex) {
            Logger.getLogger(DIncidencia.class.getName()).log(Level.SEVERE, "Error al listar incidencias", ex);
        }

        return incidencias;
    }

    //LISTAR POR ORDEN
    public List<String[]> listarPorOrden(int ordenId) {
        List<String[]> incidencias = new ArrayList<>();
        String query = """
            SELECT id, fecha AS fecha, estado AS estado, descripcion AS descripcion
            FROM Incidencia
            WHERE orden_trabajo_id = ?
            ORDER BY fecha DESC
        """;

        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, ordenId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
        incidencias.add(new String[]{
            String.valueOf(rs.getInt("id")),
            rs.getString("fecha"),
            rs.getString("estado"),
            rs.getString("descripcion")
        });
            }

        } catch (SQLException ex) {
            Logger.getLogger(DIncidencia.class.getName()).log(Level.SEVERE, "Error al listar incidencias por orden", ex);
        }

        return incidencias;
    }

    // VER UNA INCIDENCIA
    public String[] ver(int id) {
        String[] incidencia = null;
    String query = "SELECT id, orden_trabajo_id, fecha AS fecha, estado AS estado, descripcion AS descripcion FROM Incidencia WHERE id=?";

        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
        incidencia = new String[]{
            String.valueOf(rs.getInt("id")),
            String.valueOf(rs.getInt("orden_trabajo_id")),
            rs.getString("fecha"),
            rs.getString("estado"),
            rs.getString("descripcion")
        };
            }

        } catch (SQLException ex) {
            Logger.getLogger(DIncidencia.class.getName()).log(Level.SEVERE, "Error al ver incidencia", ex);
        }

        return incidencia;
    }
    // Método ayuda para incidencias
    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();

    String registrar = " incidencia agregar [orden_id; estado; descripcion]"; // Ajusta según los parámetros
    String editar = " incidencia modificar [incidencia_id; estado; descripcion]";
        String eliminar = " incidencia eliminar [incidencia_id]";
        String ver = " incidencia ver [incidencia_id]";
        String mostrar = " incidencia mostrar";
        String ayuda = " incidencia ayuda";

        ayudas.add(new String[]{String.valueOf(1), "Registrar INCIDENCIA", registrar});
        ayudas.add(new String[]{String.valueOf(2), "Editar INCIDENCIA", editar});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar INCIDENCIA", eliminar});
        ayudas.add(new String[]{String.valueOf(4), "Ver INCIDENCIA", ver});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar INCIDENCIAS", mostrar});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: INCIDENCIA", ayuda});

        return ayudas;
    }


    // Método listarGrafica para las incidencias
    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> datosGrafica = new ArrayList<>();
        java.sql.Connection conn = null;
        PreparedStatement ps = null;
        ResultSet set = null;

        try {
            String query = """
            SELECT
                estado,
                COUNT(id) AS cantidad_incidencias
            FROM Incidencia
            GROUP BY estado
            ORDER BY cantidad_incidencias DESC;
        """;

            conn = connection.connect();
            ps = conn.prepareStatement(query);
            set = ps.executeQuery();

            while (set.next()) {
                String tipoIncidencia = set.getString("tipo");
                String cantidad = set.getString("cantidad_incidencias");
                datosGrafica.add(new String[] {tipoIncidencia, cantidad});
            }

        } catch (SQLException ex) {
            Logger.getLogger(DIncidencia.class.getName()).log(Level.SEVERE, "Error en listarGrafica", ex);
        } finally {
            try {
                if (set != null) set.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                Logger.getLogger(DIncidencia.class.getName()).log(Level.SEVERE, "Error al cerrar recursos", ex);
            }
        }
        return datosGrafica;
    }


    public void desconectar() {
        connection.closeConnection();
    }
}
