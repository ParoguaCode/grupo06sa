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
            "ID","PAGO_ID","NUMEROFACTURA","FECHAEMISION","MONTOTOTAL","DESCRIPCION","ESTADO","NROAUTORIZACION"
    };

    private final SqlConnection connection;

    public DFactura() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int pagoId, String numeroFactura, String nroAutorizacion, String descripcion) throws SQLException {
        String qcheck = "SELECT COUNT(*) FROM facturas WHERE pago_id = ? AND deleted_at IS NULL";
        PreparedStatement psc = connection.connect().prepareStatement(qcheck);
        psc.setInt(1, pagoId);
        ResultSet rsc = psc.executeQuery();
        if (rsc.next() && rsc.getInt(1) > 0) {
            throw new IllegalArgumentException("Ya se emitió factura de este pago");
        }

        double monto = 0.0;
        String qMonto = "SELECT monto FROM pagos WHERE id = ? AND deleted_at IS NULL";
        PreparedStatement psm = connection.connect().prepareStatement(qMonto);
        psm.setInt(1, pagoId);
        ResultSet rsm = psm.executeQuery();
        if (rsm.next()) {
            monto = rsm.getDouble(1);
        } else {
            throw new IllegalArgumentException("El pago especificado no existe");
        }

        String q = "INSERT INTO facturas (pago_id, numerofactura, montototal, descripcion, estado, nroautorizacion, fechaemision, created_at, updated_at) VALUES (?,?,?,?, 'Emitida', ?, CURRENT_DATE, NOW(), NOW())";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, pagoId);
        ps.setString(2, numeroFactura);
        ps.setDouble(3, monto);
        ps.setString(4, descripcion);
        ps.setString(5, nroAutorizacion);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void modificar(int id, String estado) throws SQLException {
        String q = "UPDATE facturas SET estado=?, updated_at=NOW() WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setString(1, estado);
        ps.setInt(2, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void eliminar(int id) throws SQLException {
        String q = "DELETE FROM facturas WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public List<String[]> listar() throws SQLException {
        List<String[]> facturas = new ArrayList<>();
        String q = "SELECT id, pago_id, numerofactura, fechaemision, montototal, descripcion, estado, nroautorizacion FROM facturas WHERE deleted_at IS NULL";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            String[] row = new String[HEADERS.length];
            row[0] = rs.getString("id");
            row[1] = rs.getString("pago_id");
            row[2] = rs.getString("numerofactura");
            row[3] = rs.getString("fechaemision");
            row[4] = rs.getString("montototal");
            row[5] = rs.getString("descripcion");
            row[6] = rs.getString("estado");
            row[7] = rs.getString("nroautorizacion");
            facturas.add(row);
        }
        return facturas;
    }

    public String[] ver(int id) throws SQLException {
        String[] row = null;
        String q = "SELECT id, pago_id, numerofactura, fechaemision, montototal, descripcion, estado, nroautorizacion FROM facturas WHERE id=? AND deleted_at IS NULL";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            row = new String[HEADERS.length];
            row[0] = rs.getString("id");
            row[1] = rs.getString("pago_id");
            row[2] = rs.getString("numerofactura");
            row[3] = rs.getString("fechaemision");
            row[4] = rs.getString("montototal");
            row[5] = rs.getString("descripcion");
            row[6] = rs.getString("estado");
            row[7] = rs.getString("nroautorizacion");
        }
        return row;
    }

    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar Factura", "factura agregar [pago_id; numero_factura; nro_autorizacion; descripcion]"});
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
