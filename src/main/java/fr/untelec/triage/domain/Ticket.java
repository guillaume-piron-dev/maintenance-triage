package fr.untelec.triage.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import java.time.Instant;

/**
 * A ticket proposed by the agent and decided by the manager.
 * The "proposed*" fields never change after creation: they are the trace of what the agent said (R9).
 */
@Entity
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    private Report report;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Urgency urgency;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false, length = 500)
    private String summaryFr;

    @Column(nullable = false, length = 500)
    private String summaryEs;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(nullable = false)
    private boolean needsReview;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Category proposedCategory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Urgency proposedUrgency;

    @Column(nullable = false, updatable = false)
    private String proposedUnit;

    private Instant decidedAt;

    protected Ticket() {
        // required by JPA
    }

    /** R8: the only way to create a ticket, and it is always PROPOSED. */
    public static Ticket proposedFor(Report report, Proposal proposal) {
        Ticket ticket = new Ticket();
        ticket.report = report;
        ticket.category = proposal.category();
        ticket.urgency = proposal.urgency();
        ticket.unit = proposal.unit();
        ticket.summaryFr = proposal.summaryFr();
        ticket.summaryEs = proposal.summaryEs();
        ticket.needsReview = proposal.needsReview();
        ticket.proposedCategory = proposal.category();
        ticket.proposedUrgency = proposal.urgency();
        ticket.proposedUnit = proposal.unit();
        ticket.status = Status.PROPOSED;
        return ticket;
    }

    /** R9: the manager may correct these three fields, and only these. A null value means "no change". */
    public void correct(Category category, Urgency urgency, String unit) {
        if (category != null) {
            this.category = category;
        }
        if (urgency != null) {
            this.urgency = urgency;
        }
        if (unit != null) {
            this.unit = unit.strip();
        }
    }

    public void validate() {
        this.status = Status.VALIDATED;
        this.decidedAt = Instant.now();
    }

    public void reject() {
        this.status = Status.REJECTED;
        this.decidedAt = Instant.now();
    }

    public boolean isDecided() {
        return status != Status.PROPOSED;
    }

    /** R5: a ticket without a unit is "to complete". */
    public boolean isIncomplete() {
        return unit.isBlank();
    }

    public Long getId() {
        return id;
    }

    public Report getReport() {
        return report;
    }

    public Category getCategory() {
        return category;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public String getUnit() {
        return unit;
    }

    public String getSummaryFr() {
        return summaryFr;
    }

    public String getSummaryEs() {
        return summaryEs;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isNeedsReview() {
        return needsReview;
    }

    public Category getProposedCategory() {
        return proposedCategory;
    }

    public Urgency getProposedUrgency() {
        return proposedUrgency;
    }

    public String getProposedUnit() {
        return proposedUnit;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }
}
