package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;


public class DVenta {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS
            = {"ID", "PEDIDO_ID", "FECHA_VENTA", "DIRECCION_ENVIO", "MONTO_TOTAL"};

    private final SqlConnection connection;

    public DVenta() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int pedido_id, String fecha_venta, String direccion_envio, float monto_total) throws SQLException, ParseException {

        String query = "INSERT INTO ventas(pedido_id, fecha_venta, direccion_envio, monto_total)"
                + " values(?,?,?,?)";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, pedido_id);
        ps.setString(2, fecha_venta);
        ps.setString(3, direccion_envio);
        ps.setFloat(4, monto_total);

        if(ps.executeUpdate() == 0) {
            System.err.println("Class DVenta.java dice: "
                    + "Ocurrio un error al insertar una venta guardar()");
            throw new SQLException();
        }
    }

    public void modificar(int id, int pedido_id, String fecha_venta, String direccion_envio, float monto_total) throws SQLException {
        String query = "UPDATE ventas SET pedido_id=?, fecha_venta=?, direccion_envio=?, monto_total=? WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, pedido_id);
        ps.setString(2, fecha_venta);
        ps.setString(3, direccion_envio);
        ps.setFloat(4, monto_total);
        ps.setInt(5, id);
        if(ps.executeUpdate() == 0) {
            System.err.println("Class DVenta.java dice: "
                    + "Ocurrio un error al modificar una venta modificar()");
            throw new SQLException();
        }
    }

    public void eliminar(int id) throws SQLException {
        String query = "DELETE FROM ventas WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);

        if(ps.executeUpdate() == 0) {
            System.err.println("Class DVenta.java dice: "
                    + "Ocurrio un error al eliminar una venta eliminar()");
            throw new SQLException();
        }
    }

    public String[] ver(int id) throws SQLException {
        String[] venta = null;
        String query = "SELECT * FROM ventas WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        ResultSet set = ps.executeQuery();
        if(set.next()) {
            venta = new String[] {
                    String.valueOf(set.getInt("id")),
                    set.getString("pedido_id"),
                    set.getString("fecha_venta"),
                    set.getString("direccion_envio"),
                    set.getString("monto_total"),

            };
        }
        return venta;
    }

    public List<String[]> listar() {
        List<String[]> ventas = new ArrayList<>();
        try {
            String query = "SELECT * FROM Ventas";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                ventas.add(new String[] {
                    rs.getString("id"),
                    rs.getString("pedido_id"),
                    rs.getString("fecha_venta"),
                    rs.getString("direccion_envio"),
                    rs.getString("monto_total"),
                });
            }
        } catch (SQLException e) {
            System.err.println("Class DVenta.java dice: "
                    + "Ocurrio un error al listar las ventas listar()");
        }
        return ventas;
    }

    public List<String []> listarGrafica() {
        List<String[]> ventas = new ArrayList<>();
        try {
            String query = """
                    SELECT\s
                        TO_CHAR(TO_DATE(fecha_venta, 'YYYY-MM-DD'), 'YYYY-MM') AS mes,\s
                        SUM(monto_total) AS total_ventas
                    FROM Ventas
                    GROUP BY TO_CHAR(TO_DATE(fecha_venta, 'YYYY-MM-DD'), 'YYYY-MM')
                    ORDER BY TO_CHAR(TO_DATE(fecha_venta, 'YYYY-MM-DD'), 'YYYY-MM');""";
            PreparedStatement ps = connection.connect().prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                ventas.add(new String[] {
                    rs.getString("mes"),
                    rs.getString("total_ventas"),
                });
            }
        } catch (SQLException e) {
            System.err.println("Class DVenta.java dice: "
                    + "Ocurrio un error al listar las ventas listar()");
        }
        return ventas;
    }

    public List<String[]> ayuda() {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar VENTA", "venta agregar [pedido_id; fecha_venta; direccion_envio; monto_total]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar VENTA", "venta modificar [venta_id; pedido_id; fecha_venta; direccion_envio; monto_total]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar VENTA", "venta eliminar [venta_id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver VENTA", "venta ver [venta_id]"});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar VENTAS", "venta mostrar"});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: Ventas", "venta ayuda"});
        return ayudas;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}
