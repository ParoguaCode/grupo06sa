package data;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DServicio {

    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS = {"id", "nombre", "descripcion", "costo"};

    private final SqlConnection connection;

    public DServicio() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(String nombre, String descripcion, double costo) throws SQLException {
        String query = "INSERT INTO servicios (nombre, descripcion, costo, created_at, updated_at) VALUES (?, ?, ?, NOW(), NOW())";
        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setDouble(3, costo);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se insertó ninguna fila en servicios");
            }
            System.out.println("✔ Servicio registrado correctamente");
        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al guardar servicio", ex);
            throw ex;
        }
    }

    public void modificar(int id, String nombre, String descripcion, double costo) throws SQLException {
        String query = "UPDATE servicios SET nombre=?, descripcion=?, costo=?, updated_at=NOW() WHERE id=?";
        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setDouble(3, costo);
            ps.setInt(4, id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se modificó ninguna fila en servicios");
            }
            System.out.println("✔ Servicio modificado correctamente");
        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al modificar servicio", ex);
            throw ex;
        }
    }

    public void eliminar(int id) throws SQLException {
        String query = "DELETE FROM servicios WHERE id=?";
        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se eliminó ninguna fila en servicios");
            }

            System.out.println("✔ Servicio eliminado correctamente");

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al eliminar servicio", ex);
            throw ex;
        }
    }

    public List<String[]> listar() {
        List<String[]> servicios = new ArrayList<>();
        String query = "SELECT id, nombre, descripcion, costo FROM servicios ORDER BY id DESC";

        try (Connection conn = connection.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                servicios.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        String.valueOf(rs.getDouble("costo"))
                });
            }

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al listar servicios", ex);
        }

        return servicios;
    }
    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();

        String registrar = " servicio agregar [nombre; descripcion; costo] ";
        String editar = " servicio modificar [servicio_id; nombre; descripcion; costo]";
        String eliminar = " servicio eliminar [servicio_id]";
        String ver = " servicio ver [servicio_id]";
        String mostrar = " servicio mostrar";
        String ayuda = " servicio ayuda";

        ayudas.add(new String[]{String.valueOf(1), "Registrar SERVICIO", registrar});
        ayudas.add(new String[]{String.valueOf(2), "Editar SERVICIO", editar});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar SERVICIO", eliminar});
        ayudas.add(new String[]{String.valueOf(4), "Ver SERVICIO", ver});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar SERVICIOS", mostrar});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: SERVICIO", ayuda});

        return ayudas;
    }




    public String[] ver(int id) {
        String[] servicio = null;
        String query = "SELECT * FROM servicios WHERE id=?";

        try (Connection conn = connection.connect()) {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                servicio = new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        String.valueOf(rs.getDouble("costo"))
                };
            }

        } catch (SQLException ex) {
            Logger.getLogger(DServicio.class.getName()).log(Level.SEVERE, "Error al ver servicio", ex);
        }

        return servicio;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}
