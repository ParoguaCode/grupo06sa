package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class DeudorValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public DeudorValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    // Método para validar que el usuario es de tipo 'cliente' y existe en la tabla usuarios
    public boolean validarClienteId(String usuarioIdStr) {
        try {
            int usuarioId = Integer.parseInt(usuarioIdStr);
            String query = "SELECT COUNT(*) FROM usuarios WHERE id = ? AND LOWER(tipo) = 'cliente'";
            try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
                ps.setInt(1, usuarioId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0; // Retorna true si existe y es de tipo cliente
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return false;
        } catch (NumberFormatException e) {
            return false; // Si el ID no es un número válido
        }
    }

    // Método para validar la deuda (debe ser mayor o igual a 0)
    public boolean validarDeuda(String deudaStr) {
        try {
            float deuda = Float.parseFloat(deudaStr);
            return deuda >= 0;
        } catch (NumberFormatException e) {
            return false; // Si no es un número válido
        }
    }

    // Método para validar la fecha en formato "yyyy-MM-dd"
    public boolean validarFecha(String fecha) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        try {
            sdf.parse(fecha);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    // Método para validar todos los parámetros de deudor
    public void validarParametrosDeudor(List<String> parametros) {
        // Validar que el número de parámetros sea 3 (usuario_id, deuda, fecha_deuda)
        if (parametros.size() != 3) {
            throw new IllegalArgumentException("Número de parámetros inválido");
        }

        // Validar cada parámetro
        if (!validarClienteId(parametros.get(0))) {
            throw new IllegalArgumentException("ID del cliente no válido o no existe en la BD");
        }
        if (!validarDeuda(parametros.get(1))) {
            throw new IllegalArgumentException("Deuda no válida (debe ser mayor o igual a 0)");
        }
        if (!validarFecha(parametros.get(2))) {
            throw new IllegalArgumentException("Fecha de deuda no válida");
        }
    }
}
