package fr.untelec.triage.service;

import fr.untelec.triage.agent.TriageAgent;
import fr.untelec.triage.domain.Proposal;
import fr.untelec.triage.domain.Report;
import fr.untelec.triage.domain.Status;
import fr.untelec.triage.domain.Ticket;
import fr.untelec.triage.domain.TicketRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The use cases of the specification: submit a report, list tickets, decide.
 * The agent is asked for a proposal and that is all it does; every change of status goes through decide().
 */
@Service
public class TicketService {

    static final int MIN_LENGTH = 5;
    static final int MAX_LENGTH = 500;

    private final TriageAgent agent;
    private final TicketRepository tickets;

    public TicketService(TriageAgent agent, TicketRepository tickets) {
        this.agent = agent;
        this.tickets = tickets;
    }

    @Transactional
    public Ticket submitReport(String text) {
        String cleaned = text == null ? "" : text.strip();
        // R1
        if (cleaned.length() < MIN_LENGTH || cleaned.length() > MAX_LENGTH) {
            throw new InvalidReportException(
                    "A report must be between " + MIN_LENGTH + " and " + MAX_LENGTH + " characters long.");
        }

        Proposal proposal = agent.propose(cleaned);
        Report report = new Report(cleaned, proposal.language());
        return tickets.save(Ticket.proposedFor(report, proposal));
    }

    @Transactional(readOnly = true)
    public List<Ticket> list(Status status) {
        return status == null ? tickets.findAllByOrderByIdDesc() : tickets.findByStatusOrderByIdDesc(status);
    }

    @Transactional
    public Ticket decide(long ticketId, Decision decision) {
        if (decision == null || decision.action() == null) {
            throw new InvalidDecisionException("A decision needs an action: VALIDATE or REJECT.");
        }
        Ticket ticket = tickets.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("No ticket with id " + ticketId + "."));
        // R8
        if (ticket.isDecided()) {
            throw new TicketAlreadyDecidedException(
                    "Ticket " + ticketId + " was already " + ticket.getStatus() + ".");
        }

        switch (decision.action()) {
            case VALIDATE -> {
                // R9
                ticket.correct(decision.category(), decision.urgency(), decision.unit());
                ticket.validate();
            }
            case REJECT -> {
                if (decision.hasCorrections()) {
                    throw new InvalidDecisionException("Corrections are only allowed when validating.");
                }
                ticket.reject();
            }
        }
        return tickets.save(ticket);
    }
}
