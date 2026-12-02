package fr.untelec.triage.service;

public class TicketAlreadyDecidedException extends RuntimeException {

    public TicketAlreadyDecidedException(String message) {
        super(message);
    }
}
