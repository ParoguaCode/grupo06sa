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

    public static final String[] HEADERS = {"ID", "CLIENTE", "USUARIO", "MOTOR_ID", "ESTADO", "FECHAINICIO", "FECHAFIN", "TOTAL", "DESCRIPCION"};

    private final SqlConnection connection;

    public DOrdenTrabajo() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int clienteId, int usuarioId, int motorId, String descripcion)
            throws SQLException, ParseException {

        String query = "INSERT INTO orden_trabajos (fechainicio, descripcion, total, estado, cliente_id, usuario_id, motor_id, created_at, updated_at) VALUES (CURRENT_DATE, ?, 0, 'pendiente', ?, ?, ?, NOW(), NOW())";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setString(1, descripcion);
            ps.setInt(2, clienteId);
            ps.setInt(3, usuarioId);
            ps.setInt(4, motorId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se insertó ninguna fila en orden_trabajos");
            }

            System.out.println("✔ Orden de trabajo registrada correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajo.class.getName()).log(Level.SEVERE, "Error al guardar orden", ex);
            throw ex;
        }
    }

    private void validarTransicionEstado(String estadoActual, String nuevoEstado) throws SQLException {
        if (estadoActual.equals(nuevoEstado)) {
            return; // Mismo estado, no hay cambio
        }

        boolean transicionValida = switch (estadoActual) {
            case "pendiente" -> nuevoEstado.equals("aprobado") || nuevoEstado.equals("proceso") || nuevoEstado.equals("terminado");
            case "aprobado" -> nuevoEstado.equals("proceso") || nuevoEstado.equals("terminado");
            case "proceso" -> nuevoEstado.equals("terminado");
            case "terminado" -> false;
            default -> false;
        };

        if (!transicionValida) {
            throw new SQLException("Transición de estado no válida: " + estadoActual + " -> " + nuevoEstado);
        }
    }

    public void modificar(int id, int clienteId, int usuarioId, int motorId, String nuevoEstado, String descripcion)
            throws SQLException {
        
        String estadoActual;
        String queryEstado = "SELECT estado FROM orden_trabajos WHERE id = ?";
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
            UPDATE orden_trabajos 
            SET cliente_id = ?, 
                usuario_id = ?, 
                motor_id = ?,
                estado = ?,
                fechafin = CASE 
                    WHEN ? = 'terminado' THEN CURRENT_DATE 
                    ELSE fechafin 
                END,
                descripcion = ?,
                updated_at = NOW()
            WHERE id = ?""";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, clienteId);
            ps.setInt(2, usuarioId);
            ps.setInt(3, motorId);
            ps.setString(4, nuevoEstado);
            ps.setString(5, nuevoEstado);
            ps.setString(6, descripcion);
            ps.setInt(7, id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se modificó ninguna fila en orden_trabajos");
            }

            System.out.println("✔ Orden de trabajo modificada correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajo.class.getName()).log(Level.SEVERE, "Error al modificar orden", ex);
            throw ex;
        }
    }

    // ELIMINAR
    public void eliminar(int id) throws SQLException {
        String query = "DELETE FROM orden_trabajos WHERE id=?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se eliminó ninguna fila en orden_trabajos");
            }

            System.out.println("✔ Orden de trabajo eliminada correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DOrdenTrabajo.class.getName()).log(Level.SEVERE, "Error al eliminar orden", ex);
            throw ex;
        }
    }

    public List<String[]> listar() {
        List<String[]> ordenes = new ArrayList<>();
        String query = """
            SELECT 
                ot.id,
                c.nombre AS cliente,
                u.name AS usuario,
                m.id AS motor_id,
                ot.estado,
                TO_CHAR(ot.fechainicio, 'YYYY-MM-DD') AS fechainicio,
                CASE
                    WHEN ot.fechafin IS NOT NULL THEN TO_CHAR(ot.fechafin, 'YYYY-MM-DD')
                    WHEN ot.estado = 'terminado' THEN TO_CHAR(CURRENT_DATE, 'YYYY-MM-DD')
                    ELSE 'en proceso'
                END AS fechafin,
                COALESCE(ot.total, 0) AS total,
                ot.descripcion
            FROM orden_trabajos ot
            JOIN clientes c ON ot.cliente_id = c.id
            JOIN users u ON ot.usuario_id = u.id
            JOIN motores m ON ot.motor_id = m.id
            ORDER BY ot.id ASC
        """;

        try (PreparedStatement ps = connection.connect().prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ordenes.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("cliente"),
                        rs.getString("usuario"),
                        String.valueOf(rs.getInt("motor_id")),
                        rs.getString("estado"),
                        rs.getString("fechainicio"),
                        rs.getString("fechafin"),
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
            SELECT 
                ot.id,
                c.nombre AS cliente,
                u.name AS usuario,
                m.id AS motor_id,
                ot.estado,
                TO_CHAR(ot.fechainicio, 'YYYY-MM-DD') AS fechainicio,
                CASE
                    WHEN ot.fechafin IS NOT NULL THEN TO_CHAR(ot.fechafin, 'YYYY-MM-DD')
                    WHEN ot.estado = 'terminado' THEN TO_CHAR(CURRENT_DATE, 'YYYY-MM-DD')
                    ELSE 'en proceso'
                END AS fechafin,
                COALESCE(ot.total, 0) AS total,
                ot.descripcion
            FROM orden_trabajos ot
            JOIN clientes c ON ot.cliente_id = c.id
            JOIN users u ON ot.usuario_id = u.id
            JOIN motores m ON ot.motor_id = m.id
            WHERE ot.id = ?
        """;

        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                orden = new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("cliente"),
                        rs.getString("usuario"),
                        String.valueOf(rs.getInt("motor_id")),
                        rs.getString("estado"),
                        rs.getString("fechainicio"),
                        rs.getString("fechafin"),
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

        String registrar = " ordentrabajo agregar [cliente_id; usuario_id; motor_id; descripcion]";
        String editar = " ordentrabajo modificar [orden_id; cliente_id; usuario_id; motor_id; estado; descripcion]";
        String eliminar = " ordentrabajo eliminar [orden_id]";
        String ver = " ordentrabajo ver [orden_id]";
        String mostrar = " ordentrabajo mostrar";
        String ayuda = " ordentrabajo ayuda";
        
        String estados = """
            Estados válidos:
            - pendiente
            - aprobado
            - proceso
            - terminado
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
                    WHEN 'aprobado' THEN 'Aprobadas'
                    WHEN 'proceso' THEN 'En proceso'
                    WHEN 'terminado' THEN 'Terminadas'
                    ELSE estado
                END AS estado_desc,
                COUNT(*) AS cantidad,
                ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM orden_trabajos), 2) AS porcentaje
            FROM orden_trabajos
            GROUP BY estado
            ORDER BY 
                CASE estado
                    WHEN 'pendiente' THEN 1
                    WHEN 'aprobado' THEN 2
                    WHEN 'proceso' THEN 3
                    WHEN 'terminado' THEN 4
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
        String query = "SELECT u.name, SUM(ot.total) AS total_generado FROM orden_trabajos ot JOIN users u ON ot.usuario_id = u.id WHERE ot.estado = 'terminado' GROUP BY u.name ORDER BY total_generado DESC";
        try (Connection conn = connection.connect(); PreparedStatement ps = conn.prepareStatement(query); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                datos.add(new String[]{rs.getString("name"), rs.getString("total_generado")});
            }
        }
        return datos;
    }

    public List<String[]> listarGraficaIngresosPorMes() throws SQLException {
        List<String[]> datos = new ArrayList<>();
        String query = """
            SELECT 
                TO_CHAR(date_trunc('month', COALESCE(fechafin::timestamp, updated_at, fechainicio::timestamp)), 'YYYY-MM') AS mes,
                SUM(COALESCE(total, 0)) AS total_mes
            FROM orden_trabajos
            WHERE LOWER(TRIM(estado)) = 'terminado'
            GROUP BY date_trunc('month', COALESCE(fechafin::timestamp, updated_at, fechainicio::timestamp))
            ORDER BY date_trunc('month', COALESCE(fechafin::timestamp, updated_at, fechainicio::timestamp))
        """;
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
            UPDATE orden_trabajos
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
