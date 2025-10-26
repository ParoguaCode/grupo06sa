package business;

import data.DVenta;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;


public class BVenta {
    private final DVenta dVenta;

    public BVenta() {
        dVenta = new DVenta();
    }

    public void guardar(List<String> parametros) throws SQLException, ParseException {
        dVenta.guardar(Integer.parseInt(parametros.get(0)), parametros.get(1), parametros.get(2), Float.parseFloat(parametros.get(3)));
        dVenta.desconectar();
    }

    public void modificar(List<String> parametros) throws SQLException, ParseException {
        dVenta.modificar(Integer.parseInt(parametros.get(0)), Integer.parseInt(parametros.get(1)), parametros.get(2), parametros.get(3), Float.parseFloat(parametros.get(4)));
        dVenta.desconectar();
    }

    public void eliminar(List<String> parametros) throws SQLException {
        dVenta.eliminar(Integer.parseInt(parametros.getFirst()));
        dVenta.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> ventas = (ArrayList<String[]>) dVenta.listar();
        dVenta.desconectar();
        return ventas;
    }

    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> ventas = new ArrayList<>();
        ventas.add(dVenta.ver(Integer.parseInt(parametros.getFirst())));
        dVenta.desconectar();
        return ventas;
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        return (ArrayList<String[]>) dVenta.listarGrafica();
    }

    public ArrayList<String[]> ayuda() throws SQLException {
        return (ArrayList<String[]>) dVenta.ayuda();
    }
}
