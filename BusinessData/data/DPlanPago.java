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
                        String estado, String observacion) throws SQLException {
        String query = "INSERT INTO plan_pagos (orden_trabajo_id, montototal, numerocuotas, montoporcuota, fechainicio, fechafin, estado, observacion, created_at, updated_at) " +
                "VALUES (?,?,?,?, CURRENT_DATE, NULL, ?, ?, NOW(), NOW())";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, ordenTrabajoId);
        ps.setDouble(2, montoTotal);
        ps.setInt(3, numeroCuotas);
        ps.setDouble(4, montoPorCuota);
        ps.setString(5, estado);
        ps.setString(6, observacion);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void modificar(int id, String estado, String observacion) throws SQLException {
        String query = "UPDATE plan_pagos SET estado=?, observacion=?, fechafin = CASE WHEN ? = 'Completado' THEN CURRENT_DATE ELSE fechafin END, updated_at=NOW() WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setString(1, estado);
        ps.setString(2, observacion);
        ps.setString(3, estado);
        ps.setInt(4, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public void eliminar(int id) throws SQLException {
        String query = "DELETE FROM plan_pagos WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        if (ps.executeUpdate() == 0) throw new SQLException();
    }

    public List<String[]> listar() throws SQLException {
        List<String[]> planes = new ArrayList<>();
        String query = "SELECT id, orden_trabajo_id, montototal, numerocuotas, " +
                "montoporcuota, fechainicio, fechafin, estado, observacion FROM plan_pagos WHERE deleted_at IS NULL";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            String[] row = new String[HEADERS.length];
            row[0] = rs.getString("id");
            row[1] = rs.getString("orden_trabajo_id");
            row[2] = rs.getString("montototal");
            row[3] = rs.getString("numerocuotas");
            row[4] = rs.getString("montoporcuota");
            row[5] = rs.getString("fechainicio");
            row[6] = rs.getString("fechafin");
            row[7] = rs.getString("estado");
            row[8] = rs.getString("observacion");
            planes.add(row);
        }
        return planes;
    }

    public String[] ver(int id) throws SQLException {
        String[] row = null;
        String query = "SELECT id, orden_trabajo_id, montototal, numerocuotas, montoporcuota, fechainicio, fechafin, estado, observacion FROM plan_pagos WHERE id=? AND deleted_at IS NULL";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            row = new String[HEADERS.length];
            row[0] = rs.getString("id");
            row[1] = rs.getString("orden_trabajo_id");
            row[2] = rs.getString("montototal");
            row[3] = rs.getString("numerocuotas");
            row[4] = rs.getString("montoporcuota");
            row[5] = rs.getString("fechainicio");
            row[6] = rs.getString("fechafin");
            row[7] = rs.getString("estado");
            row[8] = rs.getString("observacion");
        }
        return row;
    }

    public List<String[]> listarPagosPorPlan(int planId) throws SQLException {
        List<String[]> pagos = new ArrayList<>();
        String query = "SELECT id, plan_pago_id, numerocuota, monto, fechapago, metodopago, estado, referencia FROM pagos WHERE plan_pago_id=? AND deleted_at IS NULL ORDER BY numerocuota ASC";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, planId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            String[] row = new String[8];
            row[0] = rs.getString("id");
            row[1] = rs.getString("plan_pago_id");
            row[2] = rs.getString("numerocuota");
            row[3] = rs.getString("monto");
            row[4] = rs.getString("fechapago");
            row[5] = rs.getString("metodopago");
            row[6] = rs.getString("estado");
            row[7] = rs.getString("referencia");
            pagos.add(row);
        }
        return pagos;
    }

    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayuda = new ArrayList<>();
        ayuda.add(new String[]{String.valueOf(1), "Registrar PlanPago", "planpago agregar [orden_trabajo_id; monto_total; numero_cuotas; monto_por_cuota; estado; observacion]"});
        ayuda.add(new String[]{String.valueOf(2), "Editar PlanPago", "planpago modificar [plan_id; estado; observacion]"});
        ayuda.add(new String[]{String.valueOf(3), "Eliminar PlanPago", "planpago eliminar [plan_id]"});
        ayuda.add(new String[]{String.valueOf(4), "Ver PlanPago", "planpago ver [plan_id]"});
        ayuda.add(new String[]{String.valueOf(5), "Mostrar PlanesPago", "planpago mostrar"});
        return ayuda;
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> datos = new ArrayList<>();
        String query = "SELECT estado, COUNT(*) AS cantidad FROM plan_pagos WHERE deleted_at IS NULL GROUP BY estado ORDER BY estado";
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
