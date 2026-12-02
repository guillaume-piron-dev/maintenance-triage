package fr.untelec.triage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import fr.untelec.triage.agent.TriageAgent;
import fr.untelec.triage.domain.Category;
import fr.untelec.triage.domain.Language;
import fr.untelec.triage.domain.Proposal;
import fr.untelec.triage.domain.Status;
import fr.untelec.triage.domain.Ticket;
import fr.untelec.triage.domain.Urgency;
import fr.untelec.triage.service.Decision;
import fr.untelec.triage.service.InvalidDecisionException;
import fr.untelec.triage.service.InvalidReportException;
import fr.untelec.triage.service.TicketAlreadyDecidedException;
import fr.untelec.triage.service.TicketNotFoundException;
import fr.untelec.triage.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Rules R1, R5, R8 and R9. The agent is replaced by a fixed answer: no model is involved. */
@SpringBootTest
class TicketServiceTest {

    private static final String REPORT = "la ducha de la 12 pierde agua";

    @Autowired
    private TicketService service;

    @MockitoBean
    private TriageAgent agent;

    @BeforeEach
    void agentAlwaysProposesTheSameThing() {
        when(agent.propose(anyString())).thenReturn(new Proposal(
                Language.ES, Category.PLUMBING, Urgency.HIGH, "12",
                "Fuite à la douche du logement 12", "Fuga en la ducha del alojamiento 12", false));
    }

    @Test
    void r1_textShorterThanFiveCharactersIsRefused() {
        assertThatThrownBy(() -> service.submitReport("eau")).isInstanceOf(InvalidReportException.class);
        assertThatThrownBy(() -> service.submitReport("    a    ")).isInstanceOf(InvalidReportException.class);
        assertThatThrownBy(() -> service.submitReport(null)).isInstanceOf(InvalidReportException.class);
    }

    @Test
    void r1_textLongerThanFiveHundredCharactersIsRefused() {
        assertThatThrownBy(() -> service.submitReport("a".repeat(501))).isInstanceOf(InvalidReportException.class);
    }

    @Test
    void r1_textOfFiveOrFiveHundredCharactersIsAccepted() {
        assertThat(service.submitReport("fuite").getId()).isNotNull();
        assertThat(service.submitReport("a".repeat(500)).getId()).isNotNull();
    }

    @Test
    void r8_newTicketIsOnlyProposed() {
        Ticket ticket = service.submitReport(REPORT);

        assertThat(ticket.getStatus()).isEqualTo(Status.PROPOSED);
        assertThat(ticket.getDecidedAt()).isNull();
        assertThat(ticket.getReport().getText()).isEqualTo(REPORT);
        assertThat(ticket.getReport().getLanguage()).isEqualTo(Language.ES);
    }

    @Test
    void r8_managerValidates() {
        Ticket ticket = service.submitReport(REPORT);

        Ticket decided = service.decide(ticket.getId(), Decision.validate());

        assertThat(decided.getStatus()).isEqualTo(Status.VALIDATED);
        assertThat(decided.getDecidedAt()).isNotNull();
    }

    @Test
    void r8_managerRejects() {
        Ticket ticket = service.submitReport(REPORT);

        Ticket decided = service.decide(ticket.getId(), Decision.reject());

        assertThat(decided.getStatus()).isEqualTo(Status.REJECTED);
    }

    @Test
    void r8_aDecidedTicketCannotBeDecidedAgain() {
        Ticket ticket = service.submitReport(REPORT);
        service.decide(ticket.getId(), Decision.validate());

        assertThatThrownBy(() -> service.decide(ticket.getId(), Decision.reject()))
                .isInstanceOf(TicketAlreadyDecidedException.class);
    }

    @Test
    void decidingAnUnknownTicketIsRefused() {
        assertThatThrownBy(() -> service.decide(999_999L, Decision.validate()))
                .isInstanceOf(TicketNotFoundException.class);
    }

    @Test
    void r9_correctionsAreAppliedAndTheOriginalProposalIsKept() {
        Ticket ticket = service.submitReport(REPORT);

        Ticket decided = service.decide(ticket.getId(),
                Decision.validateWith(Category.OTHER, Urgency.LOW, "14"));

        assertThat(decided.getCategory()).isEqualTo(Category.OTHER);
        assertThat(decided.getUrgency()).isEqualTo(Urgency.LOW);
        assertThat(decided.getUnit()).isEqualTo("14");
        assertThat(decided.getProposedCategory()).isEqualTo(Category.PLUMBING);
        assertThat(decided.getProposedUrgency()).isEqualTo(Urgency.HIGH);
        assertThat(decided.getProposedUnit()).isEqualTo("12");
    }

    @Test
    void r9_aPartialCorrectionLeavesTheOtherFieldsUntouched() {
        Ticket ticket = service.submitReport(REPORT);

        Ticket decided = service.decide(ticket.getId(), Decision.validateWith(null, Urgency.NORMAL, null));

        assertThat(decided.getCategory()).isEqualTo(Category.PLUMBING);
        assertThat(decided.getUrgency()).isEqualTo(Urgency.NORMAL);
        assertThat(decided.getUnit()).isEqualTo("12");
    }

    @Test
    void r9_correctionsMakeNoSenseOnARejection() {
        Ticket ticket = service.submitReport(REPORT);

        assertThatThrownBy(() -> service.decide(ticket.getId(),
                new Decision(Decision.Action.REJECT, Category.OTHER, null, null)))
                .isInstanceOf(InvalidDecisionException.class);
    }

    @Test
    void r5_ticketWithoutUnitIsMarkedIncompleteUntilTheManagerFillsIt() {
        when(agent.propose(anyString())).thenReturn(new Proposal(
                Language.FR, Category.FURNITURE, Urgency.LOW, "",
                "Chaise manquante sur la terrasse", "Falta una silla en la terraza", false));

        Ticket ticket = service.submitReport("il manque une chaise sur la terrasse");
        assertThat(ticket.isIncomplete()).isTrue();

        Ticket decided = service.decide(ticket.getId(), Decision.validateWith(null, null, "terrasse"));
        assertThat(decided.isIncomplete()).isFalse();
    }

    @Test
    void listCanBeFilteredByStatus() {
        Ticket proposed = service.submitReport(REPORT);
        Ticket validated = service.submitReport(REPORT);
        service.decide(validated.getId(), Decision.validate());

        assertThat(service.list(Status.PROPOSED)).extracting(Ticket::getId)
                .contains(proposed.getId()).doesNotContain(validated.getId());
        assertThat(service.list(Status.VALIDATED)).extracting(Ticket::getId).contains(validated.getId());
        assertThat(service.list(null)).extracting(Ticket::getId).contains(proposed.getId(), validated.getId());
    }
}
