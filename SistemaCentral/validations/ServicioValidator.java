package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ServicioValidator {

    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public ServicioValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public boolean ordenExisteEnBD(int ordenId) {
        String query = "SELECT COUNT(*) FROM OrdenTrabajo WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, ordenId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean motorExisteEnBD(int motorId) {
        String query = "SELECT COUNT(*) FROM motor WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, motorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean validarNombre(String nombre) {
        return nombre != null && !nombre.trim().isEmpty() && nombre.length() <= 100;
    }

    public static boolean validarDescripcion(String descripcion) {
        return descripcion == null || descripcion.length() <= 255;
    }

    public static boolean validarPrecio(String precioStr) {
        try {
            double p = Double.parseDouble(precioStr);
            return p >= 0 && p <= 100000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static void validarParametrosServicio(List<String> parametros) {
        // Esperados: [orden_trabajo_id, motor_id, nombre, descripcion, precio]
        if (parametros == null || parametros.size() != 5) {
            throw new IllegalArgumentException("Número de parámetros inválido para SERVICIO");
        }

        ServicioValidator validator = new ServicioValidator();

        int ordenId = Integer.parseInt(parametros.get(0));
        if (!validator.ordenExisteEnBD(ordenId)) {
            throw new IllegalArgumentException("Orden de trabajo no válida o inexistente");
        }

        int motorId = Integer.parseInt(parametros.get(1));
        if (!validator.motorExisteEnBD(motorId)) {
            throw new IllegalArgumentException("Motor no válido o inexistente");
        }

        if (!validarNombre(parametros.get(2))) {
            throw new IllegalArgumentException("Nombre de servicio inválido");
        }

        if (!validarDescripcion(parametros.get(3))) {
            throw new IllegalArgumentException("Descripción demasiado larga");
        }

        if (!validarPrecio(parametros.get(4))) {
            throw new IllegalArgumentException("Precio inválido");
        }
    }
}
