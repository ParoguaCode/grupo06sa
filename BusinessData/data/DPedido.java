package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

public class DPedido {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS
            = {"ID", "USUARIO_ID", "PRODUCTO_ID", "CANTIDAD", "FECHA_PEDIDO", "ESTADO"};

    private final SqlConnection connection;

    public DPedido() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int usuario_id, int producto_id, int cantidad, String fecha_pedido, String estado) throws SQLException, ParseException {

        String query = "INSERT INTO pedidos(usuario_id, producto_id, cantidad, fecha_pedido,estado)"
                + " values(?,?,?,?,?)";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, usuario_id);
        ps.setInt(2, producto_id);
        ps.setInt(3, cantidad);
        ps.setString(4, fecha_pedido);
        ps.setString(5, estado);
        System.out.println(ps);
        System.out.println(ps.executeUpdate());
        if(ps.executeUpdate() == 0) {
            System.err.println("Class DPedido.java dice: "
                    + "Ocurrio un error al insertar un pedido guardar()");
            throw new SQLException();
        }
    }

    public void modificar(int id, int usuario_id, int producto_id, int cantidad, String fecha_pedido, String estado) throws SQLException {
        String query = "UPDATE pedidos SET usuario_id=?, producto_id=?, cantidad=?, fecha_pedido=?, estado=? WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, usuario_id);
        ps.setInt(2, producto_id);
        ps.setInt(3, cantidad);
        ps.setString(4, fecha_pedido);
        ps.setString(5, estado);
        ps.setInt(6, id);
        if(ps.executeUpdate() == 0) {
            System.err.println("Class DPedido.java dice: "
                    + "Ocurrio un error al modificar un pedido modificar()");
            throw new SQLException();
        }
    }

    public void eliminar(int id) throws SQLException {
        String query = "DELETE FROM pedidos WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        if(ps.executeUpdate() == 0) {
            System.err.println("Class DPedido.java dice: "
                    + "Ocurrio un error al eliminar un pedido eliminar()");
            throw new SQLException();
        }
    }

    public List<String[]> listar() throws SQLException {
        List<String[]> pedidos = new ArrayList<>();
        String query = "SELECT * FROM pedidos";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet rs = ps.executeQuery();
        while(rs.next()) {
            pedidos.add(new String[]{
                rs.getString("id"),
                rs.getString("usuario_id"),
                rs.getString("producto_id"),
                rs.getString("cantidad"),
                rs.getString("fecha_pedido"),
                rs.getString("estado")
            });
        }
        return pedidos;
    }

    public String[] ver(int id) throws SQLException {
        String[] pedido = null;
        String query = "SELECT * FROM pedidos WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if(rs.next()) {
            pedido = new String[] {
                    rs.getString("id"),
                    rs.getString("usuario_id"),
                    rs.getString("producto_id"),
                    rs.getString("cantidad"),
                    rs.getString("fecha_pedido"),
                    rs.getString("estado")
            };
        }
        return pedido;
    }

    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar PEDIDO", "pedido agregar [usuario_id; producto_id; cantidad; fecha_pedido; estado]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar PEDIDO", "pedido modificar [pedido_id; usuario_id; producto_id; cantidad; fecha_pedido; estado]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar PEDIDO", "pedido eliminar [pedido_id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver PEDIDO", "pedido ver [pedido_id]"});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar PEDIDOS", "pedido mostrar"});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: Pedidos", "pedido ayuda"});
        return ayudas;
    }

    public List<String[]> listarGrafica() throws SQLException {
        List<String[]> pedidos = new ArrayList<>();
        String query = """
                SELECT estado AS categoria, COUNT(*) AS cantidad
                FROM Pedidos
                GROUP BY estado;""";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet set = ps.executeQuery();
        while(set.next()) {
            pedidos.add(new String[] {
                    set.getString("categoria"),
                    set.getString("cantidad"),
            });
        }
        return pedidos;
    }

    public void desconectar() throws SQLException {
        connection.closeConnection();
    }
}
