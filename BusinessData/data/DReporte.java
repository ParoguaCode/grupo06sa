// d:\Christian Carrion\Documents\Documentos\UAGRM\Tecno Web\Proyecto1\grupo06sa\BusinessData\data\DReporte.java
package data;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DReporte {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS = {
            "ID","ORDEN_TRABAJO_ID","FECHA_EMISION","DESCRIPCION","ESTADO","OBSERVACIONES"
    };

    private final SqlConnection connection;

    public DReporte() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int ordenId, String fechaEmision, String descripcion, String estado, String observaciones) throws SQLException {
        String q = "INSERT INTO reporte (orden_trabajo_id, fecha_emision, descripcion, estado, observaciones) VALUES (?,?,?,?,?)";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, ordenId);
        ps.setString(2, fechaEmision);
        ps.setString(3, descripcion);
        ps.setString(4, estado);
        ps.setString(5, observaciones);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void modificar(int id, String estado, String observaciones) throws SQLException {
        String q = "UPDATE reporte SET estado=?, observaciones=? WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setString(1, estado);
        ps.setString(2, observaciones);
        ps.setInt(3, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void eliminar(int id) throws SQLException {
        String q = "DELETE FROM reporte WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public List<String[]> listar() throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String q = "SELECT id, orden_trabajo_id, fecha_emision, descripcion, estado, observaciones FROM reporte";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            String[] r = new String[HEADERS.length];
            r[0] = rs.getString("id");
            r[1] = rs.getString("orden_trabajo_id");
            r[2] = rs.getString("fecha_emision");
            r[3] = rs.getString("descripcion");
            r[4] = rs.getString("estado");
            r[5] = rs.getString("observaciones");
            rows.add(r);
        }
        return rows;
    }

    public String[] ver(int id) throws SQLException {
        String[] r = null;
        String q = "SELECT id, orden_trabajo_id, fecha_emision, descripcion, estado, observaciones FROM reporte WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            r = new String[HEADERS.length];
            r[0] = rs.getString("id");
            r[1] = rs.getString("orden_trabajo_id");
            r[2] = rs.getString("fecha_emision");
            r[3] = rs.getString("descripcion");
            r[4] = rs.getString("estado");
            r[5] = rs.getString("observaciones");
        }
        return r;
    }

    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar Reporte", "reporte agregar [orden_trabajo_id; fecha_emision; descripcion; estado; observaciones]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar Reporte", "reporte modificar [reporte_id; estado; observaciones]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar Reporte", "reporte eliminar [reporte_id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver Reporte", "reporte ver [reporte_id]"});
        ayudas.add(new String[]{String.valueOf(5), "Listar Reportes", "reporte mostrar"});
        return ayudas;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}