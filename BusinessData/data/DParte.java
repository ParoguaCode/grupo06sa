package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

public class DParte {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS
            = {"id", "motor_id","nombre"};

    private final SqlConnection connection;

    public DParte() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int motorId, String nombre) throws SQLException {
        String query = "INSERT INTO partes (motor_id, nombre, created_at, updated_at) VALUES (?, ?, NOW(), NOW())";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, motorId);
        ps.setString(2, nombre);

        if (ps.executeUpdate() == 0) {
            System.err.println("Class DParte.java dice: "
                    + "Ocurrio un error al insertar una parte guardar()");
            throw new SQLException("No se insertó ninguna fila al guardar parte");
        }
    }
    public void modificar(int id, int motor_id, String nombre){
        try {
            String query = "UPDATE partes SET motor_id=?, nombre=?, updated_at=NOW()"
                    + " WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, motor_id);
            ps.setString(2, nombre);
            ps.setInt(3, id);
            if(ps.executeUpdate() == 0) {
                System.err.println("Class DParte.java dice: "
                        + "Ocurrio un error al modificar una parte modificar()");
            }
        } catch (SQLException ex) {
            Logger.getLogger(DParte.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void eliminar(int id) throws SQLException {
        String query = "DELETE FROM partes WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);

        if (ps.executeUpdate() == 0) {
            System.err.println("Class DParte.java dice: "
                    + "Ocurrio un error al eliminar una parte eliminar()");
            throw new SQLException("No se eliminó ninguna fila al eliminar parte");
        }
    }
    public List<String[]> listar() throws SQLException {
        List<String[]> partes = new ArrayList<>();
        String query = "SELECT * FROM partes ORDER BY id DESC";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet set = ps.executeQuery();
        while(set.next()) {
            partes.add(new String[] {
                    set.getString("id"),
                    set.getString("motor_id"),
                    set.getString("nombre")
            });
        }
        return partes;
    }
    public String[] ver(int id) throws SQLException {
        String[] parte = null;
        String query = "SELECT * FROM partes WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        ResultSet set = ps.executeQuery();
        if(set.next()) {
            parte = new String[] {
                    set.getString("id"),
                    set.getString("motor_id"),
                    set.getString("nombre")
            };
        }
        return parte;
    }
    public List<String[]> ayuda() {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar PARTE", " parte agregar [motor_id; nombre]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar PARTE", " parte modificar [parte_id; motor_id; nombre]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar PARTE", " parte eliminar [parte_id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver PARTE", " parte ver [parte_id]"});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar PARTES", " parte mostrar"});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: PARTES", " parte ayuda"});
        return ayudas;
    }
    public ArrayList<String[]> listarGrafica() {
        ArrayList<String[]> partes = new ArrayList<>();
        try {
            String query =  """
                SELECT
                    ma.nombre AS marca,
                    mo.nombre AS modelo,
                    m.numero_serie AS serie,
                    COUNT(p.id) AS cantidad_partes
                FROM partes p
                JOIN motores m ON p.motor_id = m.id
                JOIN marcas ma ON m.marca_id = ma.id
                JOIN modelos mo ON m.modelo_id = mo.id
                GROUP BY ma.nombre, mo.nombre, m.numero_serie
                ORDER BY cantidad_partes DESC
                """;
            java.sql.Connection conn = connection.connect();
            if (conn == null) {
                Logger.getLogger(DParte.class.getName()).log(Level.SEVERE, "No se pudo conectar a la BD en listarGrafica() de DParte");
                return partes;
            }
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while(set.next()) {
                // Para la gráfica necesitamos pareja [etiqueta, valor]
                String label = set.getString("marca") + " / " + set.getString("modelo") + " / " + set.getString("serie");
                String cantidad = String.valueOf(set.getInt("cantidad_partes"));
                partes.add(new String[] {
                        label,
                        cantidad
                });
            }
        } catch (SQLException ex) {
            Logger.getLogger(DParte.class.getName()).log(Level.SEVERE, null, ex);
        }
        return partes;
    }

    public void desconectar() {
        connection.closeConnection();
    }

}
