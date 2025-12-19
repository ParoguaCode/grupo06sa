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


public class DCliente {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS
            = {"ID", "NOMBRE", "TELEFONO"};

    private final SqlConnection connection;

    public DCliente() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(String nombre, String telefono) throws SQLException {
        try {
            String query = "INSERT INTO clientes(nombre, telefono, created_at, updated_at)"
                    + " values(?, ?, NOW(), NOW())";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setString(1, nombre);
            ps.setInt(2, Integer.parseInt(telefono));

            if (ps.executeUpdate() == 0) {
                System.err.println("Class DCliente.java dice: "
                        + "Ocurrio un error al insertar un cliente guardar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DCliente.class.getName()).log(Level.SEVERE, null, ex);
            throw ex;
        }
    }

    public void modificar(int id, String nombre, String telefono) {
        try {
            String query = "UPDATE clientes SET nombre=?, telefono=?, updated_at=NOW()"
                    + " WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setString(1, nombre);
            ps.setInt(2, Integer.parseInt(telefono));
            ps.setInt(3, id);

            if (ps.executeUpdate() == 0) {
                System.err.println("Class DCliente.java dice: "
                        + "Ocurrio un error al modificar un cliente modificar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DCliente.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void eliminar(int id) {
        try {
            String query = "DELETE FROM clientes WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                System.err.println("Class DCliente.java dice: "
                        + "Ocurrio un error al eliminar un cliente eliminar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DCliente.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public List<String[]> listar() {
        List<String[]> clientes = new ArrayList<>();
        try {
            String query = "SELECT * FROM clientes ORDER BY id DESC";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while (set.next()) {
                String[] cliente = new String[HEADERS.length];
                for (int i = 0; i < HEADERS.length; i++) {
                    cliente[i] = set.getString(HEADERS[i]);
                }
                clientes.add(cliente);
            }
        } catch (SQLException ex) {
            Logger.getLogger(DCliente.class.getName()).log(Level.SEVERE, null, ex);
        }
        return clientes;
    }

    public ArrayList<String[]> listarGrafica() {
        ArrayList<String[]> clientes = new ArrayList<>();
        try {
            String query = "SELECT nombre, COUNT(*) AS cantidad FROM clientes "
                    + "GROUP BY nombre";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while (set.next()) {
                clientes.add(new String[]{
                        set.getString("nombre"),
                        String.valueOf(set.getInt("cantidad"))
                });
            }
        } catch (SQLException ex) {
            Logger.getLogger(DCliente.class.getName()).log(Level.SEVERE, null, ex);
        }
        return clientes;
    }

    public String[] ver(int id) {
        String[] cliente = null;
        try {
            String query = "SELECT * FROM clientes WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, id);
            ResultSet set = ps.executeQuery();
            if (set.next()) {
                cliente = new String[HEADERS.length];
                for (int i = 0; i < HEADERS.length; i++) {
                    cliente[i] = set.getString(HEADERS[i]);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(DCliente.class.getName()).log(Level.SEVERE, null, ex);
        }
        return cliente;
    }

    public List<String[]> ayuda() {
        List<String[]> ayuda = new ArrayList<>();
        ayuda.add(new String[]{String.valueOf(1), "Registrar cliente", " cliente agregar [nombre; telefono]"});
        ayuda.add(new String[]{String.valueOf(2), "Editar Cliente", " cliente modificar [id; nombre; telefono]"});
        ayuda.add(new String[]{String.valueOf(3), "Eliminar cliente", " cliente eliminar [id]"});
        ayuda.add(new String[]{String.valueOf(4), "Ver Cliente", " cliente ver [id]"});
        ayuda.add(new String[]{String.valueOf(5), "Mostrar Clientes", " cliente mostrar"});
        ayuda.add(new String[]{String.valueOf(6), "Ver Comandos CU: Clientes", " cliente ayuda"});
        return ayuda;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}
