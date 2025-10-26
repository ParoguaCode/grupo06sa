package validations;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class PromocionValidator {

    // Método para validar el ID del producto
    public static boolean validarProductoId(String productoIdStr) {
        try {
            int productoId = Integer.parseInt(productoIdStr);
            return productoId > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Método para validar nombre
    public static boolean validarNombre(String nombre) {
        return nombre != null && !nombre.trim().isEmpty() && nombre.length() <= 50;
    }

    // Método para validar la descripción
    public static boolean validarDescripcion(String descripcion) {
        return descripcion != null && !descripcion.trim().isEmpty() && descripcion.length() <= 255;
    }

    // Método para validar el descuento
    public static boolean validarDescuento(String descuentoStr) {
        try {
            float descuento = Float.parseFloat(descuentoStr);
            return descuento >= 0 && descuento <= 100;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Método para validar la fecha
    /*public static boolean validarFecha(String fecha) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false); // Para que la validación sea estricta
        try {
            sdf.parse(fecha);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }*/


    // Método para validar los parámetros de la oferta
    public static void validarParametrosOferta(List<String> parametros) {
        if (parametros.size() != 5) {
            throw new IllegalArgumentException("Número de parámetros inválido");
        }
        if (!validarProductoId(parametros.get(0))) {
            throw new IllegalArgumentException("ID de producto no válido");
        }
        if (!validarNombre(parametros.get(1))) {
            throw new IllegalArgumentException("Nombre no válido");
        }
        if (!validarDescripcion(parametros.get(2))) {
            throw new IllegalArgumentException("Descripción no válida");
        }
        if (!validarDescuento(parametros.get(3))) {
            throw new IllegalArgumentException("Descuento no válido");

        }

    }
}
