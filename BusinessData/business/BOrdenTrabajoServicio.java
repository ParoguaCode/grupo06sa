package business;

import data.DOrdenTrabajoServicio;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BOrdenTrabajoServicio {
    private final DOrdenTrabajoServicio d;

    public BOrdenTrabajoServicio() {
        d = new DOrdenTrabajoServicio();
    }

    public void guardar(List<String> p) throws SQLException {
        d.guardar(
                Integer.parseInt(p.get(0)),
                Integer.parseInt(p.get(1)),
                Integer.parseInt(p.get(2)),
                Double.parseDouble(p.get(3))
        );
        d.desconectar();
    }

    public void modificar(List<String> p) throws SQLException {
        d.modificar(
                Integer.parseInt(p.get(0)),
                Integer.parseInt(p.get(1)),
                Integer.parseInt(p.get(2)),
                Integer.parseInt(p.get(3)),
                Double.parseDouble(p.get(4))
        );
        d.desconectar();
    }

    public void eliminar(List<String> p) throws SQLException {
        d.eliminar(Integer.parseInt(p.get(0)));
        d.desconectar();
    }

    public ArrayList<String[]> listar() {
        ArrayList<String[]> r = (ArrayList<String[]>) d.listar();
        d.desconectar();
        return r;
    }

    public ArrayList<String[]> listarPorOrden(List<String> p) {
        ArrayList<String[]> r = (ArrayList<String[]>) d.listarPorOrden(Integer.parseInt(p.get(0)));
        d.desconectar();
        return r;
    }

    public ArrayList<String[]> ver(List<String> p) {
        ArrayList<String[]> r = new ArrayList<>();
        r.add(d.ver(Integer.parseInt(p.get(0))));
        d.desconectar();
        return r;
    }

    public List<String[]> ayuda() {
        List<String[]> r = d.ayuda();
        d.desconectar();
        return r;
    }
}
