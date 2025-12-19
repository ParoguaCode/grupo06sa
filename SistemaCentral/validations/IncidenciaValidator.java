package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class IncidenciaValidator {

    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public IncidenciaValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public boolean ordenExisteEnBD(int ordenId) {
        String query = "SELECT COUNT(*) FROM orden_trabajos WHERE id = ?";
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

    public static boolean validarEstado(String estado) {
        if (estado == null) return false;
        String v = estado.trim().toLowerCase();
        return v.equals("registrada") || v.equals("en revisión") || v.equals("resuelta");
    }

    public static boolean validarDescripcion(String descripcion) {
        return descripcion != null && !descripcion.trim().isEmpty() && descripcion.length() <= 255;
    }

    public static void validarAgregar(List<String> parametros) {
        if (parametros == null || parametros.size() != 3) {
            throw new IllegalArgumentException("Número de parámetros inválido para INCIDENCIA");
        }

        IncidenciaValidator validator = new IncidenciaValidator();

        int ordenId = Integer.parseInt(parametros.get(0));
        if (!validator.ordenExisteEnBD(ordenId)) {
            throw new IllegalArgumentException("Orden de trabajo no válida o inexistente");
        }

        if (!validarEstado(parametros.get(1))) {
            throw new IllegalArgumentException("Estado de incidencia inválido (registrada, en revisión, resuelta)");
        }

        if (!validarDescripcion(parametros.get(2))) {
            throw new IllegalArgumentException("Descripción demasiado larga o vacía");
        }
    }

    public static void validarModificar(List<String> parametros) {
        if (parametros == null || parametros.size() != 2) {
            throw new IllegalArgumentException("Número de parámetros inválido para INCIDENCIA");
        }
        if (!validarEstado(parametros.get(0))) {
            throw new IllegalArgumentException("Estado de incidencia inválido (registrada, en revisión, resuelta)");
        }
        if (!validarDescripcion(parametros.get(1))) {
            throw new IllegalArgumentException("Descripción demasiado larga o vacía");
        }
    }
}
