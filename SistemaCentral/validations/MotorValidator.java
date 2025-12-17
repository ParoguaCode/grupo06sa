package validations;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;
import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

public class MotorValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public MotorValidator() {
      connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public boolean marcaExisteEnBD(int marcaId) {
        String query = "SELECT COUNT(*) FROM marcas WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, marcaId);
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

    public boolean modeloExisteEnBD(int modeloId) {
        String query = "SELECT COUNT(*) FROM modelos WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, modeloId);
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

    // VALIDATORS (static helpers)
    public static boolean validarNumeroSerie(String numeroSerie) {
        return numeroSerie != null && !numeroSerie.trim().isEmpty() && numeroSerie.length() <= 20;
    }

    public static boolean validarAno(String anoStr) {
        try {
            int ano = Integer.parseInt(anoStr);
            int current = Year.now().getValue();
            return ano >= 1900 && ano <= (current + 1);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean validarDescripcion(String descripcion) {
        return descripcion == null || descripcion.length() <= 255;
    }

    // método estático usado por MailApplication; crea una instancia para chequear BD
    public static void validarParametrosMotor(List<String> parametros) {
        // agregar: [marca_id, modelo_id, numero_serie, ano, descripcion]
        if (parametros == null || (parametros.size() != 5 && parametros.size() != 6)) {
            throw new IllegalArgumentException("Número de parámetros inválido para MOTOR");
        }

        MotorValidator validator = new MotorValidator();

        // marca id
        String marcaIdStr = parametros.get(0);
        try {
            int marcaId = Integer.parseInt(marcaIdStr);
            if (marcaId <= 0 || !validator.marcaExisteEnBD(marcaId)) {
                throw new IllegalArgumentException("ID de marca no válido o no existe");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID de marca no válido");
        }

        // modelo id
        String modeloIdStr = parametros.get(1);
        try {
            int modeloId = Integer.parseInt(modeloIdStr);
            if (modeloId <= 0 || !validator.modeloExisteEnBD(modeloId)) {
                throw new IllegalArgumentException("ID de modelo no válido o no existe");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID de modelo no válido");
        }

        // numero serie
        if (!validarNumeroSerie(parametros.get(2))) {
            throw new IllegalArgumentException("Número de serie no válido");
        }

        // año
        if (!validarAno(parametros.get(3))) {
            throw new IllegalArgumentException("Año del motor no válido");
        }

        // descripcion
        if (!validarDescripcion(parametros.get(4))) {
            throw new IllegalArgumentException("Descripción demasiado larga");
        }
    }
}
