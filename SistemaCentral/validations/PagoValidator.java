package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class PagoValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public PagoValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    // Método para validar el ID de la venta
    public boolean validarPlanPagoId(String planIdStr) {
        try {
            int planId = Integer.parseInt(planIdStr);
            if (planId > 0) {
                return planPagoExisteEnBD(planId);
            }
            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean planPagoExisteEnBD(int planId) {
        String query = "SELECT COUNT(*) FROM planpago WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Método para validar la fecha de pago
    public static boolean validarFecha(String fecha) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false); // Para que la validación sea estricta
        try {
            sdf.parse(fecha);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    // Método para validar el monto
    public static boolean validarMonto(String montoStr) {
        try {
            double monto = Double.parseDouble(montoStr);
            return monto >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Método para validar el método de pago
    public static boolean validarMetodoPago(String metodoPago) {
        return metodoPago != null && (
                metodoPago.equalsIgnoreCase("Efectivo") ||
                metodoPago.equalsIgnoreCase("Tarjeta") ||
                metodoPago.equalsIgnoreCase("Transferencia") ||
                metodoPago.equalsIgnoreCase("Cheque") ||
                metodoPago.equalsIgnoreCase("Otro")
        );
    }

    public static boolean validarEstadoPago(String estadoPago) {
        return estadoPago != null && (
                estadoPago.equalsIgnoreCase("Pendiente") ||
                estadoPago.equalsIgnoreCase("Pagado") ||
                estadoPago.equalsIgnoreCase("Retrasado")
        );
    }

    // Método para validar los parámetros del pago
    public void validarParametrosPagoAgregar(List<String> parametros) {
        if (parametros.size() != 7) {
            throw new IllegalArgumentException("Se requieren 7 parámetros: [plan_pago_id; numero_cuota; monto; fecha_pago; metodo_pago; estado; referencia]");
        }
        if (!validarPlanPagoId(parametros.get(0))) {
            throw new IllegalArgumentException("plan_pago_id no válido o no existe en la BD");
        }
        try {
            int numeroCuota = Integer.parseInt(parametros.get(1));
            if (numeroCuota <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("numero_cuota debe ser un entero mayor a 0");
        }
        if (!validarMonto(parametros.get(2))) {
            throw new IllegalArgumentException("monto no válido");
        }
        if (!validarFecha(parametros.get(3))) {
            throw new IllegalArgumentException("fecha_pago inválida (yyyy-MM-dd)");
        }
        if (!validarMetodoPago(parametros.get(4))) {
            throw new IllegalArgumentException("metodo_pago inválido (Efectivo, Tarjeta, Transferencia, Cheque, Otro)");
        }
        if (!validarEstadoPago(parametros.get(5))) {
            throw new IllegalArgumentException("estado inválido (Pendiente, Pagado, Retrasado)");
        }
        if (parametros.get(6) != null && parametros.get(6).length() > 50) {
            throw new IllegalArgumentException("referencia demasiado larga (<=50)");
        }
    }

    public void validarParametrosPagoModificar(List<String> parametros) {
        if (parametros.size() != 2) {
            throw new IllegalArgumentException("Se requieren 2 parámetros: [estado; referencia]");
        }
        if (!validarEstadoPago(parametros.get(0))) {
            throw new IllegalArgumentException("estado inválido (Pendiente, Pagado, Retrasado)");
        }
        if (parametros.get(1) != null && parametros.get(1).length() > 50) {
            throw new IllegalArgumentException("referencia demasiado larga (<=50)");
        }
    }
}
