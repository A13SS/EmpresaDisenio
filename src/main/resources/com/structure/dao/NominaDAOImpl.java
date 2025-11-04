package resources.com.structure.dao;

import resources.com.structure.conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class NominaDAOImpl implements NominaDAO {
    private Connection connection;
    private PreparedStatement statement;
    private boolean estadoOperacion;

    public Map<String, Object> obtenerNomina(String dni) throws SQLException {
        ResultSet resultSet = null;

        String sql = null;
        estadoOperacion = false;
        connection = obtenerConexion();

        try {
            sql = "SELECT e.nombre, e.dni, e.sexo, e.categoria, e.anyos, n.sueldo "
                    + "FROM empleados e "
                    + "LEFT JOIN nominas n ON e.id = n.empleado_id "
                    + "WHERE e.dni = ?";
            statement = connection.prepareStatement(sql);
            statement.setString(1, dni);

            resultSet = statement.executeQuery();

            if (resultSet.next()) {
                Map<String, Object> resultado = new HashMap<>();
                resultado.put("nombre", resultSet.getString("nombre"));
                resultado.put("sueldo", resultSet.getDouble("sueldo"));
                return resultado;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    private Connection obtenerConexion() throws SQLException {
        return Conexion.getConnection();
    }
}
