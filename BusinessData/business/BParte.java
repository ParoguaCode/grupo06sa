package business;

import data.DParte;
import validations.ParteValidator;

import java.sql.SQLException;

import java.util.List;

import java.util.ArrayList;

public class BParte {
    private final DParte dParte;
    private final ParteValidator validator;
    public BParte() {
        dParte = new DParte();
        validator = new ParteValidator();
    }

    public void guardar(List<String> parametros) throws SQLException {
        ParteValidator.validarParametrosParte(parametros);
        int motorId = Integer.parseInt(parametros.get(0));
        String nombre = parametros.get(1);
        try {
            dParte.guardar(motorId, nombre);
        } finally {
            dParte.desconectar();
        }
    }

    public void modificar(List<String> parametros) throws SQLException {
        // parametros: [parte_id, motor_id, nombre]
        int parteId = Integer.parseInt(parametros.get(0));
        int motorId = Integer.parseInt(parametros.get(1));
        String nombre = parametros.get(2);
        dParte.modificar(parteId, motorId, nombre);
        dParte.desconectar();
    }

    public void eliminar(List<String> parametros) throws SQLException {
        dParte.eliminar(Integer.parseInt(parametros.get(0)));
        dParte.desconectar();
    }

    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> partes = (ArrayList<String[]>) dParte.listar();
        dParte.desconectar();
        return partes;
    }

    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> partes = new ArrayList<>();
        partes.add(dParte.ver(Integer.parseInt(parametros.get(0))));
        dParte.desconectar();
        return partes;
    }

    public List<String[]> ayuda() throws SQLException {
        return dParte.ayuda();
    }
    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> partes = dParte.listarGrafica();
        dParte.desconectar();
        return partes;
    }

}
