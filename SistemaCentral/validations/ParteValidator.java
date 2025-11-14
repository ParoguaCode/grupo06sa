package validations;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;
import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

public class ParteValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public ParteValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public boolean motorExisteEnBD(int motorId) {
        String query = "SELECT COUNT(*) FROM motor WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, motorId);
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
    // validar nombre de la parte
    public static boolean validarNombre(String nombre) {
        return nombre != null && !nombre.trim().isEmpty() && nombre.length() <= 100;
    }
    // metodo para validad los parametros de la parte
    public static void validarParametrosParte(List<String> parametros) {
        if (parametros.size() != 2) {
            throw new IllegalArgumentException("Se requieren exactamente 2 parámetros: nombre y motorId.");
        }
        ParteValidator validator = new ParteValidator();
        // validar cada parametro, nombre y motorId que exista en la base de datos
        if (!validarNombre(parametros.get(0))) {
            throw new IllegalArgumentException("El nombre de la parte no es válido.");
        }
        String motorIdStr = parametros.get(0);
        try {
            int motorId = Integer.parseInt(motorIdStr);
            if (motorId <= 0 || !validator.motorExisteEnBD(motorId)) {
                throw new IllegalArgumentException("ID de motor no válido o no existe");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID de motor no válido");
        }

    }
}