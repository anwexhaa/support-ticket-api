import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"/tickets", "/tickets/*"})
public class TicketServlet extends HttpServlet {
    private static final String INVALID_ID = "Ticket ID must be a positive integer.";

    private final TicketStore store = new TicketStore();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {
        response.setContentType("text/plain;charset=UTF-8");

        if (request.getPathInfo() != null) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "Unknown path.");
            return;
        }

        request.setCharacterEncoding("UTF-8");

        String title = request.getReader().readLine();

        if (title == null || title.isBlank()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Please enter a title.");
            return;
        }

        Ticket ticket = store.create(title.trim());

        response.setStatus(HttpServletResponse.SC_CREATED);
        response.setHeader("Location",
                request.getContextPath() + "/tickets/" + ticket.getId());

        writeTicket(response, ticket);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        response.setContentType("text/plain;charset=UTF-8");

        String pathInfo = request.getPathInfo();
        if (pathInfo == null || !pathInfo.matches("/[^/]+")) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "Unknown path.");
            return;
        }

        String idText = pathInfo.substring(1);
        if (!idText.matches("[0-9]+")) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, INVALID_ID);
            return;
        }

        long id;
        try {
            id = Long.parseLong(idText);
        } catch (NumberFormatException e) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, INVALID_ID);
            return;
        }
        if (id == 0) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, INVALID_ID);
            return;
        }

        Ticket ticket = store.find(id);
        if (ticket == null) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "Ticket not found.");
            return;
        }

        response.setStatus(HttpServletResponse.SC_OK);
        writeTicket(response, ticket);
    }

    private void sendError(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        response.getWriter().println(message);
    }

    private void writeTicket(HttpServletResponse response, Ticket ticket) throws IOException {
        response.getWriter().println("id=" + ticket.getId());
        response.getWriter().println("title=" + ticket.getTitle());
        response.getWriter().println("status=" + ticket.getStatus());
    }
}
