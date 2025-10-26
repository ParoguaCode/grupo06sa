package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class PedidoValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public PedidoValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    // Validar que el ID del usuario exista en la base de datos
    public boolean validarUsuarioId(String usuarioIdStr) {
        try {
            int usuarioId = Integer.parseInt(usuarioIdStr);
            String query = "SELECT COUNT(*) FROM usuarios WHERE id = ?";
            try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
                ps.setInt(1, usuarioId);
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

    // Validar que el ID del producto exista en la base de datos
    public boolean validarProductoId(String productoIdStr) {
        try {
            int productoId = Integer.parseInt(productoIdStr);
            String query = "SELECT COUNT(*) FROM productos WHERE id = ?";
            try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
                ps.setInt(1, productoId);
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

    // Validar cantidad (mayor que 0)
    public boolean validarCantidad(String cantidadStr) {
        try {
            int cantidad = Integer.parseInt(cantidadStr);
            return cantidad > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Validar la fecha del pedido
    public static boolean validarFechaPedido(String fechaPedido) {
        return PagoValidator.validarFecha(fechaPedido);
    }

    // Validar el estado (debe ser 'pendiente', 'procesado', 'enviado')
    public static boolean validarEstado(String estado) {
        return estado.equals("pendiente") || estado.equals("procesado") || estado.equals("enviado");
    }

    // Validar parámetros del pedido como una lista de strings
    public void validarParametrosPedido(List<String> parametros) {
        if (parametros.size() != 5) {
            throw new IllegalArgumentException("Número de parámetros inválido");
        }
        if (!validarUsuarioId(parametros.get(0))) {
            throw new IllegalArgumentException("ID del usuario no válido o no existe en la BD");
        }
        if (!validarProductoId(parametros.get(1))) {
            throw new IllegalArgumentException("ID del producto no válido o no existe en la BD");
        }
        if (!validarCantidad(parametros.get(2))) {
            throw new IllegalArgumentException("Cantidad no válida (debe ser mayor que 0)");
        }
        if (!validarFechaPedido(parametros.get(3))) {
            throw new IllegalArgumentException("Fecha de pedido no válida");
        }
        if (!validarEstado(parametros.get(4))) {
            throw new IllegalArgumentException("Estado no válido (debe ser 'pendiente', 'procesado' o 'enviado')");
        }
    }
}
