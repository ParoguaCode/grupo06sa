/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business;

import data.DPago;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author dchil
 */
public class BPago {
    private final DPago dPago;
    
    public BPago() {
        dPago = new DPago();
    }
    
    public void guardar(List<String> parametros) throws SQLException, ParseException {
        int planPagoId = Integer.parseInt(parametros.get(0));
        int numeroCuota = Integer.parseInt(parametros.get(1));
        double monto = Double.parseDouble(parametros.get(2));
        String fechaPago = parametros.get(3);
        String metodoPago = parametros.get(4);
        String estado = parametros.get(5);
        String referencia = parametros.get(6);
        dPago.guardar(planPagoId, numeroCuota, monto, fechaPago, metodoPago, estado, referencia);
        dPago.desconectar();
    }

    public void modificar(List<String> parametros) throws SQLException, ParseException {
        int id = Integer.parseInt(parametros.get(0));
        String estado = parametros.get(1);
        String referencia = parametros.get(2);
        dPago.modificar(id, estado, referencia);
        dPago.desconectar();
    }

    public void eliminar(List<String> parametros) throws SQLException {
        dPago.eliminar(Integer.parseInt(parametros.getFirst()));
        dPago.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> pagos = (ArrayList<String[]>) dPago.listar();
        dPago.desconectar();
        return pagos;
    }

    public ArrayList<String[]> listarGrafica() throws SQLException{
        ArrayList<String[]> pagos =  (ArrayList<String[]>) dPago.listarGrafica();
        dPago.desconectar();
        return pagos;
    }

    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> pagos = new ArrayList<>();
        pagos.add(dPago.ver(Integer.parseInt(parametros.getFirst())));
        dPago.desconectar();
        return pagos;
    }


    public List<String[]> ayuda() throws SQLException {
        return (List<String[]>) dPago.ayuda();
    }
}
