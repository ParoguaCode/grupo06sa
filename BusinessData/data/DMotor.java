package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

public class DMotor {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS
            = {"Id", "marca_id","modelo_id","numero_serie", "anio", "descripcion"};

    private final SqlConnection connection;

    public DMotor() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int marcaId, int modeloId, String numeroSerie, String anio, String descripcion) throws SQLException , ParseException {
      try {
          String query = "INSERT INTO motores (marca_id, modelo_id, numero_serie, anio, descripcion, created_at, updated_at) VALUES (?, ?, ?, ?, ?, NOW(), NOW())";
          PreparedStatement ps = connection.connect().prepareStatement(query);
          ps.setInt(1, marcaId);
          ps.setInt(2, modeloId);
          ps.setString(3, numeroSerie);
          ps.setString(4, anio);
          ps.setString(5, descripcion);

          if (ps.executeUpdate() == 0) {
              System.err.println("Class DMotor.java dice: "
                      + "Ocurrio un error al insertar un motor guardar()");
              throw new SQLException("No se insertó ninguna fila al guardar motor");
          }
      }
        catch (SQLException ex) {
            Logger.getLogger(DMotor.class.getName()).log(Level.SEVERE, null, ex);
            throw ex;
        }
    }

    public void modificar(int id, int marca_id, int modelo_id, String numero_serie, String anio, String descripcion){
        try {
            String query = "UPDATE motores SET marca_id=?, modelo_id=?, numero_serie=?, anio=?, descripcion=?, updated_at=NOW()"
                    + " WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, marca_id);
            ps.setInt(2, modelo_id);
            ps.setString(3, numero_serie);
            ps.setString(4, anio);
            ps.setString(5, descripcion);
            ps.setInt(6, id);
            if(ps.executeUpdate() == 0) {
                System.err.println("Class DMotor.java dice: "
                        + "Ocurrio un error al modificar un motor modificar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMotor.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void eliminar(int id) {
        try {
            String query = "DELETE FROM motores WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, id);
            if(ps.executeUpdate() == 0) {
                System.err.println("Class DMotor.java dice: "
                        + "Ocurrio un error al eliminar un motor eliminar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMotor.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public List<String[]> listar() {
        List<String[]> motores = new ArrayList<>();
        try {
            String query = "SELECT * FROM motores ORDER BY id DESC";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while (set.next()) {
                String[] motor = new String[HEADERS.length];
                for (int i = 0; i < HEADERS.length; i++) {
                    motor[i] = set.getString(HEADERS[i]);
                }
                motores.add(motor);
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMotor.class.getName()).log(Level.SEVERE, null, ex);
        }
        return motores;
    }

    public String[] ver(int id) {
        String[] motor = null;
        try {
            String query = "SELECT * FROM motores WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, id);

            ResultSet set = ps.executeQuery();
            if(set.next()) {
                motor = new String[] {
                        set.getString("id"),
                        set.getString("marca_id"),
                        set.getString("modelo_id"),
                        set.getString("numero_serie"),
                        set.getString("anio"),
                        set.getString("descripcion")
                };
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMotor.class.getName()).log(Level.SEVERE, null, ex);
        }
        return motor;
    }

    public List<String[]> ayuda() {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar MOTOR", " motor agregar [marca_id; modelo_id; numero_serie; ano; descripcion]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar MOTOR", " motor modificar [motor_id; marca_id; modelo_id; numero_serie; ano; descripcion]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar MOTOR", " motor eliminar [motor_id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver MOTOR", " motor ver [motor_id]"});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar MOTORES", " motor mostrar"});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: MOTOR", " motor ayuda"});
        return ayudas;
    }
    public ArrayList<String[]> listarGrafica() {
        ArrayList<String[]> motores = new ArrayList<>();
        java.sql.Connection conn = null;
        PreparedStatement ps = null;
        ResultSet set = null;

        try {
            String query = """
                SELECT
                    ma.nombre AS marca,
                    mo.nombre AS modelo,
                    COUNT(mt.id) AS cantidad_motores
                FROM motores mt
                JOIN marcas ma ON mt.marca_id = ma.id
                JOIN modelos mo ON mt.modelo_id = mo.id
                GROUP BY ma.nombre, mo.nombre
                ORDER BY cantidad_motores DESC
                """;

            conn = connection.connect();
            ps = conn.prepareStatement(query);
            set = ps.executeQuery();

            while(set.next()) {
                String descripcion = set.getString("marca") + " " + set.getString("modelo");
                String cantidad = set.getString("cantidad_motores");

                motores.add(new String[] {descripcion, cantidad});
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMotor.class.getName()).log(Level.SEVERE, "Error en listarGrafica", ex);
        } finally {
            try {
                if (set != null) set.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                Logger.getLogger(DMotor.class.getName()).log(Level.SEVERE, "Error al cerrar recursos", ex);
            }
        }
        return motores;
    }
    public void desconectar() {
        connection.closeConnection();
    }

}
