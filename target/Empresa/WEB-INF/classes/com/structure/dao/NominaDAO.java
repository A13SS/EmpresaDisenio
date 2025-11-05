package resources.com.structure.dao;

import java.sql.SQLException;
import java.util.Map;

public interface NominaDAO {
    Map<String, Object> obtenerNomina(String dni) throws SQLException;
}
