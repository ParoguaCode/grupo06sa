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

public class DProducto {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS
            = {"ID", "PROVEEDOR ID", "NOMBRE", "DESCRIPCION", "PRECIO", "STOCK"};

    private final SqlConnection connection;

    public DProducto() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int proveedor_id, String nombre, String descripcion, float precio, int stock) {
        try {
            String query = "INSERT INTO productos(proveedor_id,nombre,descripcion,precio,stock)"
                    + " values(?,?,?,?,?)";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, proveedor_id);
            ps.setString(2, nombre);
            ps.setString(3, descripcion);
            ps.setFloat(4, precio);
            ps.setInt(5, stock);

            if(ps.executeUpdate() == 0) {
                System.err.println("Class DProducto.java dice: "
                        + "Ocurrio un error al insertar un producto guardar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DProducto.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void modificar(int id, int proveedor_id, String nombre, String descripcion, float precio, int stock) {
        try {
            String query = "UPDATE productos SET proveedor_id=?, nombre=?, descripcion=?, precio=?, stock=?"
                    + " WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, proveedor_id);
            ps.setString(2, nombre);
            ps.setString(3, descripcion);
            ps.setFloat(4, precio);
            ps.setInt(5, stock);
            ps.setInt(6, id);
            if(ps.executeUpdate() == 0) {
                System.err.println("Class DProducto.java dice: "
                        + "Ocurrio un error al modificar un producto modificar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DProducto.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void eliminar(int id) {
        try {
            String query = "DELETE FROM productos WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, id);
            if(ps.executeUpdate() == 0) {
                System.err.println("Class DProducto.java dice: "
                        + "Ocurrio un error al eliminar un producto eliminar()");
                throw new SQLException();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DProducto.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public List<String[]> listar() {
        List<String[]> productos = new ArrayList<>();
        try {
            String query = "SELECT * FROM productos";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while(set.next()) {
                productos.add(new String[] {
                    set.getString("id"),
                    set.getString("proveedor_id"),
                    set.getString("nombre"),
                    set.getString("descripcion"),
                    set.getString("precio"),
                    set.getString("stock")
                });
            }
        } catch (SQLException ex) {
            Logger.getLogger(DProducto.class.getName()).log(Level.SEVERE, null, ex);
        }
        return productos;
    }

    public ArrayList<String[]> listarGrafica() {
        ArrayList<String[]> productos = new ArrayList<>();
        try {
            String query = """
                    SELECT
                        u.nombre AS proveedor,
                        COUNT(p.id) AS cantidad_productos
                    FROM Productos p
                             JOIN Usuarios u ON p.proveedor_id = u.id
                    WHERE u.tipo = 'proveedor'
                    GROUP BY u.nombre;""";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ResultSet set = ps.executeQuery();
            while(set.next()) {
                productos.add(new String[] {
                    set.getString("proveedor"),
                    set.getString("cantidad_productos")
                });
            }
        } catch (SQLException ex) {
            Logger.getLogger(DProducto.class.getName()).log(Level.SEVERE, null, ex);
        }
        return productos;
    }

    public String[] ver(int id) {
        String[] producto = null;
        try {
            String query = "SELECT * FROM productos WHERE id=?";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ps.setInt(1, id);

            ResultSet set = ps.executeQuery();
            if(set.next()) {
                producto = new String[] {
                    set.getString("id"),
                    set.getString("proveedor_id"),
                    set.getString("nombre"),
                    set.getString("descripcion"),
                    set.getString("precio"),
                    set.getString("stock")
                };
            }
        } catch (SQLException ex) {
            Logger.getLogger(DProducto.class.getName()).log(Level.SEVERE, null, ex);
        }
        return producto;
    }

    public List<String[]> ayuda() {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar PRODUCTO", " producto agregar [proveedor_id; nombre; descripcion; precio; stock]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar PRODUCTO", " producto modificar [producto_id; proveedor_id; nombre; descripcion; precio; stock]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar PRODUCTO", " producto eliminar [producto_id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver PRODUCTO", " producto ver [producto_id]"});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar PRODUCTOS", " producto mostrar"});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: Productos", " producto ayuda"});
        return ayudas;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}
