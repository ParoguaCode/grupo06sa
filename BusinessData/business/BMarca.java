package business;

import data.DMarca;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class BMarca {
    private final DMarca dMarca;

    public BMarca() {
        dMarca = new DMarca();
    }

    public void guardar(List<String> parametros) throws SQLException, ParseException {
        try {
            dMarca.guardar(parametros.get(0));
        } finally {
            dMarca.desconectar();
        }
    }

    public void modificar(List<String> parametros) throws SQLException, ParseException {
        dMarca.modificar(Integer.parseInt(parametros.get(0)), parametros.get(1));
        dMarca.desconectar();
    }

    public void eliminar(List<String> parametros) throws SQLException {
        dMarca.eliminar(Integer.parseInt(parametros.getFirst()));
        dMarca.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> marcas = (ArrayList<String[]>) dMarca.listar();
        dMarca.desconectar();
        return marcas;
    }

    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> marcas = new ArrayList<>();
        marcas.add(dMarca.ver(Integer.parseInt(parametros.getFirst())));
        dMarca.desconectar();
        return marcas;
    }

    public List<String[]> ayuda() throws SQLException {
        return dMarca.ayuda();
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> marcas = dMarca.listarGrafica();
        dMarca.desconectar();
        return marcas;
    }

}
