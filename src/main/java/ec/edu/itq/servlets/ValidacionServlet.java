package ec.edu.itq.servlets;

// Librerías necesarias para los Servlets
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;

// Anotación que indica la URL del servlet
@WebServlet(name = "ValidacionServlet", urlPatterns = {"/validar"})
public class ValidacionServlet extends HttpServlet {

    // Método para validar la cédula ecuatoriana
    private boolean validarCedulaEcuador(String cedula) {
        // Si la cédula no tiene 10 números, no es válida
        if (cedula == null || cedula.length() != 10) return false;

        try {
            // Los dos primeros números son la provincia
            int provincia = Integer.parseInt(cedula.substring(0, 2));
            if (provincia < 1 || provincia > 24) return false;

            // Separamos cada número de la cédula
            int[] digitos = new int[10];
            for (int i = 0; i < 10; i++) {
                digitos[i] = Integer.parseInt(cedula.substring(i, i + 1));
            }

            int suma = 0;

            // Recorremos los 9 primeros números
            for (int i = 0; i < 9; i++) {
                int valor = digitos[i];
                // En las posiciones impares multiplicamos por 2
                if (i % 2 == 0) {
                    valor *= 2;
                    // Si es mayor a 9, le restamos 9
                    if (valor > 9) valor -= 9;
                }
                // Sumamos todos los valores
                suma += valor;
            }

            // Sacamos la siguiente decena
            int siguienteDecena = ((suma + 9) / 10) * 10;
            // Calculamos el dígito verificador
            int digitoVerificador = siguienteDecena - suma;
            if (digitoVerificador == 10) digitoVerificador = 0;

            // Comparamos con el último número
            return digitoVerificador == digitos[9];

        } catch (NumberFormatException e) {
            // Si hay error al convertir números, no es válida
            return false;
        }
    }

    // Método para calcular la edad en años, meses y días
    private Period calcularEdad(String fechaNacimiento) {
        LocalDate fecha = LocalDate.parse(fechaNacimiento);
        LocalDate hoy = LocalDate.now();
        // Calcula la diferencia entre hoy y la fecha de nacimiento
        return Period.between(fecha, hoy);
    }

    // Este método se ejecuta cuando el usuario envía el formulario
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Configuramos los caracteres
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        // Obtenemos los datos del formulario
        String nombre = request.getParameter("nombre");
        String apellido = request.getParameter("apellido");
        String cedula = request.getParameter("cedula");
        String carrera = request.getParameter("carrera");
        String fechaNacimiento = request.getParameter("fechaNacimiento");

        // Verificamos si la cédula es válida
        boolean cedulaValida = validarCedulaEcuador(cedula);

        // Guardamos el resultado
        String resultadoCedula = cedulaValida ? "Válida" : "Inválida";

        // Calculamos la edad
        String edadTexto;
        try {
            Period edad = calcularEdad(fechaNacimiento);
            edadTexto = edad.getYears() + " años, " + edad.getMonths() + " meses, " + edad.getDays() + " días";
        } catch (DateTimeParseException e) {
            edadTexto = "Fecha incorrecta";
        }

        // Mostramos la respuesta al usuario
        PrintWriter out = response.getWriter();

        // Página HTML con los resultados
        out.println("<!DOCTYPE html>");
        out.println("<html lang='es'>");
        out.println("<head><meta charset='UTF-8'><title>Resultado</title>");
        out.println("<style>");
        out.println("body{font-family:Arial;margin:20px;background:#f4f4f4;}");
        out.println(".card{background:#fff;padding:20px;border-radius:10px;max-width:500px;box-shadow:0 0 10px #ccc;}");
        out.println("</style></head>");
        out.println("<body>");
        out.println("<h2>Resultado del Formulario</h2>");
        out.println("<div class='card'>");
        out.println("<p><strong>Nombre:</strong> " + nombre + " " + apellido + "</p>");
        out.println("<p><strong>Cédula:</strong> " + cedula + " - " + resultadoCedula + "</p>");
        out.println("<p><strong>Carrera:</strong> " + carrera + "</p>");
        out.println("<p><strong>Edad:</strong> " + edadTexto + "</p>");
        out.println("<a href='index.html'>Volver</a>");
        out.println("</div>");
        out.println("</body></html>");
    }
}
