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

    public static boolean validarTipo(String tipo) {
        // Aceptar estados/tipos no vacíos y con longitud razonable
        return tipo != null && !tipo.trim().isEmpty() && tipo.length() <= 50;
    }

    public static boolean validarObservacion(String observacion) {
        return observacion != null && observacion.length() <= 500;
    }

    public static void validarParametrosIncidencia(List<String> parametros) {
        // Esperados: [orden_trabajo_id, tipo, observacion]
        if (parametros == null || parametros.size() != 3) {
            throw new IllegalArgumentException("Número de parámetros inválido para INCIDENCIA");
        }

        IncidenciaValidator validator = new IncidenciaValidator();

        int ordenId = Integer.parseInt(parametros.get(0));
        if (!validator.ordenExisteEnBD(ordenId)) {
            throw new IllegalArgumentException("Orden de trabajo no válida o inexistente");
        }

        if (!validarTipo(parametros.get(1))) {
            throw new IllegalArgumentException("Tipo de incidencia inválido (debe ser demora, ajuste, material u observacion)");
        }

        if (!validarObservacion(parametros.get(2))) {
            throw new IllegalArgumentException("Texto de observación demasiado largo o vacío");
        }
    }
}
