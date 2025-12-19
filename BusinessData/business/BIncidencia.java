package business;

import data.DIncidencia;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BIncidencia {

    private final DIncidencia dIncidencia;

    public BIncidencia() {
        dIncidencia = new DIncidencia();
    }

    // GUARDAR
    public void guardar(List<String> parametros) throws SQLException {
        dIncidencia.guardar(
                Integer.parseInt(parametros.get(0)),
                parametros.get(1),
                parametros.get(2)
        );
        dIncidencia.desconectar();
    }

    // MODIFICAR
    public void modificar(List<String> parametros) throws SQLException {
        dIncidencia.modificar(
                Integer.parseInt(parametros.get(0)),
                parametros.get(1),
                parametros.get(2)
        );
        dIncidencia.desconectar();
    }

    // ELIMINAR
    public void eliminar(List<String> parametros) throws SQLException {
        // [id]
        dIncidencia.eliminar(Integer.parseInt(parametros.get(0)));
        dIncidencia.desconectar();
    }

    // LISTAR TODAS
    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> incidencias = (ArrayList<String[]>) dIncidencia.listar();
        dIncidencia.desconectar();
        return incidencias;
    }

    // LISTAR POR ORDEN
    public ArrayList<String[]> listarPorOrden(List<String> parametros) throws SQLException {
        // [orden_id]
        ArrayList<String[]> incidencias = (ArrayList<String[]>) dIncidencia.listarPorOrden(Integer.parseInt(parametros.get(0)));
        dIncidencia.desconectar();
        return incidencias;
    }

    // VER
    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> incidencia = new ArrayList<>();
        incidencia.add(dIncidencia.ver(Integer.parseInt(parametros.get(0))));
        dIncidencia.desconectar();
        return incidencia;
    }

    public Object ayuda() {
        List<String[]> r = null;
        try {
            r = dIncidencia.ayuda();
        } catch (SQLException e) {
            return null;
        } finally {
            dIncidencia.desconectar();
        }
        return r;
    }
}
