package business;

import data.DReporte;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BReporte {
    private final DReporte dReporte;

    public BReporte() {
        dReporte = new DReporte();
    }

    public void guardar(List<String> p) throws SQLException {
        int ordenId = Integer.parseInt(p.get(0));
        String fecha = p.get(1);
        String descripcion = p.get(2);
        String estado = p.get(3);
        String observaciones = p.get(4);
        dReporte.guardar(ordenId, fecha, descripcion, estado, observaciones);
        dReporte.desconectar();
    }

    public void modificar(List<String> p) throws SQLException {
        int id = Integer.parseInt(p.get(0));
        String estado = p.get(1);
        String observaciones = p.get(2);
        dReporte.modificar(id, estado, observaciones);
        dReporte.desconectar();
    }

    public void eliminar(List<String> p) throws SQLException {
        dReporte.eliminar(Integer.parseInt(p.get(0)));
        dReporte.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> datos = (ArrayList<String[]>) dReporte.listar();
        dReporte.desconectar();
        return datos;
    }

    public ArrayList<String[]> ver(List<String> p) throws SQLException {
        ArrayList<String[]> datos = new ArrayList<>();
        datos.add(dReporte.ver(Integer.parseInt(p.get(0))));
        dReporte.desconectar();
        return datos;
    }

    public List<String[]> ayuda() throws SQLException {
        return dReporte.ayuda();
    }
}