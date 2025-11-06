package resources.com.structure.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import resources.com.structure.conexion.Conexion;
import resources.com.structure.model.Empleado;
import resources.com.structure.model.Nomina;
import resources.com.structure.strategy.CalculadoraDeSueldos;
import resources.com.structure.strategy.SueldoStrategy;

public class EmpleadoDAOImpl extends BaseDAO implements EmpleadoDAO {
    private Connection connection;
    private PreparedStatement statement;
    private boolean estadoOperacion;

    @Override
    public List<Empleado> obtenerEmpleados() throws SQLException {
        ResultSet resultSet = null;
        List<Empleado> listaEmpleados = new ArrayList<>();

        String sql = null;
        estadoOperacion = false;
        connection = obtenerConexion();

        try {
            sql = "SELECT * FROM empleados";
            statement = connection.prepareStatement(sql);
            resultSet = statement.executeQuery(sql);
            while (resultSet.next()) {
                Empleado emple = new Empleado();
                emple.setNombre(resultSet.getString("nombre"));
                emple.setDni(resultSet.getString("dni"));
                emple.setSexo(resultSet.getString("sexo").charAt(0));
                emple.setCategoria(resultSet.getInt("categoria"));
                emple.setAnyos(resultSet.getInt("anyos"));
                listaEmpleados.add(emple);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return listaEmpleados;
    }

    @Override
    public  List<Empleado> buscarEmpleados(String campo, String valor) throws SQLException {
        ResultSet resultSet = null;
        List<Empleado> empleados = new ArrayList<>();

        // Validamos el campo para evitar inyección SQL
        Set<String> camposPermitidos = Set.of("dni", "nombre", "sexo", "categoria", "anyos");
        if (!camposPermitidos.contains(campo)) {
            throw new IllegalArgumentException("Campo de búsqueda no permitido: " + campo);
        }

        String sql = null;
        estadoOperacion = false;
        connection = obtenerConexion();

        try {
            sql = "SELECT id, dni, nombre, sexo, categoria, anyos FROM empleados WHERE " + campo + " LIKE ?";
            statement = connection.prepareStatement(sql);
            statement.setString(1, "%" + valor + "%");

            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Empleado emp = new Empleado();
                emp.setNombre(resultSet.getString("nombre"));
                emp.setDni(resultSet.getString("dni"));
                emp.setSexo(resultSet.getString("sexo").charAt(0));
                emp.setCategoria(resultSet.getInt("categoria"));
                emp.setAnyos(resultSet.getInt("anyos"));
                empleados.add(emp);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return empleados;
    }

    @Override
    public Integer obtenerIdPorDni(String dni) throws SQLException {
        String sql = "SELECT id FROM empleados WHERE dni = ?";
        try (Connection conn = obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dni);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
                return null;
            }
        }
    }

    @Override
    public boolean editarEmpleado(Empleado empleado) throws SQLException {
        String dni = empleado.getDni();
        if (dni == null || dni.isEmpty()) {
            throw new IllegalArgumentException("DNI es obligatorio para editar.");
        }

        //el ID interno usando el DNI
        Integer empleadoId = obtenerIdPorDni(dni);
        if (empleadoId == null) {
            return false; // Empleado no encontrado
        }

        //Actualizamos empleados usando DNI
        String sqlUpdateEmpleado =
                "UPDATE empleados SET nombre = ?, sexo = ?, categoria = ?, anyos = ? WHERE dni = ?";

        //Actualizarmos nominas usando el ID obtenido
        String sqlMergeNomina =
                "INSERT INTO nominas (empleado_id, sueldo) VALUES (?, ?) " +
                        "ON DUPLICATE KEY UPDATE sueldo = VALUES(sueldo)";

        try (Connection conn = obtenerConexion()) {
            conn.setAutoCommit(false);

            // Actualizamos datos del empleado
            try (PreparedStatement stmtEmp = conn.prepareStatement(sqlUpdateEmpleado)) {
                stmtEmp.setString(1, empleado.getNombre());
                stmtEmp.setString(2, String.valueOf(empleado.getSexo()));
                stmtEmp.setInt(3, empleado.getCategoria());
                stmtEmp.setInt(4, empleado.getAnyos());
                stmtEmp.setString(5, dni);

                if (stmtEmp.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }

                // Calculamos el sueldo usando la estrategia
                CalculadoraDeSueldos estrategiaSueldo = new SueldoStrategy();
                double sueldo = estrategiaSueldo.sueldoBase(empleado);

                // Actualizamos nominas con el ID real
                try (PreparedStatement stmtNom = conn.prepareStatement(sqlMergeNomina)) {
                    stmtNom.setInt(1, empleadoId);
                    stmtNom.setDouble(2, sueldo);
                    stmtNom.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

}
