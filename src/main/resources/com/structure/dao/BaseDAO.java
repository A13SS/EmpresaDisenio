package resources.com.structure.dao;

import java.sql.Connection;
import java.sql.SQLException;

import resources.com.structure.conexion.Conexion;

//Con el patron de diseño Template Method eliminaremos la logica repetida de conexion de los DAO
//Creamos una clase abstracta base en la que definimos el esqueleto de las operaciones comunes. Luego cada DAO las hereda
public abstract class BaseDAO {

    protected Connection obtenerConexion() throws SQLException {
        return Conexion.getConnection();
    }
}
