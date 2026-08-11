/**
 * UNCHECKED: quoting a ticket id that was never issued means the caller is broken.
 * There is no sensible recovery, so do not make every caller write a catch block.
 */
public class UnknownTicketException extends RuntimeException {

    public UnknownTicketException(String ticketId) {
        super("no such ticket: " + ticketId);
    }
}
