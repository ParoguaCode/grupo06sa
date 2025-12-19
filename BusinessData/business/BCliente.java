package business;

import data.DCliente;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class BCliente {
    private final DCliente dCliente;

    public BCliente() {
        dCliente = new DCliente();
    }

    public void guardar(List<String> parametros) throws SQLException, ParseException {
        try {
            dCliente.guardar(parametros.get(0), parametros.get(1));
        } finally {
            dCliente.desconectar();
        }
    }

    public void modificar(List<String> parametros) throws SQLException, ParseException {
        dCliente.modificar(Integer.parseInt(parametros.get(0)), parametros.get(1), parametros.get(2));
        dCliente.desconectar();
    }

    public void eliminar(List<String> parametros) throws SQLException {
        dCliente.eliminar(Integer.parseInt(parametros.getFirst()));
        dCliente.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> clientes = (ArrayList<String[]>) dCliente.listar();
        dCliente.desconectar();
        return clientes;
    }

    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> clientes = new ArrayList<>();
        clientes.add(dCliente.ver(Integer.parseInt(parametros.getFirst())));
        dCliente.desconectar();
        return clientes;
    }

    public List<String[]> ayuda() throws SQLException {
        return dCliente.ayuda();
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> clientes = dCliente.listarGrafica();
        dCliente.desconectar();
        return clientes;
    }
}

