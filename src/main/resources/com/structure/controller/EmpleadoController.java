package resources.com.structure.controller;
import resources.com.structure.dao.EmpleadoDAO;
import resources.com.structure.dao.EmpleadoDAOImpl;
import resources.com.structure.factory.DAOFactory;
import resources.com.structure.model.Empleado;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;



/**
 * Servlet implementation class EmpleadoController
 */
@WebServlet(description = "administra peticiones de empleados de una empresa", urlPatterns = { "/empleados" })
public class EmpleadoController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * @see HttpServlet#HttpServlet()
     */
    public EmpleadoController() {
        super();
        // TODO Auto-generated constructor stub
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     *      response)
     */

protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // TODO Auto-generated method stub

        String opcion = request.getParameter("opcion");

        if (opcion.equals("listar")) {

            EmpleadoDAO empleadoDAOImpl = DAOFactory.getEmpleadoDAO();
            List<Empleado> lista = new ArrayList<>();
            try {
                lista = empleadoDAOImpl.obtenerEmpleados();
                for (Empleado emple : lista) {
                    System.out.println(emple);
                }

                request.setAttribute("lista", lista);
                RequestDispatcher requestDispatcher = request.getRequestDispatcher("/views/listar.jsp");
                requestDispatcher.forward(request, response);

            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            System.out.println("Usted a presionado la opcion listar");
        }
        else if (opcion.equals("buscarEmpleado")) {
            RequestDispatcher requestDispatcher = request.getRequestDispatcher("/views/buscarEmpleado.jsp");
            requestDispatcher.forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String opcion = request.getParameter("opcion");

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
            List<Empleado> resultados = new ArrayList<>();

            try {
                //Llamamos al meotodo que devuelve una lista de empleados
                resultados = empleadoDAOImpl.buscarEmpleados(campo, valor);
            } catch (SQLException e) {
                e.printStackTrace();
                request.setAttribute("error", "Error al consultar la base de datos.");
            } catch (IllegalArgumentException e) {
                request.setAttribute("error", "Campo de búsqueda no válido.");
            }

            // Enviamos los resultados al JSP (puede estar vacía)
            request.setAttribute("resultados", resultados);
            request.getRequestDispatcher("/views/buscarEmpleado.jsp").forward(request, response);
        }
    }
}



