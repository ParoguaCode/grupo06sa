package data;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DFactura {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS = {
            "ID","PAGO_ID","NUMERO_FACTURA","FECHA_EMISION","MONTO_TOTAL","DESCRIPCION","ESTADO","NRO_AUTORIZACION"
    };

    private final SqlConnection connection;

    public DFactura() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int pagoId, String numero, double monto, String descripcion, String estado, String autorizacion) throws SQLException {
        String q = "INSERT INTO factura (pago_id, numero_factura, monto_total, descripcion, estado, nro_autorizacion) VALUES (?,?,?,?,?,?)";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, pagoId);
        ps.setString(2, numero);
        ps.setDouble(3, monto);
        ps.setString(4, descripcion);
        ps.setString(5, estado);
        ps.setString(6, autorizacion);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void modificar(int id, String estado) throws SQLException {
        String q = "UPDATE factura SET estado=? WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setString(1, estado);
        ps.setInt(2, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void eliminar(int id) throws SQLException {
        String q = "DELETE FROM factura WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public List<String[]> listar() throws SQLException {
        List<String[]> facturas = new ArrayList<>();
        String q = "SELECT id, pago_id, numero_factura, fecha_emision, monto_total, descripcion, estado, nro_autorizacion FROM factura";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            String[] row = new String[HEADERS.length];
            row[0] = rs.getString("id");
            row[1] = rs.getString("pago_id");
            row[2] = rs.getString("numero_factura");
            row[3] = rs.getString("fecha_emision");
            row[4] = rs.getString("monto_total");
            row[5] = rs.getString("descripcion");
            row[6] = rs.getString("estado");
            row[7] = rs.getString("nro_autorizacion");
            facturas.add(row);
        }
        return facturas;
    }

    public String[] ver(int id) throws SQLException {
        String[] row = null;
        String q = "SELECT id, pago_id, numero_factura, fecha_emision, monto_total, descripcion, estado, nro_autorizacion FROM factura WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            row = new String[HEADERS.length];
            row[0] = rs.getString("id");
            row[1] = rs.getString("pago_id");
            row[2] = rs.getString("numero_factura");
            row[3] = rs.getString("fecha_emision");
            row[4] = rs.getString("monto_total");
            row[5] = rs.getString("descripcion");
            row[6] = rs.getString("estado");
            row[7] = rs.getString("nro_autorizacion");
        }
        return row;
    }

    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar Factura", "factura agregar [pago_id; numero_factura; monto_total; descripcion; estado; nro_autorizacion]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar Factura", "factura modificar [factura_id; estado]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar Factura", "factura eliminar [factura_id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver Factura", "factura ver [factura_id]"});
        ayudas.add(new String[]{String.valueOf(5), "Listar Facturas", "factura mostrar"});
        return ayudas;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}