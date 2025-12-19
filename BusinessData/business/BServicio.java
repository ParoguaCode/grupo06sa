package business;

import data.DServicio;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BServicio {

    private final DServicio dServicio;

    public BServicio() {
        dServicio = new DServicio();
    }

    // GUARDAR
    public void guardar(List<String> parametros) throws SQLException {
        dServicio.guardar(
                parametros.get(0),
                parametros.get(1),
                Double.parseDouble(parametros.get(2))
        );
        dServicio.desconectar();
    }

    //  MODIFICAR
    public void modificar(List<String> parametros) throws SQLException {
        dServicio.modificar(
                Integer.parseInt(parametros.get(0)),
                parametros.get(1),
                parametros.get(2),
                Double.parseDouble(parametros.get(3))
        );
        dServicio.desconectar();
    }

    //  ELIMINAR
    public void eliminar(List<String> parametros) throws SQLException {
        // [id]
        dServicio.eliminar(Integer.parseInt(parametros.get(0)));
        dServicio.desconectar();
    }

    // LISTAR
    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> servicios = (ArrayList<String[]>) dServicio.listar();
        dServicio.desconectar();
        return servicios;
    }

    

    // VER
    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> servicio = new ArrayList<>();
        servicio.add(dServicio.ver(Integer.parseInt(parametros.get(0))));
        dServicio.desconectar();
        return servicio;
    }

    public ArrayList<String[]> listarGrafica() {
        return null;
    }

    public Object ayuda() {
        return null;
    }
}
