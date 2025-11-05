package resources.com.structure.dao;

import resources.com.structure.model.Empleado;
import java.sql.SQLException;
import java.util.List;


//Patron de diseño DAO: Desacoplamos la lógica de negocio de la lógica de acceso a datos. Esto facilita pruebas, mantenimiento y cambios de base de datos.
//Ahora con esta interfaz, podemos cambiar la implementación (por ejemplo, usar Hibernate o MongoDB) sin tocar el controlador ni el modelo.
public interface EmpleadoDAO {
    List<Empleado> obtenerEmpleados() throws SQLException;
    List<Empleado> buscarEmpleados(String campo, String valor) throws SQLException;
    Integer obtenerIdPorDni(String dni) throws SQLException;
    boolean editarEmpleado(Empleado empleado) throws SQLException;

}
