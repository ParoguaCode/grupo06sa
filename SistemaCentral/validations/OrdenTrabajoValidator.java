package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OrdenTrabajoValidator {

    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public OrdenTrabajoValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    // ===========================
    // VALIDACIONES EN BD
    // ===========================
    public boolean usuarioExisteEnBD(int usuarioId) {
        String query = "SELECT COUNT(*) FROM usuarios WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean esTipoUsuario(int usuarioId, String tipoEsperado) {
        String query = "SELECT tipo FROM usuarios WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("tipo").equalsIgnoreCase(tipoEsperado);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===========================
    // 🔹 VALIDACIONES DE CAMPOS
    // ===========================
    public static boolean validarEstado(String estado) {
        return estado != null && (
            estado.equalsIgnoreCase("pendiente") ||
            estado.equalsIgnoreCase("en_progreso") ||
            estado.equalsIgnoreCase("terminado") ||
            estado.equalsIgnoreCase("cancelado")
        );
    }

    public static boolean validarDescripcion(String descripcion) {
        return descripcion != null && !descripcion.trim().isEmpty() && descripcion.length() <= 255;
    }

    // ===========================
    // VALIDAR PARÁMETROS
    // ===========================
    public static void validarParametrosOrden(List<String> parametros) {
        if (parametros == null || parametros.isEmpty()) {
            throw new IllegalArgumentException("No se proporcionaron parámetros para la orden de trabajo");
        }

        OrdenTrabajoValidator validator = new OrdenTrabajoValidator();

        try {
            // Para crear una orden nueva (3 parámetros)
            if (parametros.size() == 3) {
                // cliente_id
                int clienteId = Integer.parseInt(parametros.get(0));
                if (!validator.usuarioExisteEnBD(clienteId)) {
                    throw new IllegalArgumentException("El cliente especificado no existe");
                }
                if (!validator.esTipoUsuario(clienteId, "cliente")) {
                    throw new IllegalArgumentException("El ID proporcionado no corresponde a un cliente");
                }

                // mecanico_id
                int mecanicoId = Integer.parseInt(parametros.get(1));
                if (!validator.usuarioExisteEnBD(mecanicoId)) {
                    throw new IllegalArgumentException("El mecánico especificado no existe");
                }
                if (!validator.esTipoUsuario(mecanicoId, "mecanico")) {
                    throw new IllegalArgumentException("El ID proporcionado no corresponde a un mecánico");
                }

                // descripcion
                if (!validarDescripcion(parametros.get(2))) {
                    throw new IllegalArgumentException("La descripción no puede estar vacía o exceder 255 caracteres");
                }
            }
            // Para modificar una orden (5 parámetros: id, cliente_id, mecanico_id, estado, descripcion)
            else if (parametros.size() == 5) {
                // Validar ID de la orden
                Integer.parseInt(parametros.get(0));

                // cliente_id
                int clienteId = Integer.parseInt(parametros.get(1));
                if (!validator.usuarioExisteEnBD(clienteId) || !validator.esTipoUsuario(clienteId, "cliente")) {
                    throw new IllegalArgumentException("Cliente inválido");
                }

                // mecanico_id
                int mecanicoId = Integer.parseInt(parametros.get(2));
                if (!validator.usuarioExisteEnBD(mecanicoId) || !validator.esTipoUsuario(mecanicoId, "mecanico")) {
                    throw new IllegalArgumentException("Mecánico inválido");
                }

                // estado
                if (!validarEstado(parametros.get(3))) {
                    throw new IllegalArgumentException("Estado inválido. Estados permitidos: pendiente, en_progreso, terminado, cancelado");
                }

                // descripcion
                if (!validarDescripcion(parametros.get(4))) {
                    throw new IllegalArgumentException("La descripción no puede estar vacía o exceder 255 caracteres");
                }
            } else {
                throw new IllegalArgumentException("Número de parámetros incorrecto. Se esperan 3 parámetros para crear o 5 para modificar");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error en formato de ID: " + e.getMessage());
        }
    }
}
