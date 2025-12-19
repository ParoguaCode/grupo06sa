package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class PlanPagoValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public PlanPagoValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    private boolean ordenTrabajoExiste(int id) {
        String q = "SELECT COUNT(*) FROM orden_trabajos WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(q)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }
    
    private boolean existePlanParaOrden(int ordenId) {
        String q = "SELECT COUNT(*) FROM plan_pagos WHERE orden_trabajo_id = ? AND deleted_at IS NULL";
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
        if (fecha == null || fecha.isBlank()) return true;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        try { sdf.parse(fecha); return true; } catch (ParseException e) { return false; }
    }

    public static boolean validarMonto(String montoStr) {
        try { return Double.parseDouble(montoStr) >= 0; } catch (NumberFormatException e) { return false; }
    }

    public static boolean validarNumeroCuotas(String nStr) {
        try { return Integer.parseInt(nStr) > 0; } catch (NumberFormatException e) { return false; }
    }

    public static boolean validarEstado(String estado) {
        return estado != null && (
                estado.equalsIgnoreCase("Activo") ||
                estado.equalsIgnoreCase("Completado") ||
                estado.equalsIgnoreCase("Incumplido")
        );
    }

    public static boolean validarObservacion(String obs) {
        return obs != null && obs.length() <= 255;
    }

    public void validarParametrosAgregar(List<String> p) {
        if (p.size() != 6) throw new IllegalArgumentException("Se requieren 6 parámetros: [orden_trabajo_id; monto_total; numero_cuotas; monto_por_cuota; estado; observacion]");
        int otId;
        try { otId = Integer.parseInt(p.get(0)); } catch (NumberFormatException e) { throw new IllegalArgumentException("orden_trabajo_id debe ser entero"); }
        if (!ordenTrabajoExiste(otId)) throw new IllegalArgumentException("La orden de trabajo no existe");
        if (existePlanParaOrden(otId)) throw new IllegalArgumentException("Ya existe un plan de pago para la orden seleccionada");

        if (!validarMonto(p.get(1))) throw new IllegalArgumentException("monto_total no válido");
        if (!validarNumeroCuotas(p.get(2))) throw new IllegalArgumentException("numero_cuotas debe ser entero > 0");
        if (!validarMonto(p.get(3))) throw new IllegalArgumentException("monto_por_cuota no válido");
        if (!validarEstado(p.get(4))) throw new IllegalArgumentException("estado inválido (Activo, Completado, Incumplido)");
        if (!validarObservacion(p.get(5))) throw new IllegalArgumentException("observacion demasiado larga (<=255)");
    }

    public void validarParametrosModificar(List<String> p) {
        if (p.size() != 2) throw new IllegalArgumentException("Se requieren 2 parámetros: [estado; observacion]");
        if (!validarEstado(p.get(0))) throw new IllegalArgumentException("estado inválido (Activo, Completado, Incumplido)");
        if (!validarObservacion(p.get(1))) throw new IllegalArgumentException("observacion demasiado larga (<=255)");
    }
}
