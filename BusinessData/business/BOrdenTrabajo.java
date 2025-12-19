package business;

import data.DOrdenTrabajo;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class BOrdenTrabajo {

    private final DOrdenTrabajo dOrden;

    public BOrdenTrabajo() {
        dOrden = new DOrdenTrabajo();
    }

    // GUARDAR
    public void guardar(List<String> parametros) throws SQLException, ParseException {
        if (parametros.size() < 4) {
            throw new IllegalArgumentException("Se requieren 4 parámetros: cliente_id, usuario_id, motor_id, descripcion");
        }
        dOrden.guardar(
                Integer.parseInt(parametros.get(0)),
                Integer.parseInt(parametros.get(1)),
                Integer.parseInt(parametros.get(2)),
                parametros.get(3)
        );
        dOrden.desconectar();
    }

    //  MODIFICAR
    public void modificar(List<String> parametros) throws SQLException {
        if (parametros.size() < 6) {
            throw new IllegalArgumentException("Se requieren 6 parámetros: id, cliente_id, usuario_id, motor_id, estado, descripcion");
        }
        dOrden.modificar(
                Integer.parseInt(parametros.get(0)),
                Integer.parseInt(parametros.get(1)),
                Integer.parseInt(parametros.get(2)),
                Integer.parseInt(parametros.get(3)),
                parametros.get(4),
                parametros.get(5)
        );
        dOrden.desconectar();
    }

    //  ELIMINAR
    public void eliminar(List<String> parametros) throws SQLException {
        // [id]
        dOrden.eliminar(Integer.parseInt(parametros.get(0)));
        dOrden.desconectar();
    }

    // LISTAR
    public ArrayList<String[]> listar() throws SQLException {
        ArrayList<String[]> raw = (ArrayList<String[]>) dOrden.listar();
        ArrayList<String[]> ordenes = new ArrayList<>();

        if (raw != null) {
            for (String[] row : raw) {
                if (row == null) continue;
                // índices según DOrdenTrabajo.HEADERS: 0=id,1=cliente_id,2=mecanico_id,3=estado,4=fecha_inicio,5=fecha_fin,...
                String estado = row.length > 3 ? row[3] : null;
                String fechaFin = row.length > 5 ? row[5] : null;

                if ((fechaFin == null || fechaFin.trim().isEmpty() || "null".equalsIgnoreCase(fechaFin))
                        && (estado != null && !"terminado".equalsIgnoreCase(estado))) {
                    String marcador;
                    if ("pendiente".equalsIgnoreCase(estado)) marcador = "Pendiente";
                    else if ("aprobado".equalsIgnoreCase(estado)) marcador = "Aprobado";
                    else if ("proceso".equalsIgnoreCase(estado)) marcador = "En proceso";
                    else marcador = "";

                    if (row.length > 5) row[5] = marcador;
                }

                ordenes.add(row);
            }
        }

        dOrden.desconectar();
        return ordenes;
    }

    //  VER
    public ArrayList<String[]> ver(List<String> parametros) throws SQLException {
        ArrayList<String[]> orden = new ArrayList<>();
        String[] raw = dOrden.ver(Integer.parseInt(parametros.get(0)));

        if (raw != null) {
            String estado = raw.length > 3 ? raw[3] : null;
            String fechaFin = raw.length > 5 ? raw[5] : null;

            if ((fechaFin == null || fechaFin.trim().isEmpty() || "null".equalsIgnoreCase(fechaFin))
                    && (estado != null && !"terminado".equalsIgnoreCase(estado))) {
                String marcador;
                if ("pendiente".equalsIgnoreCase(estado)) marcador = "Pendiente";
                else if ("aprobado".equalsIgnoreCase(estado)) marcador = "Aprobado";
                else if ("proceso".equalsIgnoreCase(estado)) marcador = "En proceso";
                else marcador = "";

                if (raw.length > 5) raw[5] = marcador;
            }
        }

        orden.add(raw);
        dOrden.desconectar();
        return orden;
    }

    // ACTUALIZAR TOTAL
    public void actualizarTotal(List<String> parametros) throws SQLException {
        // [orden_id]
        dOrden.actualizarTotal(Integer.parseInt(parametros.get(0)));
        dOrden.desconectar();
    }

    // LISTAR GRÁFICA
    public ArrayList<String[]> listarGrafica() throws SQLException {
        ArrayList<String[]> estadisticas = (ArrayList<String[]>) dOrden.listarGrafica();
        dOrden.desconectar();
        return estadisticas;
    }

    public ArrayList<String[]> listarGraficaIngresosPorMecanico() throws SQLException {
        ArrayList<String[]> datos = (ArrayList<String[]>) dOrden.listarGraficaIngresosPorMecanico();
        dOrden.desconectar();
        return datos;
    }

    public ArrayList<String[]> listarGraficaIngresosPorMes() throws SQLException {
        ArrayList<String[]> datos = (ArrayList<String[]>) dOrden.listarGraficaIngresosPorMes();
        dOrden.desconectar();
        return datos;
    }

    // AYUDA
    public List<String[]> ayuda() throws SQLException {
        List<String[]> ayudas = new ArrayList<>();
        int i = 1;

        ayudas.add(new String[]{String.valueOf(i++), "Registrar Orden", 
            "ordentrabajo agregar [cliente_id; usuario_id; motor_id; descripcion]"});
        
        ayudas.add(new String[]{String.valueOf(i++), "Modificar Orden", 
            "ordentrabajo modificar [orden_id; cliente_id; usuario_id; motor_id; estado; descripcion]"});
        
        ayudas.add(new String[]{String.valueOf(i++), "Eliminar Orden", 
            "ordentrabajo eliminar [orden_id]"});
        
        ayudas.add(new String[]{String.valueOf(i++), "Ver Orden", 
            "ordentrabajo ver [orden_id]"});
        
        ayudas.add(new String[]{String.valueOf(i++), "Listar Órdenes", 
            "ordentrabajo mostrar"});
        
        ayudas.add(new String[]{String.valueOf(i++), "Ver Estadísticas", 
            "ordentrabajo reporte"});
        
        ayudas.add(new String[]{String.valueOf(i++), "Ver Comandos", 
            "ordentrabajo ayuda"});

        ayudas.add(new String[]{String.valueOf(i), "Estados válidos", 
            "pendiente, aprobado, proceso, terminado"});

        return ayudas;
    }
}
