package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class VentaValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public VentaValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    // Validar que el ID del pedido exista en la base de datos
    public boolean validarPedidoId(String pedidoIdStr) {
        try {
            int pedidoId = Integer.parseInt(pedidoIdStr);
            String query = "SELECT COUNT(*) FROM pedidos WHERE id = ?";
            try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
                ps.setInt(1, pedidoId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (NumberFormatException | SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Validar la fecha de venta
    public static boolean validarFechaVenta(String fechaVenta) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        try {
            sdf.parse(fechaVenta);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    // Validar dirección de envío
    public static boolean validarDireccionEnvio(String direccionEnvio) {
        return direccionEnvio != null && !direccionEnvio.trim().isEmpty();
    }

    // Validar monto total (mayor o igual a 0)
    public static boolean validarMontoTotal(String montoTotalStr) {
        try {
            float montoTotal = Float.parseFloat(montoTotalStr);
            return montoTotal >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Validar parámetros de la venta como una lista de strings
    public void validarParametrosVenta(List<String> parametros) {
        if (parametros.size() != 4) {
            throw new IllegalArgumentException("Número de parámetros inválido");
        }
        if (!validarPedidoId(parametros.get(0))) {
            throw new IllegalArgumentException("ID del pedido no válido o no existe en la BD");
        }
        if (!validarFechaVenta(parametros.get(1))) {
            throw new IllegalArgumentException("Fecha de venta no válida");
        }
        if (!validarDireccionEnvio(parametros.get(2))) {
            throw new IllegalArgumentException("Dirección de envío no válida");
        }
        if (!validarMontoTotal(parametros.get(3))) {
            throw new IllegalArgumentException("Monto total no válido");
        }
    }
}
