package data;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.*;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DOrdenTrabajo {

    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS = {"id", "cliente_id", "mecanico_id", "estado", "fecha_inicio", "fecha_fin", "total", "descripcion"};

    private final SqlConnection connection;

    public DOrdenTrabajo() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    // GUARDAR
    public void guardar(int clienteId, int mecanicoId, String descripcion)
            throws SQLException, ParseException {

        String query = "INSERT INTO OrdenTrabajo (cliente_id, mecanico_id, estado, descripcion) VALUES (?, ?, 'pendiente', ?)";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, clienteId);
            ps.setInt(2, mecanicoId);
            ps.setString(3, descripcion);            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se insertó ninguna fila en OrdenTrabajo");
            }

            System.out.println("✔ Orden de trabajo registrada correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajo.class.getName()).log(Level.SEVERE, "Error al guardar orden", ex);
            throw ex;
        }
    }

    // Validar transición de estado
    private void validarTransicionEstado(String estadoActual, String nuevoEstado) throws SQLException {
        if (estadoActual.equals(nuevoEstado)) {
            return; // Mismo estado, no hay cambio
        }

        boolean transicionValida = switch (estadoActual) {
            case "pendiente" -> nuevoEstado.equals("en_progreso") || nuevoEstado.equals("cancelado");
            case "en_progreso" -> nuevoEstado.equals("terminado") || nuevoEstado.equals("cancelado");
            case "terminado" -> false; // No se puede cambiar de terminado a otro estado
            case "cancelado" -> false; // No se puede cambiar de cancelado a otro estado
            default -> false;
        };

        if (!transicionValida) {
            throw new SQLException("Transición de estado no válida: " + estadoActual + " -> " + nuevoEstado);
        }
    }

    //  MODIFICAR
    public void modificar(int id, int clienteId, int mecanicoId, String nuevoEstado, String descripcion)
            throws SQLException {
        
        // Primero obtener el estado actual
        String estadoActual;
        String queryEstado = "SELECT estado FROM OrdenTrabajo WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(queryEstado)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("No existe la orden de trabajo con ID: " + id);
                }
                estadoActual = rs.getString("estado");
            }
        }

        // Validar la transición de estado
        validarTransicionEstado(estadoActual, nuevoEstado);

        String query = """
            UPDATE OrdenTrabajo 
            SET cliente_id = ?, 
                mecanico_id = ?, 
                estado = ?,
                fecha_fin = CASE 
                    WHEN ? = 'terminado' THEN CURRENT_DATE 
                    ELSE NULL 
                END,
                descripcion = ?
            WHERE id = ?""";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, clienteId);
            ps.setInt(2, mecanicoId);
            ps.setString(3, nuevoEstado);
            ps.setString(4, nuevoEstado); // Para la condición CASE (solo terminado)
            ps.setString(5, descripcion);
            ps.setInt(6, id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se modificó ninguna fila en OrdenTrabajo");
            }

            System.out.println("✔ Orden de trabajo modificada correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajo.class.getName()).log(Level.SEVERE, "Error al modificar orden", ex);
            throw ex;
        }
    }

    // ELIMINAR
    public void eliminar(int id) throws SQLException {
    String query = "DELETE FROM OrdenTrabajo WHERE id=?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se eliminó ninguna fila en OrdenTrabajo");
            }

            System.out.println("✔ Orden de trabajo eliminada correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajo.class.getName()).log(Level.SEVERE, "Error al eliminar orden", ex);
            throw ex;
        }
    }

    // LISTAR (con total calculado)
    public List<String[]> listar() {
        List<String[]> ordenes = new ArrayList<>();
        String query = """
            SELECT 
                ot.id,
                u1.nombre AS cliente,
                u2.nombre AS mecanico,
                ot.estado,
                ot.fecha_inicio,
                CASE
                    WHEN ot.fecha_fin IS NOT NULL THEN TO_CHAR(ot.fecha_fin, 'DD/MM/YYYY')
                    WHEN ot.estado = 'terminado' THEN TO_CHAR(CURRENT_DATE, 'DD/MM/YYYY')
                    ELSE CASE ot.estado
                        WHEN 'pendiente' THEN 'Pendiente'
                        WHEN 'en_progreso' THEN 'En progreso'
                        WHEN 'cancelado' THEN 'Cancelado'
                        ELSE ot.estado
                    END
                END AS fecha_fin,
                COALESCE(ot.total, 0) AS total,
                ot.descripcion,
                CASE ot.estado
                    WHEN 'pendiente' THEN 'Pendiente de inicio'
                    WHEN 'en_progreso' THEN 'En progreso'
                    WHEN 'terminado' THEN 'Terminado el ' || COALESCE(TO_CHAR(ot.fecha_fin, 'DD/MM/YYYY'), TO_CHAR(CURRENT_DATE, 'DD/MM/YYYY'))
                    WHEN 'cancelado' THEN 'Cancelado'
                    ELSE ot.estado
                END AS estado_desc
            FROM OrdenTrabajo ot
            JOIN Usuarios u1 ON ot.cliente_id = u1.id
            JOIN Usuarios u2 ON ot.mecanico_id = u2.id
            ORDER BY ot.id ASC
        """;

        try (PreparedStatement ps = connection.connect().prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ordenes.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("cliente"),
                        rs.getString("mecanico"),
                        rs.getString("estado"),
                        rs.getString("fecha_inicio"),
                            rs.getString("fecha_fin"),
                        rs.getString("total"),
                        rs.getString("descripcion")
                });
            }

        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajo.class.getName()).log(Level.SEVERE, "Error al listar órdenes", ex);
        }

        return ordenes;
    }

    // VER DETALLE DE UNA ORDEN
    public String[] ver(int id) {
        String[] orden = null;
        String query = """
            SELECT ot.id,
                   u1.nombre AS cliente,
                   u2.nombre AS mecanico,
                   ot.estado,
                   ot.fecha_inicio,
                   CASE
                       WHEN ot.fecha_fin IS NOT NULL THEN TO_CHAR(ot.fecha_fin, 'DD/MM/YYYY')
                       WHEN ot.estado = 'terminado' THEN TO_CHAR(CURRENT_DATE, 'DD/MM/YYYY')
                       ELSE CASE ot.estado
                           WHEN 'pendiente' THEN 'Pendiente'
                           WHEN 'en_progreso' THEN 'En progreso'
                           WHEN 'cancelado' THEN 'Cancelado'
                           ELSE ot.estado
                       END
                   END AS fecha_fin,
                   COALESCE(ot.total, 0) AS total,
                   ot.descripcion
            FROM OrdenTrabajo ot
            JOIN usuarios u1 ON ot.cliente_id = u1.id
            JOIN usuarios u2 ON ot.mecanico_id = u2.id
            WHERE ot.id = ?
        """;

        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                orden = new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("cliente"),
                        rs.getString("mecanico"),
                        rs.getString("estado"),
                        rs.getString("fecha_inicio"),
                        rs.getString("fecha_fin"),
                        rs.getString("total"),
                        rs.getString("descripcion")
                };
            }

        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajo.class.getName()).log(Level.SEVERE, "Error al ver orden", ex);
        }

        return orden;
    }
    // Método ayuda para órdenes de trabajo
    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();

        String registrar = " ordentrabajo agregar [cliente_id; mecanico_id; descripcion]";
        String editar = " ordentrabajo modificar [orden_id; cliente_id; mecanico_id; estado; descripcion]";
        String eliminar = " ordentrabajo eliminar [orden_id]";
        String ver = " ordentrabajo ver [orden_id]";
        String mostrar = " ordentrabajo mostrar";
        String ayuda = " ordentrabajo ayuda";
        
        String estados = """
            Estados válidos:
            - pendiente → en_progreso, cancelado
            - en_progreso → terminado, cancelado
            - terminado (estado final)
            - cancelado (estado final)
            """;

        ayudas.add(new String[]{String.valueOf(1), "Registrar ORDEN DE TRABAJO", registrar});
        ayudas.add(new String[]{String.valueOf(2), "Editar ORDEN DE TRABAJO", editar});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar ORDEN DE TRABAJO", eliminar});
        ayudas.add(new String[]{String.valueOf(4), "Ver ORDEN DE TRABAJO", ver});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar ÓRDENES DE TRABAJO", mostrar});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: ORDEN DE TRABAJO", ayuda});

        return ayudas;
    }

    public List<String[]> listarGrafica() throws SQLException {
        List<String[]> datosGrafica = new ArrayList<>();
        String query = """
            SELECT 
                CASE estado
                    WHEN 'pendiente' THEN 'Pendientes'
                    WHEN 'en_progreso' THEN 'En Progreso'
                    WHEN 'terminado' THEN 'Terminadas'
                    WHEN 'cancelado' THEN 'Canceladas'
                    ELSE estado
                END AS estado_desc,
                COUNT(*) AS cantidad,
                ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM OrdenTrabajo), 2) AS porcentaje
            FROM OrdenTrabajo
            GROUP BY estado
            ORDER BY 
                CASE estado
                    WHEN 'en_progreso' THEN 1
                    WHEN 'pendiente' THEN 2
                    WHEN 'terminado' THEN 3
                    WHEN 'cancelado' THEN 4
                    ELSE 5
                END;
        """;

        try (Connection conn = connection.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String estado = rs.getString("estado_desc");
                int cantidad = rs.getInt("cantidad");
                double porcentaje = rs.getDouble("porcentaje");
                
                datosGrafica.add(new String[]{
                    estado,
                    String.valueOf(cantidad),
                    String.format("%.2f%%", porcentaje)
                });
            }
        }

        return datosGrafica;
    }

    public List<String[]> listarGraficaIngresosPorMecanico() throws SQLException {
        List<String[]> datos = new ArrayList<>();
        String query = "SELECT u.nombre, SUM(ot.total) AS total_generado FROM OrdenTrabajo ot JOIN Usuarios u ON ot.mecanico_id = u.id WHERE ot.estado = 'terminado' GROUP BY u.nombre ORDER BY total_generado DESC";
        try (Connection conn = connection.connect(); PreparedStatement ps = conn.prepareStatement(query); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                datos.add(new String[]{rs.getString("nombre"), rs.getString("total_generado")});
            }
        }
        return datos;
    }

    public List<String[]> listarGraficaIngresosPorMes() throws SQLException {
        List<String[]> datos = new ArrayList<>();
        String query = "SELECT TO_CHAR(fecha_inicio, 'YYYY-MM') AS mes, SUM(total) AS total_mes FROM OrdenTrabajo WHERE estado = 'terminado' GROUP BY TO_CHAR(fecha_inicio, 'YYYY-MM') ORDER BY mes";
        try (Connection conn = connection.connect(); PreparedStatement ps = conn.prepareStatement(query); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                datos.add(new String[]{rs.getString("mes"), rs.getString("total_mes")});
            }
        }
        return datos;
    }

    // 💰 ACTUALIZAR TOTAL (según servicios asociados)
    public void actualizarTotal(int ordenId) throws SQLException {
        String query = """
            UPDATE orden_trabajo
            SET total = (
                SELECT COALESCE(SUM(precio * cantidad), 0)
                FROM servicio
                WHERE orden_trabajo_id = ?
            )
            WHERE id = ?
        """;

        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, ordenId);
            ps.setInt(2, ordenId);
            ps.executeUpdate();

            System.out.println("✔ Total de la orden actualizado correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajo.class.getName()).log(Level.SEVERE, "Error al actualizar total de orden", ex);
            throw ex;
        }
    }

    public void desconectar() {
        connection.closeConnection();
    }
}
