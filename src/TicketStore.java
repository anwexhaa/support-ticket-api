import java.util.ArrayList;

public class TicketStore {
    private long nextId = 1;
    private final ArrayList<Ticket> tickets = new ArrayList<>();

    public synchronized Ticket create(String title) {
        Ticket ticket = new Ticket(nextId, title, "OPEN");
        tickets.add(ticket);
        nextId = nextId + 1;
        return ticket;
    }

    public synchronized Ticket find(long id) {
        for (Ticket ticket : tickets) {
            if (ticket.getId() == id) {
                return ticket;
            }
        }
        return null;
    }

    public synchronized Ticket resolve(long id) {

        for (int i = 0; i < tickets.size(); i++) {

            Ticket oldTicket = tickets.get(i);

            if (oldTicket.getId() == id) {

                Ticket resolvedTicket = new Ticket(
                        oldTicket.getId(),
                        oldTicket.getTitle(),
                        "RESOLVED"
                );

                tickets.set(i, resolvedTicket);

                return resolvedTicket;
            }
        }

        return null;
    }
}
