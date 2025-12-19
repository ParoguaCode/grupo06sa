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


public class DMarca {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS
            = {"ID", "NOMBRE"};

    private final SqlConnection connection;

    public DMarca() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(String nombre) throws SQLException {
        try {
            String query = "INSERT INTO marcas(nombre, created_at, updated_at)"
                    + " values(?, NOW(), NOW())";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setString(1, nombre);

            if(ps.executeUpdate() == 0) {
                System.err.println("Class DMarca.java dice: "
                        + "Ocurrio un error al insertar una marca guardar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMarca.class.getName()).log(Level.SEVERE, null, ex);
            throw ex;
        }
    }
    public void modificar(int id, String nombre) {
        try {
            String query = "UPDATE marcas SET nombre=?, updated_at=NOW()"
                    + " WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setString(1, nombre);
            ps.setInt(2, id);

            if(ps.executeUpdate() == 0) {
                System.err.println("Class DMarca.java dice: "
                        + "Ocurrio un error al modificar una marca modificar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMarca.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void eliminar(int id) {
        try {
            String query = "DELETE FROM marcas WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, id);

            if(ps.executeUpdate() == 0) {
                System.err.println("Class DMarca.java dice: "
                        + "Ocurrio un error al eliminar una marca eliminar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMarca.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public List<String[]> listar() {
        List<String[]> marcas = new ArrayList<>();
        try {
            String query = "SELECT * FROM marcas ORDER BY id DESC";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while (set.next()) {
                String[] marca = new String[HEADERS.length];
                for (int i = 0; i < HEADERS.length; i++) {
                    marca[i] = set.getString(HEADERS[i]);
                }
                marcas.add(marca);
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMarca.class.getName()).log(Level.SEVERE, null, ex);
        }
        return marcas;
    }
    public ArrayList<String[]>listarGrafica(){
        ArrayList<String[]> marcas = new ArrayList<>();
        try {
            String query = "SELECT nombre, COUNT(*) AS cantidad FROM marcas "
                    + "GROUP BY nombre";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while (set.next()) {
                marcas.add(new String[] {
                        set.getString("nombre"),
                        String.valueOf(set.getInt("cantidad"))
                });
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMarca.class.getName()).log(Level.SEVERE, null, ex);
        }
        return marcas;
    }

    public String[] ver(int id) {
        String[] marca = null;
        try {
            String query = "SELECT * FROM marcas WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, id);
            ResultSet set = ps.executeQuery();
            if (set.next()) {
                marca = new String[HEADERS.length];
                for (int i = 0; i < HEADERS.length; i++) {
                    marca[i] = set.getString(HEADERS[i]);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(DMarca.class.getName()).log(Level.SEVERE, null, ex);
        }
        return marca;
    }

    public List<String[]> ayuda(){
        List<String[]> ayuda = new ArrayList<>();
        ayuda.add(new String[]{String.valueOf(1), "Registrar marca"," marca agregar [nombre]"});
        ayuda.add(new String[]{String.valueOf(2), "Editar Marca"," marca modificar [id; nombre]"});
        ayuda.add(new String[]{String.valueOf(3), "Eliminar marca"," marca eliminar [id]"});
        ayuda.add(new String[]{String.valueOf(4), "Ver Marca"," marca ver [id]"});
        ayuda.add(new String[]{String.valueOf(5), "Mostrar Marcas"," marca mostrar"});
        ayuda.add(new String[]{String.valueOf(6), "Ver Comandos CU: Marcas"," marca ayuda"});
        return ayuda;
    }

    public void desconectar() {
        connection.closeConnection();
    }

}
