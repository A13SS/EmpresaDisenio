package resources.com.structure.controller;

import resources.com.structure.dao.EmpleadoDAO;
import resources.com.structure.dao.NominaDAO;
import resources.com.structure.factory.DAOFactory;
import resources.com.structure.model.Empleado;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/front"})
public class FrontController extends HttpServlet{
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String opcion = request.getParameter("opcion");

        if (opcion == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Falta parámetro 'opcion'");
            return;
        }

        try {
            if ("listar".equals(opcion)) {
                EmpleadoDAO empleadoDAOImpl = DAOFactory.getEmpleadoDAO();
                List<Empleado> lista;
                lista = empleadoDAOImpl.obtenerEmpleados();
                for (Empleado emple : lista) {
                    System.out.println(emple);
                }

                request.setAttribute("lista", lista);
                RequestDispatcher requestDispatcher = request.getRequestDispatcher("/views/listar.jsp");
                requestDispatcher.forward(request, response);

            } else if ("buscarEmpleado".equals(opcion)) {
                RequestDispatcher requestDispatcher = request.getRequestDispatcher("/views/buscarEmpleado.jsp");
                requestDispatcher.forward(request, response);

            } else if ("buscarPorDni".equals(opcion)) {
                request.getRequestDispatcher("/views/buscarPorDni.jsp").forward(request, response);

            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Opción no soportada");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Error en la base de datos.");
            forward(request, response, "/views/error.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String opcion = request.getParameter("opcion");

        if (opcion == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Falta parámetro 'opcion'");
            return;
        }

        try {
            if ("buscarEmpleado".equals(opcion)) {
                String campo = request.getParameter("campo");
                String valor = request.getParameter("valor");

                // Validación básica
                if (campo == null || campo.trim().isEmpty() || valor == null || valor.trim().isEmpty()) {
                    request.setAttribute("error", "Debe seleccionar un campo y proporcionar un valor de búsqueda.");
                    request.getRequestDispatcher("/views/buscarEmpleado.jsp").forward(request, response);
                    return;
                }

                EmpleadoDAO empleadoDAOImpl = DAOFactory.getEmpleadoDAO();
                List<Empleado> resultados;

                //Llamamos al meotodo que devuelve una lista de empleados
                resultados = empleadoDAOImpl.buscarEmpleados(campo, valor);

                // Enviamos los resultados al JSP (puede estar vacía)
                request.setAttribute("resultados", resultados);
                request.getRequestDispatcher("/views/buscarEmpleado.jsp").forward(request, response);

            } else if ("buscarSalario".equals(opcion)) {
                String dni = request.getParameter("dni");

                if (dni == null || dni.trim().isEmpty()) {
                    request.setAttribute("error", "Debe ingresar un DNI.");
                    request.getRequestDispatcher("/views/buscarPorDni.jsp").forward(request, response);
                    return;
                }

                NominaDAO nominaDAOImpl = DAOFactory.getNominaDAO();
                Map<String, Object> empleado;
                empleado = nominaDAOImpl.obtenerNomina(dni);

                if (empleado != null) {
                    request.setAttribute("nombre", empleado.get("nombre"));
                    request.setAttribute("dni", dni);
                    request.setAttribute("sueldo", empleado.get("sueldo"));
                    request.setAttribute("empleado", empleado);
                } else {
                    request.setAttribute("error", "No se encontró ningún empleado con ese DNI.");
                }

                request.getRequestDispatcher("/views/buscarPorDni.jsp").forward(request, response);

            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Opción POST no soportada");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Error en la base de datos.");
            forward(request, response, "/views/error.jsp");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", "Campo de búsqueda inválido.");
            forward(request, response, "/views/buscarEmpleado.jsp");
        }
    }

    private void forward(HttpServletRequest req, HttpServletResponse res, String path)
            throws ServletException, IOException {
        req.getRequestDispatcher(path).forward(req, res);
    }

}
