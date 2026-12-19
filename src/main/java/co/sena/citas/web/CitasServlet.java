package co.sena.citas.web;

import co.sena.citas.datos.RepositorioMemoria;
import co.sena.citas.datos.RepositorioMySql;
import co.sena.citas.modelo.CitaMedica;
import co.sena.citas.servicio.ServicioCitas;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.UUID;

@WebServlet("/citas")
public class CitasServlet extends HttpServlet {
    private static final Clock RELOJ = Clock.system(ZoneId.of("America/Bogota"));
    private ServicioCitas servicioMysql;
    private int idPaciente = 1;

    @Override
    public void init() throws ServletException {
        String url = System.getenv("CITAS_DB_URL");
        if (url != null && !url.isBlank()) {
            try {
                idPaciente = Integer.parseInt(System.getenv().getOrDefault("CITAS_PACIENTE_ID", "1"));
                if (idPaciente < 1) throw new NumberFormatException();
                Class.forName("com.mysql.cj.jdbc.Driver");
                servicioMysql = new ServicioCitas(new RepositorioMySql(url,
                        System.getenv().getOrDefault("CITAS_DB_USER", ""),
                        System.getenv().getOrDefault("CITAS_DB_PASSWORD", "")), RELOJ);
            } catch (ReflectiveOperationException | NumberFormatException e) {
                throw new ServletException("Revisa la configuración de MySQL.", e);
            }
        }
    }

    private ServicioCitas obtenerServicio(HttpSession sesion) {
        if (servicioMysql != null) return servicioMysql;
        synchronized (sesion) {
            ServicioCitas servicio = (ServicioCitas) sesion.getAttribute("servicio");
            if (servicio == null) {
                servicio = new ServicioCitas(new RepositorioMemoria(), RELOJ);
                sesion.setAttribute("servicio", servicio);
            }
            return servicio;
        }
    }

    private String obtenerToken(HttpSession sesion) {
        synchronized (sesion) {
            String token = (String) sesion.getAttribute("token");
            if (token == null) {
                token = UUID.randomUUID().toString();
                sesion.setAttribute("token", token);
            }
            return token;
        }
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse resp, ServicioCitas servicio)
            throws ServletException, IOException {
        req.setAttribute("medicos", servicio.listarMedicos());
        req.setAttribute("citas", servicio.consultarCitas(idPaciente));
        req.setAttribute("fechaMinima", LocalDate.now(RELOJ));
        req.setAttribute("token", obtenerToken(req.getSession()));
        req.setAttribute("modo", servicioMysql == null ? "Memoria de demostración" : "MySQL de prueba");
        req.getRequestDispatcher("/WEB-INF/vistas/citas.jsp").forward(req, resp);
    }

    // GET consulta las citas y, si se solicita, carga los datos para reprogramarlas.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession sesion = req.getSession();
        ServicioCitas servicio = obtenerServicio(sesion);
        Object aviso = sesion.getAttribute("aviso");
        sesion.removeAttribute("aviso");
        req.setAttribute("aviso", aviso);
        try {
            if (req.getParameter("editar") != null) {
                CitaMedica cita = servicio.buscarCita(Integer.parseInt(req.getParameter("editar")), idPaciente);
                req.setAttribute("edicion", cita);
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", "No se encontró la cita solicitada.");
        } catch (IllegalStateException e) {
            throw new ServletException("No se pudo acceder a los datos de prueba.", e);
        }
        mostrar(req, resp, servicio);
    }

    // POST procesa inserciones, actualizaciones y cancelaciones.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession sesion = req.getSession();
        if (!obtenerToken(sesion).equals(req.getParameter("token"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        ServicioCitas servicio = obtenerServicio(sesion);
        try {
            String accion = req.getParameter("accion");
            if ("cancelar".equals(accion)) {
                servicio.cancelar(Integer.parseInt(req.getParameter("id")), idPaciente);
                sesion.setAttribute("aviso", "Cita cancelada correctamente.");
            } else if ("guardar".equals(accion)) {
                int id = Integer.parseInt(req.getParameter("id"));
                int idMedico = Integer.parseInt(req.getParameter("medico"));
                LocalDate fecha = LocalDate.parse(req.getParameter("fecha"));
                LocalTime hora = LocalTime.parse(req.getParameter("hora"));
                servicio.guardar(id, idPaciente, idMedico, fecha, hora, req.getParameter("motivo"));
                sesion.setAttribute("aviso", id == 0 ? "Cita agendada correctamente." : "Cita reprogramada correctamente.");
            } else {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            // Redirección después de guardar para no duplicar solicitudes al recargar.
            resp.sendRedirect(req.getContextPath() + "/citas");
        } catch (NumberFormatException | DateTimeParseException | NullPointerException e) {
            req.setAttribute("error", "Completa los datos de la cita con valores válidos.");
            mostrar(req, resp, servicio);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            mostrar(req, resp, servicio);
        } catch (IllegalStateException e) {
            req.setAttribute("error", "No fue posible guardar los datos. Revisa la conexión de prueba.");
            mostrar(req, resp, servicio);
        }
    }
}
