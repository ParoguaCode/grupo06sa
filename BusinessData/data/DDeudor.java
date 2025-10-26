package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import io.github.cdimascio.dotenv.Dotenv;
import postgresqlconnection.SqlConnection;

public class DDeudor {
    Dotenv dotenv = Dotenv.configure().load();
    String dbUser = dotenv.get("DB_USER");
    String dbPassword = dotenv.get("DB_PASSWORD");
    String dbHost = dotenv.get("DB_HOST");
    String dbPort = dotenv.get("DB_PORT");
    String dbName = dotenv.get("DB_NAME");

    public static final String[] HEADERS
            = {"ID", "USUARIO_ID", "DEUDA", "FECHA"};

    private final SqlConnection connection;

    public DDeudor() {
        connection = new SqlConnection(dbUser, dbPassword, dbHost, dbPort, dbName);
    }

    public void guardar(int usuario_id, float deuda, String fecha_deuda) throws SQLException, ParseException {

        String query = "INSERT INTO deudores(usuario_id,deuda,fecha_deuda)"
                + " values(?,?,?)";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, usuario_id);
        ps.setFloat(2, deuda);
        ps.setString(3, fecha_deuda);

        if(ps.executeUpdate() == 0) {
            System.err.println("Class DDeudor.java dice: "
                    + "Ocurrio un error al insertar un deudor guardar()");
            throw new SQLException();
        }
    }

    public void modificar(int id, int usuario_id, float deuda, String fecha_deuda) throws SQLException {
        String query = "UPDATE deudores SET usuario_id=?, deuda=?, fecha_deuda=? WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, usuario_id);
        ps.setFloat(2, deuda);
        ps.setString(3, fecha_deuda);
        ps.setInt(4, id);
        if(ps.executeUpdate() == 0) {
            System.err.println("Class DDeudor.java dice: "
                    + "Ocurrio un error al modificar un deudor modificar()");
            throw new SQLException();
        }
    }

    public void eliminar(int id) throws SQLException {
        String query = "DELETE FROM deudores WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        if(ps.executeUpdate() == 0) {
            System.err.println("Class DDeudor.java dice: "
                    + "Ocurrio un error al eliminar un deudor eliminar()");
            throw new SQLException();
        }
    }

    public List<String[]> listar() throws SQLException {
        String query = "SELECT * FROM deudores";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet rs = ps.executeQuery();
        List<String[]> deudores = new ArrayList<>();
        while(rs.next()) {
            deudores.add(new String[]{
                rs.getString("id"),
                rs.getString("usuario_id"),
                rs.getString("deuda"),
                rs.getString("fecha_deuda")
            });
        }
        return deudores;
    }

    public String[] ver(int id) throws SQLException {
        String query = "SELECT * FROM deudores WHERE id=?";
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if(rs.next()) {
            return new String[]{
                rs.getString("id"),
                rs.getString("usuario_id"),
                rs.getString("deuda"),
                rs.getString("fecha_deuda")
            };
        }
        return null;
    }

    public List<String[]> ayuda() {
        List<String[]> ayudas = new ArrayList<>();
        ayudas.add(new String[]{String.valueOf(1), "Registrar DEUDOR", "deudor agregar [usuario_id; deuda; fecha_deuda]"});
        ayudas.add(new String[]{String.valueOf(2), "Editar DEUDOR", "deudor modificar [deudor_id; usuario_id; deuda; fecha_deuda]"});
        ayudas.add(new String[]{String.valueOf(3), "Eliminar DEUDOR", "deudor eliminar [deudor_id]"});
        ayudas.add(new String[]{String.valueOf(4), "Ver DEUDOR", "deudor ver [deudor_id]"});
        ayudas.add(new String[]{String.valueOf(5), "Mostrar DEUDORES", "deudor mostrar"});
        ayudas.add(new String[]{String.valueOf(6), "Ver Comandos CU: Deudores", "deudor ayuda"});
        return ayudas;
    }

    public List<String[]> listarGrafica() throws SQLException {
        List<String[]> deudor = new ArrayList<>();
        String query = """
                SELECT\s
                    tipo AS tipo_usuario,\s
                    COUNT(*) AS cantidad
                FROM Usuarios
                GROUP BY tipo;
                """;
        PreparedStatement ps = connection.connect().prepareStatement(query);
        ResultSet set = ps.executeQuery();
        while(set.next()) {
            deudor.add(new String[] {
                    set.getString("tipo_usuario"),
                    set.getString("cantidad"),
            });
        }
        return deudor;
    }

    public void desconectar() {
        connection.closeConnection();
    }
}
