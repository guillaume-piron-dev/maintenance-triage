package fr.untelec.triage.web;

import fr.untelec.triage.domain.Category;
import fr.untelec.triage.domain.Language;
import fr.untelec.triage.domain.Status;
import fr.untelec.triage.domain.Ticket;
import fr.untelec.triage.domain.Urgency;
import java.time.Instant;

/** What the API shows of a ticket. "proposed" is what the agent said, before any correction. */
public record TicketView(
        Long id,
        String reportText,
        Language language,
        Category category,
        Urgency urgency,
        String unit,
        String summaryFr,
        String summaryEs,
        Status status,
        boolean needsReview,
        boolean incomplete,
        Proposed proposed,
        Instant createdAt,
        Instant decidedAt) {

    public record Proposed(Category category, Urgency urgency, String unit) {
    }

    static TicketView of(Ticket ticket) {
        return new TicketView(
                ticket.getId(),
                ticket.getReport().getText(),
                ticket.getReport().getLanguage(),
                ticket.getCategory(),
                ticket.getUrgency(),
                ticket.getUnit(),
                ticket.getSummaryFr(),
                ticket.getSummaryEs(),
                ticket.getStatus(),
                ticket.isNeedsReview(),
                ticket.isIncomplete(),
                new Proposed(ticket.getProposedCategory(), ticket.getProposedUrgency(), ticket.getProposedUnit()),
                ticket.getReport().getCreatedAt(),
                ticket.getDecidedAt());
    }
}
