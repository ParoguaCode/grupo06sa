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
    public boolean clienteExiste(int clienteId) {
        String query = "SELECT COUNT(*) FROM clientes WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(query)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean usuarioExiste(int usuarioId) {
        String query = "SELECT COUNT(*) FROM users WHERE id = ?";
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

    public boolean motorExiste(int motorId) {
        String query = "SELECT COUNT(*) FROM motores WHERE id = ?";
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

    public boolean ordenExiste(int ordenId) {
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

    // ===========================
    // 🔹 VALIDACIONES DE CAMPOS
    // ===========================
    public static boolean validarEstado(String estado) {
        return estado != null && (
            estado.equalsIgnoreCase("pendiente") ||
            estado.equalsIgnoreCase("aprobado") ||
            estado.equalsIgnoreCase("proceso") ||
            estado.equalsIgnoreCase("terminado")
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
            if (parametros.size() == 4) {
                int clienteId = Integer.parseInt(parametros.get(0));
                if (!validator.clienteExiste(clienteId)) {
                    throw new IllegalArgumentException("El cliente especificado no existe");
                }

                int usuarioId = Integer.parseInt(parametros.get(1));
                if (!validator.usuarioExiste(usuarioId)) {
                    throw new IllegalArgumentException("El usuario especificado no existe");
                }

                int motorId = Integer.parseInt(parametros.get(2));
                if (!validator.motorExiste(motorId)) {
                    throw new IllegalArgumentException("El motor especificado no existe");
                }

                if (!validarDescripcion(parametros.get(3))) {
                    throw new IllegalArgumentException("La descripción no puede estar vacía o exceder 255 caracteres");
                }
            }
            else if (parametros.size() == 6) {
                int ordenId = Integer.parseInt(parametros.get(0));
                if (!validator.ordenExiste(ordenId)) {
                    throw new IllegalArgumentException("La orden indicada no existe");
                }

                int clienteId = Integer.parseInt(parametros.get(1));
                if (!validator.clienteExiste(clienteId)) {
                    throw new IllegalArgumentException("Cliente inválido");
                }

                int usuarioId = Integer.parseInt(parametros.get(2));
                if (!validator.usuarioExiste(usuarioId)) {
                    throw new IllegalArgumentException("Usuario inválido");
                }

                int motorId = Integer.parseInt(parametros.get(3));
                if (!validator.motorExiste(motorId)) {
                    throw new IllegalArgumentException("Motor inválido");
                }

                if (!validarEstado(parametros.get(4))) {
                    throw new IllegalArgumentException("Estado inválido. Estados permitidos: pendiente, aprobado, proceso, terminado");
                }

                if (!validarDescripcion(parametros.get(5))) {
                    throw new IllegalArgumentException("La descripción no puede estar vacía o exceder 255 caracteres");
                }
            } else {
                throw new IllegalArgumentException("Número de parámetros incorrecto. Se esperan 4 parámetros para crear o 6 para modificar");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error en formato de ID: " + e.getMessage());
        }
    }
}
