package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class ReporteValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public ReporteValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    private boolean ordenExiste(int ordenId) {
        String q = "SELECT COUNT(*) FROM ordentrabajo WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(q)) {
            ps.setInt(1, ordenId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean reporteExisteParaOrden(int ordenId) {
        String q = "SELECT COUNT(*) FROM reporte WHERE orden_trabajo_id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(q)) {
            ps.setInt(1, ordenId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean validarFecha(String fecha) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        try { sdf.parse(fecha); return true; } catch (ParseException e) { return false; }
    }

    public static boolean validarDescripcion(String d) {
        return d != null && !d.trim().isEmpty();
    }

    public static boolean validarEstado(String e) {
        return e != null && (e.equalsIgnoreCase("emitido")
                || e.equalsIgnoreCase("entregado")
                || e.equalsIgnoreCase("cerrado"));
    }

    public static boolean validarObservaciones(String o) {
        return o == null || o.length() <= 255;
    }

    public void validarParametrosAgregar(List<String> p) {
        if (p.size() != 5) throw new IllegalArgumentException("Se requieren 5 parámetros: [orden_trabajo_id; fecha_emision; descripcion; estado; observaciones]");
        int ordenId;
        try { ordenId = Integer.parseInt(p.get(0)); } catch (NumberFormatException e) { throw new IllegalArgumentException("orden_trabajo_id debe ser entero"); }
        if (!ordenExiste(ordenId)) throw new IllegalArgumentException("La orden de trabajo no existe");
        if (reporteExisteParaOrden(ordenId)) throw new IllegalArgumentException("Ya existe un reporte para esa orden de trabajo");
        if (!validarFecha(p.get(1))) throw new IllegalArgumentException("fecha_emision inválida (yyyy-MM-dd)");
        if (!validarDescripcion(p.get(2))) throw new IllegalArgumentException("descripcion no puede estar vacía");
        if (!validarEstado(p.get(3))) throw new IllegalArgumentException("estado inválido (emitido, entregado, cerrado)");
        if (!validarObservaciones(p.get(4))) throw new IllegalArgumentException("observaciones demasiado largas (<=255)");
    }

    public void validarParametrosModificar(List<String> p) {
        if (p.size() != 2) throw new IllegalArgumentException("Se requieren 2 parámetros: [estado; observaciones]");
        if (!validarEstado(p.get(0))) throw new IllegalArgumentException("estado inválido (emitido, entregado, cerrado)");
        if (!validarObservaciones(p.get(1))) throw new IllegalArgumentException("observaciones demasiado largas (<=255)");
    }
}