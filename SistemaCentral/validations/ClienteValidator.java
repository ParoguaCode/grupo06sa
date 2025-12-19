package validations;

import java.util.List;

public class ClienteValidator {

    public static boolean validarNombre(String nombre) {
        return nombre != null && !nombre.trim().isEmpty() && nombre.length() <= 100;
    }

    public static boolean validarTelefono(String telefono) {
        String patronTelefono = "^[0-9]{1,15}$";
        return telefono != null && telefono.matches(patronTelefono);
    }

    public static void validarParametrosCliente(List<String> parametros) {
        if (parametros.size() != 2) {
            throw new IllegalArgumentException("Se requieren exactamente 2 parámetros: nombre y telefono.");
        }
        if (!validarNombre(parametros.get(0))) {
            throw new IllegalArgumentException("El nombre del cliente no es válido.");
        }
        if (!validarTelefono(parametros.get(1))) {
            throw new IllegalArgumentException("El teléfono del cliente no es válido.");
        }
    }
}

