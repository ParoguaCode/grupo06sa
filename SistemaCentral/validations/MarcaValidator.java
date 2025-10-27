package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.util.List;

public class MarcaValidator {
    /*Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");*/

    //private final SqlConnection connection;

    public MarcaValidator() {
        //this.connection = new SqlConnection(dbHost, dbPort, dbName, dbUser, dbPassword);

    }

    // Método para validar el nombre de la marca
    public static boolean validarNombre(String nombre) {
        return nombre != null && !nombre.trim().isEmpty() && nombre.length() <= 100;
    }

    // metodo para validad los parametros de la marca
    public static void validarParametrosMarca(List<String> parametros) {
        if (parametros.size() != 1) {
            throw new IllegalArgumentException("Se requieren exactamente 1 parámetro: nombre.");
        }
        //validad cada parametro
        if (!validarNombre(parametros.get(0))) {
            throw new IllegalArgumentException("El nombre de la marca no es válido.");
        }

    }

}
