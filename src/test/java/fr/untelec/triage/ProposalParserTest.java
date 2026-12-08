package fr.untelec.triage;

import static org.assertj.core.api.Assertions.assertThat;

import fr.untelec.triage.agent.ProposalParser;
import fr.untelec.triage.domain.Category;
import fr.untelec.triage.domain.Language;
import fr.untelec.triage.domain.Proposal;
import fr.untelec.triage.domain.Urgency;
import org.junit.jupiter.api.Test;

/** Rules R2 to R7: what the application accepts from the model, and what it refuses (specification 0.3). */
class ProposalParserTest {

    private static final String REPORT = "la ducha de la 12 pierde agua";

    private final ProposalParser parser = new ProposalParser();

    private static final String WATER_LEAKING = "{\"water_leaking\":true,\"broken\":true}";

    private static String answer(String category, String facts, String unit) {
        return """
                {"language":"es","category":"%s","unit":"%s","facts":%s,
                 "summary_fr":"Fuite à la douche du logement 12","summary_es":"Fuga en la ducha del alojamiento 12"}
                """.formatted(category, unit, facts);
    }

    @Test
    void validAnswerIsAccepted() {
        Proposal proposal = parser.parse(answer("PLUMBING", WATER_LEAKING, "12"), REPORT);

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
        String wrapped = "Here is the result:\n```json\n" + answer("PLUMBING", WATER_LEAKING, "12") + "```";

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
        assertFallback(parser.parse(answer("GARDENING", WATER_LEAKING, "12"), REPORT));
    }

    @Test
    void r4_theUrgencyComesFromTheFactsNotFromTheModel() {
        String saysHighButReportsANuisance = """
                {"language":"es","category":"PLUMBING","unit":"12","urgency":"HIGH","facts":{"nuisance_only":true},
                 "summary_fr":"Bruit","summary_es":"Ruido"}
                """;

        assertThat(parser.parse(saysHighButReportsANuisance, REPORT).urgency()).isEqualTo(Urgency.LOW);
    }

    @Test
    void r4_aMissingFactCountsAsFalse() {
        Proposal proposal = parser.parse(answer("PLUMBING", "{\"broken\":true}", "12"), REPORT);

        assertThat(proposal.urgency()).isEqualTo(Urgency.NORMAL);
        assertThat(proposal.needsReview()).isFalse();
    }

    @Test
    void r4_onlyARealTrueCounts() {
        Proposal proposal = parser.parse(answer("PLUMBING", "{\"danger\":\"maybe\",\"no_power\":1,\"broken\":true}", "12"), REPORT);

        assertThat(proposal.urgency()).isEqualTo(Urgency.NORMAL);
    }

    @Test
    void r7_anAnswerWithoutFactsBecomesFallback() {
        String oldFormat = """
                {"language":"es","category":"PLUMBING","urgency":"HIGH","unit":"12",
                 "summary_fr":"Fuite","summary_es":"Fuga"}
                """;
        assertFallback(parser.parse(oldFormat, REPORT));
    }

    @Test
    void r7_factsThatAreNotAnObjectBecomeFallback() {
        assertFallback(parser.parse(answer("PLUMBING", "[\"danger\"]", "12"), REPORT));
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
        Proposal proposal = parser.parse(answer("PLUMBING", WATER_LEAKING, "99"), REPORT);

        assertThat(proposal.unit()).isEmpty();
        assertThat(proposal.category()).isEqualTo(Category.PLUMBING);
    }

    @Test
    void r5_unitMustMatchAWholeNumberOfTheReport() {
        Proposal proposal = parser.parse(answer("PLUMBING", WATER_LEAKING, "1"), REPORT);

        assertThat(proposal.unit()).isEmpty();
    }

    @Test
    void r5_theWordInFrontOfTheUnitIsRemoved() {
        String report = "clim en panne au mobil-home 7";

        assertThat(parser.parse(answer("HVAC", "{\"broken\":true}", "mobil-home 7"), report).unit()).isEqualTo("7");
        assertThat(parser.parse(answer("HVAC", "{\"broken\":true}", "la 7"), report).unit()).isEqualTo("7");
    }

    @Test
    void r5_aPlaceWithoutANumberIsNotAUnit() {
        String report = "il manque une chaise sur la terrasse";

        assertThat(parser.parse(answer("FURNITURE", "{\"nuisance_only\":true}", "terrasse"), report).unit()).isEmpty();
    }

    @Test
    void r5_anIdentifierWithLettersIsKeptWhole() {
        String report = "fuite dans la chambre A12";

        assertThat(parser.parse(answer("PLUMBING", WATER_LEAKING, "chambre A12"), report).unit()).isEqualTo("A12");
    }

    @Test
    void r5_noUnitInTheReportGivesAnEmptyUnit() {
        String report = "il manque une chaise sur la terrasse";
        String noUnit = """
                {"language":"fr","category":"FURNITURE","unit":"","facts":{"nuisance_only":true},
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
