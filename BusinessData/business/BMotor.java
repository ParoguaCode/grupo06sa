package business;

import data.DMotor;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class BMotor {

    private final DMotor dMotor;

    public BMotor() {
        dMotor = new DMotor();
    }
    public void guardar(List<String> parametros) throws SQLException, ParseException {
        dMotor.guardar(Integer.parseInt(parametros.getFirst()), Integer.parseInt(parametros.get(1)), parametros.get(2),Integer.parseInt(parametros.get(3)),
                parametros.get(4));
        dMotor.desconectar();
    }

    public void modificar(List<String> parametros) throws SQLException, ParseException {
        dMotor.modificar(Integer.parseInt(parametros.get(0)), Integer.parseInt(parametros.get(1)),Integer.parseInt(parametros.get(2)), parametros.get(3), Integer.parseInt(parametros.get(4)),
                parametros.get(5));
        dMotor.desconectar();
    }

    public void eliminar(List<String> parametros) throws SQLException {
        dMotor.eliminar(Integer.parseInt(parametros.getFirst()));
        dMotor.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> motores = (ArrayList<String[]>) dMotor.listar();
        dMotor.desconectar();
        return motores;
    }

    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> motores = new ArrayList<>();
        motores.add(dMotor.ver(Integer.parseInt(parametros.getFirst())));
        dMotor.desconectar();
        return motores;
    }

    public List<String[]> ayuda() throws SQLException {
        return dMotor.ayuda();
    }

    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> motores = dMotor.listarGrafica();
        dMotor.desconectar();
        return motores;
    }

}
