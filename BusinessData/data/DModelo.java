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

public class DModelo {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String [] HEADERS = {"ID", "NOMBRE"};
    private final SqlConnection Connection;

    public DModelo() {
        Connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(String nombre) throws SQLException, ParseException {
        String query = "INSERT INTO modelos(nombre, created_at, updated_at)" + " VALUES(?, NOW(), NOW())";
        PreparedStatement ps = Connection.connect().prepareStatement(query);
        ps.setString(1, nombre);

        if (ps.executeUpdate() == 0) {
            System.err.println("Class DModelo.java dice: Ocurrio un error al insertar un modelo guardar()");
            throw new SQLException();
        }
    }

    public void modificar(int id, String nombre) {
        try {
            String query = "UPDATE modelos SET nombre=?, updated_at=NOW()"
                    + " WHERE id=?";
            PreparedStatement ps = Connection.connect().prepareStatement(query);
            ps.setString(1, nombre);
            ps.setInt(2, id);

            if(ps.executeUpdate() == 0) {
                System.err.println("Class DModelo.java dice: "
                        + "Ocurrio un error al modificar un modelo modificar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DModelo.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void eliminar(int id) {
        try {
            String query = "DELETE FROM modelos WHERE id=?";
            PreparedStatement ps = Connection.connect().prepareStatement(query);
            ps.setInt(1, id);

            if(ps.executeUpdate() == 0) {
                System.err.println("Class DModelo.java dice: "
                        + "Ocurrio un error al eliminar un modelo eliminar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DModelo.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public List<String[]> listar() {
        List<String[]> modelos = new ArrayList<>();
        try {
            String query = "SELECT * FROM modelos ORDER BY id DESC";
            PreparedStatement ps = Connection.connect().prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while (set.next()) {
                String[] modelo = new String[HEADERS.length];
                for (int i = 0; i < HEADERS.length; i++) {
                    modelo[i] = set.getString(HEADERS[i]);
                }
                modelos.add(modelo);
            }
        } catch (SQLException ex) {
            Logger.getLogger(DModelo.class.getName()).log(Level.SEVERE, null, ex);
        }
        return modelos;
    }
    public ArrayList<String[]>listarGrafica(){
        ArrayList<String[]> modelos = new ArrayList<>();
        try {
            String query = "SELECT nombre, COUNT(*) AS cantidad FROM modelos "
                    + "GROUP BY nombre";
            PreparedStatement ps = Connection.connect().prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while (set.next()) {
                modelos.add(new String[] {
                        set.getString("nombre"),
                        String.valueOf(set.getInt("cantidad"))
                });
            }
        } catch (SQLException ex) {
            Logger.getLogger(DModelo.class.getName()).log(Level.SEVERE, null, ex);
        }
        return modelos;
    }

    public String[] ver(int id) {
        String[] modelo = null;
        try {
            String query = "SELECT * FROM modelos WHERE id=?";
            PreparedStatement ps = Connection.connect().prepareStatement(query);
            ps.setInt(1, id);
            ResultSet set = ps.executeQuery();
            if (set.next()) {
                modelo = new String[HEADERS.length];
                for (int i = 0; i < HEADERS.length; i++) {
                    modelo[i] = set.getString(HEADERS[i]);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(DModelo.class.getName()).log(Level.SEVERE, null, ex);
        }
        return modelo;
    }

    public List<String[]> ayuda(){
        List<String[]> ayuda = new ArrayList<>();
        ayuda.add(new String[]{String.valueOf(1), "Registrar modelo"," modelo agregar [nombre]"});
        ayuda.add(new String[]{String.valueOf(2), "Editar modelo"," modelo modificar [id] [nombre]"});
        ayuda.add(new String[]{String.valueOf(3), "Eliminar modelo"," modelo eliminar [id]"});
        ayuda.add(new String[]{String.valueOf(4), "Ver modelo"," modelo ver [id]"});
        ayuda.add(new String[]{String.valueOf(5), "Mostrar modelos"," modelo mostrar"});
        ayuda.add(new String[]{String.valueOf(6), "Ver Comandos CU: Modelos"," modelo ayuda"});
        return ayuda;
    }

    public void desconectar() {
        Connection.closeConnection();
    }
}
