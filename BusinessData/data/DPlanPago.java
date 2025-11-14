// d:\Christian Carrion\Documents\Documentos\UAGRM\Tecno Web\Proyecto1\grupo06sa\BusinessData\data\DPlanPago.java
package data;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DPlanPago {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS = {
            "ID", "ORDEN_TRABAJO_ID", "MONTO_TOTAL", "NUMERO_CUOTAS",
            "MONTO_POR_CUOTA", "FECHA_INICIO", "FECHA_FIN", "ESTADO", "OBSERVACION"
    };

    private final SqlConnection connection;

    public DPlanPago() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int ordenTrabajoId, double montoTotal, int numeroCuotas, double montoPorCuota,
                        String fechaInicio, String fechaFin, String estado, String observacion) throws SQLException {
        String query = "INSERT INTO planpago (orden_trabajo_id, monto_total, numero_cuotas, monto_por_cuota, fecha_inicio, fecha_fin, estado, observacion) " +
                "VALUES (?,?,?,?,?,?,?,?)";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, ordenTrabajoId);
        ps.setDouble(2, montoTotal);
        ps.setInt(3, numeroCuotas);
        ps.setDouble(4, montoPorCuota);
        ps.setString(5, fechaInicio);
        ps.setString(6, fechaFin);
        ps.setString(7, estado);
        ps.setString(8, observacion);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void modificar(int id, String estado, String observacion) throws SQLException {
        String query = "UPDATE planpago SET estado=?, observacion=? WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setString(1, estado);
        ps.setString(2, observacion);
        ps.setInt(3, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void eliminar(int id) throws SQLException {
        String query = "DELETE FROM planpago WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public List<String[]> listar() throws SQLException {
        List<String[]> planes = new ArrayList<>();
        String query = "SELECT id, orden_trabajo_id, monto_total, numero_cuotas, " +
                "monto_por_cuota, fecha_inicio, fecha_fin, estado, observacion FROM planpago";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            String[] row = new String[HEADERS.length];
            row[0] = rs.getString("id");
            row[1] = rs.getString("orden_trabajo_id");
            row[2] = rs.getString("monto_total");
            row[3] = rs.getString("numero_cuotas");
            row[4] = rs.getString("monto_por_cuota");
            row[5] = rs.getString("fecha_inicio");
            row[6] = rs.getString("fecha_fin");
            row[7] = rs.getString("estado");
            row[8] = rs.getString("observacion");
            planes.add(row);
        }
        return planes;
    }

    public String[] ver(int id) throws SQLException {
        String[] row = null;
        String query = "SELECT id, orden_trabajo_id, monto_total, numero_cuotas, monto_por_cuota, fecha_inicio, fecha_fin, estado, observacion FROM planpago WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            row = new String[HEADERS.length];
            row[0] = rs.getString("id");
            row[1] = rs.getString("orden_trabajo_id");
            row[2] = rs.getString("monto_total");
            row[3] = rs.getString("numero_cuotas");
            row[4] = rs.getString("monto_por_cuota");
            row[5] = rs.getString("fecha_inicio");
            row[6] = rs.getString("fecha_fin");
            row[7] = rs.getString("estado");
            row[8] = rs.getString("observacion");
        }
        return row;
    }

    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayuda = new ArrayList<>();
        ayuda.add(new String[]{String.valueOf(1), "Registrar PlanPago", "planpago agregar [orden_trabajo_id; monto_total; numero_cuotas; monto_por_cuota; fecha_inicio; fecha_fin; estado; observacion]"});
        ayuda.add(new String[]{String.valueOf(2), "Editar PlanPago", "planpago modificar [plan_id; estado; observacion]"});
        ayuda.add(new String[]{String.valueOf(3), "Eliminar PlanPago", "planpago eliminar [plan_id]"});
        ayuda.add(new String[]{String.valueOf(4), "Ver PlanPago", "planpago ver [plan_id]"});
        ayuda.add(new String[]{String.valueOf(5), "Mostrar PlanesPago", "planpago mostrar"});
        return ayuda;
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> datos = new ArrayList<>();
        String query = "SELECT estado, COUNT(*) AS cantidad FROM planpago GROUP BY estado ORDER BY estado";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            datos.add(new String[]{rs.getString("estado"), rs.getString("cantidad")});
        }
        return datos;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}