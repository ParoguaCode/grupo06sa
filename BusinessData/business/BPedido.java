package business;

import data.DPedido;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class BPedido {
    private final DPedido dPedido;

    public BPedido() {
        dPedido = new DPedido();
    }

    public void guardar(List<String> parametros) throws SQLException, ParseException {
        dPedido.guardar(Integer.parseInt(parametros.get(0)), Integer.parseInt(parametros.get(1)), Integer.parseInt(parametros.get(2)), parametros.get(3), parametros.get(4));
        dPedido.desconectar();
    }

    public void modificar(List<String> parametros) throws SQLException {
        dPedido.modificar(Integer.parseInt(parametros.get(0)), Integer.parseInt(parametros.get(1)), Integer.parseInt(parametros.get(2)), Integer.parseInt(parametros.get(3)), parametros.get(4), parametros.get(5));
        dPedido.desconectar();
    }

    public void eliminar(List<String> parametros) throws SQLException {
        dPedido.eliminar(Integer.parseInt(parametros.getFirst()));
        dPedido.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> pedidos = (ArrayList<String[]>) dPedido.listar();
        dPedido.desconectar();
        return pedidos;
    }

    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> pedidos = new ArrayList<>();
        pedidos.add(dPedido.ver(Integer.parseInt(parametros.getFirst())));
        dPedido.desconectar();
        return pedidos;
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> pedidos = (ArrayList<String[]>) dPedido.listarGrafica();
        dPedido.desconectar();
        return pedidos;
    }

    public ArrayList<String[]> ayuda() throws SQLException {
        return (ArrayList<String[]>) dPedido.ayuda();
    }
}
