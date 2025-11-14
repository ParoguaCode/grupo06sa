package validations;

import java.util.List;

public class ModeloValidator {
    // Método para validar el nombre del modelo
    public static boolean validarNombre(String nombre) {
        return nombre != null && !nombre.trim().isEmpty() && nombre.length() <= 100;
    }
    //Metodo para validar los parametros del modelo (como lista)
    public static void validarParametrosModelo(List<String> parametros) {
        //verificamos que el numero de parametros sea 1
        if (parametros.size() != 1) {
            throw new IllegalArgumentException("El modelo debe tener exactamente un parámetro.");
        }

        //validar cada parametro
        if (!validarNombre(parametros.get(0))) {
            throw new IllegalArgumentException("Nombre del modelo no válido");
        }

    }
}
