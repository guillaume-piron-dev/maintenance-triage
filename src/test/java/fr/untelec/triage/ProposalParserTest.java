package fr.untelec.triage;

import static org.assertj.core.api.Assertions.assertThat;

import fr.untelec.triage.agent.ProposalParser;
import fr.untelec.triage.domain.Category;
import fr.untelec.triage.domain.Language;
import fr.untelec.triage.domain.Proposal;
import fr.untelec.triage.domain.Urgency;
import org.junit.jupiter.api.Test;

/** Rules R2 to R7: what the application accepts from the model, and what it refuses. */
class ProposalParserTest {

    private static final String REPORT = "la ducha de la 12 pierde agua";

    private final ProposalParser parser = new ProposalParser();

    private static String answer(String category, String urgency, String unit) {
        return """
                {"language":"es","category":"%s","urgency":"%s","unit":"%s",
                 "summary_fr":"Fuite à la douche du logement 12","summary_es":"Fuga en la ducha del alojamiento 12"}
                """.formatted(category, urgency, unit);
    }

    @Test
    void validAnswerIsAccepted() {
        Proposal proposal = parser.parse(answer("PLUMBING", "HIGH", "12"), REPORT);

        assertThat(proposal.language()).isEqualTo(Language.ES);
        assertThat(proposal.category()).isEqualTo(Category.PLUMBING);
        assertThat(proposal.urgency()).isEqualTo(Urgency.HIGH);
        assertThat(proposal.unit()).isEqualTo("12");
        assertThat(proposal.summaryFr()).isEqualTo("Fuite à la douche du logement 12");
        assertThat(proposal.summaryEs()).isEqualTo("Fuga en la ducha del alojamiento 12");
        assertThat(proposal.needsReview()).isFalse();
    }

    @Test
    void answerWrappedInProseIsStillRead() {
        String wrapped = "Here is the result:\n```json\n" + answer("PLUMBING", "HIGH", "12") + "```";

        Proposal proposal = parser.parse(wrapped, REPORT);

        assertThat(proposal.category()).isEqualTo(Category.PLUMBING);
        assertThat(proposal.needsReview()).isFalse();
    }

    @Test
    void r7_unreadableAnswerBecomesFallback() {
        assertFallback(parser.parse("I think this is about a shower.", REPORT));
    }

    @Test
    void r7_emptyAnswerBecomesFallback() {
        assertFallback(parser.parse("", REPORT));
        assertFallback(parser.parse(null, REPORT));
    }

    @Test
    void r7_categoryOutsideTheListBecomesFallback() {
        assertFallback(parser.parse(answer("GARDENING", "HIGH", "12"), REPORT));
    }

    @Test
    void r7_urgencyOutsideTheListBecomesFallback() {
        assertFallback(parser.parse(answer("PLUMBING", "CRITICAL", "12"), REPORT));
    }

    @Test
    void r7_missingSummaryBecomesFallback() {
        String noSummary = """
                {"language":"es","category":"PLUMBING","urgency":"HIGH","unit":"12","summary_fr":"","summary_es":""}
                """;
        assertFallback(parser.parse(noSummary, REPORT));
    }

    @Test
    void r5_unitThatIsNotInTheReportIsDropped() {
        Proposal proposal = parser.parse(answer("PLUMBING", "HIGH", "99"), REPORT);

        assertThat(proposal.unit()).isEmpty();
        assertThat(proposal.category()).isEqualTo(Category.PLUMBING);
    }

    @Test
    void r5_unitMustMatchAWholeNumberOfTheReport() {
        Proposal proposal = parser.parse(answer("PLUMBING", "HIGH", "1"), REPORT);

        assertThat(proposal.unit()).isEmpty();
    }

    @Test
    void r5_noUnitInTheReportGivesAnEmptyUnit() {
        String report = "il manque une chaise sur la terrasse";
        String noUnit = """
                {"language":"fr","category":"FURNITURE","urgency":"LOW","unit":"",
                 "summary_fr":"Chaise manquante sur la terrasse","summary_es":"Falta una silla en la terraza"}
                """;

        Proposal proposal = parser.parse(noUnit, report);

        assertThat(proposal.unit()).isEmpty();
        assertThat(proposal.needsReview()).isFalse();
    }

    private static void assertFallback(Proposal proposal) {
        assertThat(proposal.category()).isEqualTo(Category.OTHER);
        assertThat(proposal.urgency()).isEqualTo(Urgency.NORMAL);
        assertThat(proposal.needsReview()).isTrue();
        assertThat(proposal.language()).isNull();
        assertThat(proposal.unit()).isEmpty();
    }
}
