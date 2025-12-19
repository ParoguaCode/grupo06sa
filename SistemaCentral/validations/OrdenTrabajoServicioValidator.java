package validations;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class OrdenTrabajoServicioValidator {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    private final SqlConnection connection;

    public OrdenTrabajoServicioValidator() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public boolean ordenExiste(int ordenId) {
        String q = "SELECT COUNT(*) FROM orden_trabajos WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(q)) {
            ps.setInt(1, ordenId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean servicioExiste(int servicioId) {
        String q = "SELECT COUNT(*) FROM servicios WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(q)) {
            ps.setInt(1, servicioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean registroExiste(int id) {
        String q = "SELECT COUNT(*) FROM orden_trabajo_servicios WHERE id = ?";
        try (PreparedStatement ps = connection.connect().prepareStatement(q)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean validarCantidad(String c) {
        try {
            int v = Integer.parseInt(c);
            return v > 0 && v <= 100000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean validarPrecio(String p) {
        try {
            double v = Double.parseDouble(p);
            return v >= 0 && v <= 100000000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void validarAgregar(List<String> p) {
        if (p == null || p.size() != 4) throw new IllegalArgumentException("Se requieren 4 parámetros: [orden_trabajo_id; servicio_id; cantidad; precio]");
        int ordenId = Integer.parseInt(p.get(0));
        if (!ordenExiste(ordenId)) throw new IllegalArgumentException("La orden de trabajo no existe");
        int servicioId = Integer.parseInt(p.get(1));
        if (!servicioExiste(servicioId)) throw new IllegalArgumentException("El servicio no existe");
        if (!validarCantidad(p.get(2))) throw new IllegalArgumentException("Cantidad inválida");
        if (!validarPrecio(p.get(3))) throw new IllegalArgumentException("Precio inválido");
    }

    public void validarModificar(List<String> p) {
        if (p == null || p.size() != 5) throw new IllegalArgumentException("Se requieren 5 parámetros: [id; orden_trabajo_id; servicio_id; cantidad; precio]");
        int id = Integer.parseInt(p.get(0));
        if (!registroExiste(id)) throw new IllegalArgumentException("El registro OTS no existe");
        int ordenId = Integer.parseInt(p.get(1));
        if (!ordenExiste(ordenId)) throw new IllegalArgumentException("La orden de trabajo no existe");
        int servicioId = Integer.parseInt(p.get(2));
        if (!servicioExiste(servicioId)) throw new IllegalArgumentException("El servicio no existe");
        if (!validarCantidad(p.get(3))) throw new IllegalArgumentException("Cantidad inválida");
        if (!validarPrecio(p.get(4))) throw new IllegalArgumentException("Precio inválido");
    }
}
