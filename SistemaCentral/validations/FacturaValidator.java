package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class FacturaValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public FacturaValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    private boolean pagoExisteEnBD(int pagoId) {
        String q = "SELECT COUNT(*) FROM pagos WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(q)) {
            ps.setInt(1, pagoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean facturaExisteParaPago(int pagoId) {
        String q = "SELECT COUNT(*) FROM facturas WHERE pago_id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = connection.connect().prepareStatement(q)) {
            ps.setInt(1, pagoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean validarEstado(String estado) {
        return estado != null && (estado.equalsIgnoreCase("Emitida") || estado.equalsIgnoreCase("Anulada"));
    }

    public static boolean validarNumeroFactura(String numero) {
        return numero != null && !numero.trim().isEmpty() && numero.length() <= 20;
    }

    public static boolean validarMonto(String montoStr) {
        try { return Double.parseDouble(montoStr) >= 0; } catch (NumberFormatException e) { return false; }
    }

    public static boolean validarDescripcion(String desc) {
        return desc == null || desc.length() <= 255;
    }

    public static boolean validarAutorizacion(String nro) {
        return nro == null || nro.length() <= 50;
    }

    public void validarParametrosAgregar(List<String> p) {
        if (p.size() != 4) {
            throw new IllegalArgumentException("Se requieren 4 parámetros: [pago_id; numero_factura; nro_autorizacion; descripcion]");
        }
        int pagoId;
        try { pagoId = Integer.parseInt(p.get(0)); } catch (NumberFormatException e) { throw new IllegalArgumentException("pago_id debe ser entero"); }
        if (!pagoExisteEnBD(pagoId)) throw new IllegalArgumentException("El pago especificado no existe");
        if (facturaExisteParaPago(pagoId)) throw new IllegalArgumentException("Ya se emitió factura de este pago");
        if (!validarNumeroFactura(p.get(1))) throw new IllegalArgumentException("numero_factura inválido (no vacío, <=20)");
        if (!validarAutorizacion(p.get(2))) throw new IllegalArgumentException("nro_autorizacion demasiado largo (<=50)");
        if (!validarDescripcion(p.get(3))) throw new IllegalArgumentException("descripcion demasiado larga (<=255)");
    }

    public void validarParametrosModificar(List<String> p) {
        if (p.size() != 1) {
            throw new IllegalArgumentException("Se requiere 1 parámetro: [estado]");
        }
        if (!validarEstado(p.get(0))) {
            throw new IllegalArgumentException("estado inválido (Emitida, Anulada)");
        }
    }
}
