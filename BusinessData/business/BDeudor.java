package business;

import data.DDeudor;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;


public class BDeudor {
    private final DDeudor dDeudor;

    public BDeudor() {
        dDeudor = new DDeudor();
    }

    public void guardar(List<String> parametros) throws SQLException, ParseException {
        dDeudor.guardar(Integer.parseInt(parametros.get(0)), Float.parseFloat(parametros.get(1)), parametros.get(2));
        dDeudor.desconectar();
    }

    public void modificar(List<String> parametros) throws SQLException {
        dDeudor.modificar(Integer.parseInt(parametros.get(0)), Integer.parseInt(parametros.get(1)), Float.parseFloat(parametros.get(2)), parametros.get(3));
        dDeudor.desconectar();
    }

    public void eliminar(List<String> parametros) throws SQLException {
        dDeudor.eliminar(Integer.parseInt(parametros.getFirst()));
        dDeudor.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> deudores = (ArrayList<String[]>) dDeudor.listar();
        dDeudor.desconectar();
        return deudores;
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> deudores = (ArrayList<String[]>) dDeudor.listarGrafica();
        dDeudor.desconectar();
        return deudores;
    }

    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> deudores = new ArrayList<>();
        deudores.add(dDeudor.ver(Integer.parseInt(parametros.getFirst())));
        dDeudor.desconectar();
        return deudores;
    }

    public ArrayList<String[]> ayuda() throws SQLException {
        return (ArrayList<String[]>) dDeudor.ayuda();
    }

}
