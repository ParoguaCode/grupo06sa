package validations;

import java.util.List;

public class ServicioValidator {

    public static boolean validarNombre(String nombre) {
        return nombre != null && !nombre.trim().isEmpty() && nombre.length() <= 100;
    }

    public static boolean validarDescripcion(String descripcion) {
        return descripcion == null || descripcion.length() <= 65535;
    }

    public static boolean validarCosto(String costoStr) {
        try {
            double c = Double.parseDouble(costoStr);
            return c >= 0 && c <= 1000000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static void validarParametrosServicio(List<String> parametros) {
        if (parametros == null || parametros.size() != 3) {
            throw new IllegalArgumentException("Se requieren 3 parámetros: [nombre; descripcion; costo]");
        }
        if (!validarNombre(parametros.get(0))) {
            throw new IllegalArgumentException("Nombre de servicio inválido");
        }
        if (!validarDescripcion(parametros.get(1))) {
            throw new IllegalArgumentException("Descripción demasiado larga");
        }
        if (!validarCosto(parametros.get(2))) {
            throw new IllegalArgumentException("Costo inválido");
        }
    }
}
