package business;

import data.DPlanPago;
import java.sql.SQLException;
import java.util.ArrayList;

public class BPlanPago {
    private final DPlanPago dPlanPago;

    public BPlanPago() {
        dPlanPago = new DPlanPago();
    }

    public void guardar(java.util.List<String> parametros) throws SQLException {
        int ordenTrabajoId = Integer.parseInt(parametros.get(0));
        double montoTotal = Double.parseDouble(parametros.get(1));
        int numeroCuotas = Integer.parseInt(parametros.get(2));
        double montoPorCuota = Double.parseDouble(parametros.get(3));
        String estado = parametros.get(4);
        String observacion = parametros.get(5);
        dPlanPago.guardar(ordenTrabajoId, montoTotal, numeroCuotas, montoPorCuota, estado, observacion);
        dPlanPago.desconectar();
    }

    public void modificar(java.util.List<String> parametros) throws SQLException {
        int id = Integer.parseInt(parametros.get(0));
        String estado = parametros.get(1);
        String observacion = parametros.get(2);
        dPlanPago.modificar(id, estado, observacion);
        dPlanPago.desconectar();
    }

    public void eliminar(java.util.List<String> parametros) throws SQLException {
        dPlanPago.eliminar(Integer.parseInt(parametros.get(0)));
        dPlanPago.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> planes = (ArrayList<String[]>) dPlanPago.listar();
        dPlanPago.desconectar();
        return planes;
    }

    public ArrayList<String[]> ver(java.util.List<String> parametros) throws SQLException {
        ArrayList<String[]> planes = new ArrayList<>();
        planes.add(dPlanPago.ver(Integer.parseInt(parametros.get(0))));
        dPlanPago.desconectar();
        return planes;
    }

    public ArrayList<String[]> listarPagosPorPlan(java.util.List<String> parametros) throws SQLException {
        ArrayList<String[]> pagos = (ArrayList<String[]>) dPlanPago.listarPagosPorPlan(Integer.parseInt(parametros.get(0)));
        dPlanPago.desconectar();
        return pagos;
    }

    public java.util.List<String[]> ayuda() throws SQLException {
        return dPlanPago.ayuda();
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> datos = dPlanPago.listarGrafica();
        dPlanPago.desconectar();
        return datos;
    }
}
