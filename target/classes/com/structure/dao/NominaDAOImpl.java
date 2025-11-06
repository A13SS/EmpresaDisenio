package resources.com.structure.dao;

import resources.com.structure.conexion.Conexion;
import resources.com.structure.model.Empleado;
import resources.com.structure.strategy.CalculadoraDeSueldos;
import resources.com.structure.strategy.SueldoStrategy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class NominaDAOImpl extends BaseDAO implements NominaDAO {
    private Connection connection;
    private PreparedStatement statement;
    private boolean estadoOperacion;

    @Override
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

                //Cogemos los datos para calcular de nuevo el sueldo
                int categoria = resultSet.getInt("categoria");
                int anyos = resultSet.getInt("anyos");

                Empleado emp = new Empleado();
                emp.setCategoria(categoria);
                emp.setAnyos(anyos);

                CalculadoraDeSueldos estrategia = new SueldoStrategy();
                double sueldoCalculado = estrategia.sueldoBase(emp);

                resultado.put("sueldo_calculado", sueldoCalculado);
                return resultado;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

}
