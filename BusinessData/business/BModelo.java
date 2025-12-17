package business;

import data.DModelo;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class BModelo {
    private final DModelo dModelo;

    public BModelo() {
        dModelo = new DModelo();
    }

    public void guardar(List<String> parametros) throws SQLException, ParseException {
        try {
            dModelo.guardar(parametros.get(0));
        } finally {
            dModelo.desconectar();
        }
    }

    public void modificar(List<String> parametros) throws SQLException, ParseException {
        dModelo.modificar(Integer.parseInt(parametros.get(0)), parametros.get(1));
        dModelo.desconectar();
    }

    public void eliminar(List<String> parametros) throws SQLException {
        dModelo.eliminar(Integer.parseInt(parametros.get(0)));
        dModelo.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> modelos = (ArrayList<String[]>) dModelo.listar();
        dModelo.desconectar();
        return modelos;
    }

    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> modelos = new ArrayList<>();
        modelos.add(dModelo.ver(Integer.parseInt(parametros.get(0))));
        dModelo.desconectar();
        return modelos;
    }

    public List<String[]> ayuda() throws SQLException {
        return dModelo.ayuda();
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> modelos = dModelo.listarGrafica();
        dModelo.desconectar();
        return modelos;
    }

}
