/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

/**
 *
 * @author dchil
 */
public class DPago {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS
            = {"ID", "PLAN_PAGO_ID", "NUMERO_CUOTA", "MONTO", "FECHA_PAGO", "METODO_PAGO", "ESTADO", "REFERENCIA"};

    private final SqlConnection connection;

    public DPago() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int plan_pago_id, int numero_cuota, double monto, String fecha_pago, String metodo_pago, String estado, String referencia) throws SQLException, ParseException {
        String query = "INSERT INTO pago(plan_pago_id, numero_cuota, monto, fecha_pago, metodo_pago, estado, referencia) values(?,?,?,?,?,?,?)";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, plan_pago_id);
        ps.setInt(2, numero_cuota);
        ps.setDouble(3, monto);
        ps.setString(4, fecha_pago);
        ps.setString(5, metodo_pago);
        ps.setString(6, estado);
        ps.setString(7, referencia);
        if(ps.executeUpdate() == 0) {
            throw new SQLException();
        }
        actualizarEstadoPlanPago(plan_pago_id);
    }

    public void modificar(int id, String estado, String referencia) throws SQLException, ParseException {
        String query = "UPDATE pago SET estado=?, referencia=? WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setString(1, estado);
        ps.setString(2, referencia);
        ps.setInt(3, id);
        if(ps.executeUpdate() == 0) {
            throw new SQLException();
        }
        int planId = obtenerPlanIdPorPago(id);
        if (planId > 0) actualizarEstadoPlanPago(planId);
    }

    public void eliminar(int id) throws SQLException {
        int planId = obtenerPlanIdPorPago(id);
        String query = "DELETE FROM pago WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        if(ps.executeUpdate() == 0) {
            throw new SQLException();
        }
        if (planId > 0) actualizarEstadoPlanPago(planId);
    }

    public List<String[]> listar() throws SQLException {
        List<String[]> pagos = new ArrayList<>();
        String query = "SELECT * FROM pago";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet rs = ps.executeQuery();
        while(rs.next()) {
            String[] pago = new String[HEADERS.length];
            pago[0] = rs.getString("id");
            pago[1] = rs.getString("plan_pago_id");
            pago[2] = rs.getString("numero_cuota");
            pago[3] = rs.getString("monto");
            pago[4] = rs.getString("fecha_pago");
            pago[5] = rs.getString("metodo_pago");
            pago[6] = rs.getString("estado");
            pago[7] = rs.getString("referencia");
            pagos.add(pago);
        }
        return pagos;
    }

    public String[] ver(int id) throws SQLException {
        String[] pago = null;
        String query = "SELECT * FROM pago WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        ResultSet set = ps.executeQuery();
        if(set.next()) {
            pago = new String[] {
                    String.valueOf(set.getInt("id")),
                    set.getString("plan_pago_id"),
                    set.getString("numero_cuota"),
                    set.getString("monto"),
                    set.getString("fecha_pago"),
                    set.getString("metodo_pago"),
                    set.getString("estado"),
                    set.getString("referencia")
            };
        }
        return pago;
    }

    public List<String[]> listarGrafica() throws SQLException {
        List<String[]> pagos = new ArrayList<>();
        String query = "SELECT metodo_pago, COUNT(*) AS total_pagos FROM pago GROUP BY metodo_pago";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet rs = ps.executeQuery();
        while(rs.next()) {
            String[] pago = new String[2];
            pago[0] = rs.getString("metodo_pago");
            pago[1] = rs.getString("total_pagos");
            pagos.add(pago);
        }
        return pagos;
    }

    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar Pago", "pago agregar [plan_pago_id; numero_cuota; monto; fecha_pago; metodo_pago; estado; referencia]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar Pago", "pago modificar [pago_id; estado; referencia]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar Pago", "pago eliminar [pago_id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver Pago", "pago ver [pago_id]"});
        ayudas.add(new String[]{String.valueOf(5), "Listar Pagos", "pago mostrar"});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: Pagos", "pago ayuda"});
        return ayudas;
    }

    private int obtenerPlanIdPorPago(int pagoId) throws SQLException {
        String q = "SELECT plan_pago_id FROM pago WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(q);
        ps.setInt(1, pagoId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getInt(1);
        return -1;
    }

    private void actualizarEstadoPlanPago(int planId) throws SQLException {
        int cuotas = 0;
        String q1 = "SELECT numero_cuotas FROM planpago WHERE id=?";
        PreparedStatement ps1 = connection.connect().prepareStatement(q1);
        ps1.setInt(1, planId);
        ResultSet r1 = ps1.executeQuery();
        if (r1.next()) cuotas = r1.getInt(1);

        int pagadas = 0;
        String q2 = "SELECT COUNT(*) FROM pago WHERE plan_pago_id=? AND estado='Pagado'";
        PreparedStatement ps2 = connection.connect().prepareStatement(q2);
        ps2.setInt(1, planId);
        ResultSet r2 = ps2.executeQuery();
        if (r2.next()) pagadas = r2.getInt(1);

        int restantes = Math.max(cuotas - pagadas, 0);
        if (pagadas >= cuotas && cuotas > 0) {
            String upd = "UPDATE planpago SET estado='Completado', fecha_fin=CURRENT_DATE, observacion=? WHERE id=?";
            PreparedStatement psu = connection.connect().prepareStatement(upd);
            psu.setString(1, "Plan completado (" + pagadas + " de " + cuotas + ")");
            psu.setInt(2, planId);
            psu.executeUpdate();
        } else {
            String upd = "UPDATE planpago SET estado='Activo', observacion=? WHERE id=?";
            PreparedStatement psu = connection.connect().prepareStatement(upd);
            psu.setString(1, "Cuotas pagadas: " + pagadas + " de " + cuotas + " (restantes " + restantes + ")");
            psu.setInt(2, planId);
            psu.executeUpdate();
        }
    }

    public void desconectar() {
        connection.closeConnection();
    }
}
