package business;

import data.DFactura;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BFactura {
    private final DFactura dFactura;

    public BFactura() {
        dFactura = new DFactura();
    }

    public void guardar(List<String> p) throws SQLException {
        int pagoId = Integer.parseInt(p.get(0));
        String numero = p.get(1);
        double monto = Double.parseDouble(p.get(2));
        String descripcion = p.get(3);
        String estado = p.get(4);
        String autorizacion = p.get(5);
        dFactura.guardar(pagoId, numero, monto, descripcion, estado, autorizacion);
        dFactura.desconectar();
    }

    public void modificar(List<String> p) throws SQLException {
        int id = Integer.parseInt(p.get(0));
        String estado = p.get(1);
        dFactura.modificar(id, estado);
        dFactura.desconectar();
    }

    public void eliminar(List<String> p) throws SQLException {
        dFactura.eliminar(Integer.parseInt(p.get(0)));
        dFactura.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> facturas = (ArrayList<String[]>) dFactura.listar();
        dFactura.desconectar();
        return facturas;
    }

    public ArrayList<String[]> ver(List<String> p) throws SQLException {
        ArrayList<String[]> facturas = new ArrayList<>();
        facturas.add(dFactura.ver(Integer.parseInt(p.get(0))));
        dFactura.desconectar();
        return facturas;
    }

    public List<String[]> ayuda() throws SQLException {
        return dFactura.ayuda();
    }
}