package resources.com.structure.factory;

import resources.com.structure.dao.EmpleadoDAO;
import resources.com.structure.dao.NominaDAO;
import resources.com.structure.dao.EmpleadoDAOImpl;
import resources.com.structure.dao.NominaDAOImpl;

//Este patrón de diseño evita que los controladores tengan que saber qué clase concreta de DAO deben instanciar. Centraliza la creación.
//Si en el futuro se cambia la implementación del DAO (por ejemplo, a una versión mock para pruebas), solo se modificaría el factory, no todos los controladores.
public class DAOFactory {
    public static EmpleadoDAO getEmpleadoDAO() {
        return new EmpleadoDAOImpl();
    }

    public static NominaDAO getNominaDAO() {
        return new NominaDAOImpl();
    }
}