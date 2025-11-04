package resources.com.structure.controller;

import resources.com.structure.dao.NominaDAO;
import resources.com.structure.dao.NominaDAOImpl;
import resources.com.structure.factory.DAOFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * Servlet implementation class NominaController
 */
@WebServlet(description = "administra peticiones de la nomina de los empleados", urlPatterns ={"/nomina"})
public class NominaController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String opcion = request.getParameter("opcion");
        if ("buscarPorDni".equals(opcion)) {
            request.getRequestDispatcher("/views/buscarPorDni.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String opcion = request.getParameter("opcion");

        if ("buscarSalario".equals(opcion)) {
            String dni = request.getParameter("dni");

            if (dni == null || dni.trim().isEmpty()) {
                request.setAttribute("error", "Debe ingresar un DNI.");
                request.getRequestDispatcher("/views/buscarPorDni.jsp").forward(request, response);
                return;
            }

            NominaDAO nominaDAOImpl = DAOFactory.getNominaDAO();
            Map<String, Object> empleado = null;

            try {
                empleado = nominaDAOImpl.obtenerNomina(dni);
            } catch (SQLException e) {
                e.printStackTrace();
                request.setAttribute("error", "Error al consultar la base de datos.");
                request.getRequestDispatcher("/views/buscarPorDni.jsp").forward(request, response);
                return;
            }

            if (empleado != null) {
                request.setAttribute("nombre", empleado.get("nombre"));
                request.setAttribute("dni", dni);
                request.setAttribute("sueldo", empleado.get("sueldo"));
                request.setAttribute("empleado", empleado);
            } else {
                request.setAttribute("error", "No se encontró ningún empleado con ese DNI.");
            }

            request.getRequestDispatcher("/views/buscarPorDni.jsp").forward(request, response);
        }
    }
}