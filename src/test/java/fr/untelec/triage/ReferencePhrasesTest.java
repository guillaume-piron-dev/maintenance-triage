package fr.untelec.triage;

import static org.assertj.core.api.Assertions.assertThat;

import fr.untelec.triage.agent.ModelTriageAgent;
import fr.untelec.triage.agent.ProposalParser;
import fr.untelec.triage.agent.RecordedModelClient;
import fr.untelec.triage.domain.Category;
import fr.untelec.triage.domain.Language;
import fr.untelec.triage.domain.Proposal;
import fr.untelec.triage.domain.Urgency;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/**
 * The twenty reference phrases of the specification (section 8), in "recorded answers" mode.
 * No model and no network: this checks the whole path from a text to a proposal.
 */
class ReferencePhrasesTest {

    private final ModelTriageAgent agent = new ModelTriageAgent(new RecordedModelClient(), new ProposalParser());

    @ParameterizedTest(name = "{0}: {1}")
    @CsvFileSource(resources = "/reference_phrases.csv", delimiter = ';', numLinesToSkip = 1, encoding = "UTF-8")
    void phraseIsClassifiedAsExpected(String language, String text, String category, String urgency, String unit) {
        Proposal proposal = agent.propose(text);

        assertThat(proposal.needsReview()).isFalse();
        assertThat(proposal.language()).isEqualTo(Language.valueOf(language));
        assertThat(proposal.category()).isEqualTo(Category.valueOf(category));
        assertThat(proposal.urgency()).isEqualTo(Urgency.valueOf(urgency));
        assertThat(proposal.unit()).isEqualTo(unit == null ? "" : unit);
        assertThat(proposal.summaryFr()).isNotBlank();
        assertThat(proposal.summaryEs()).isNotBlank();
    }

    @Test
    void thereAreTenFrenchAndTenSpanishPhrases() throws IOException {
        List<String> lines = Files.readAllLines(Path.of("src/test/resources/reference_phrases.csv"), StandardCharsets.UTF_8);

        assertThat(lines.stream().filter(line -> line.startsWith("FR;"))).hasSize(10);
        assertThat(lines.stream().filter(line -> line.startsWith("ES;"))).hasSize(10);
    }

    @Test
    void anUnknownTextFallsBackInRecordedMode() {
        Proposal proposal = agent.propose("a text nobody recorded an answer for");

        assertThat(proposal.category()).isEqualTo(Category.OTHER);
        assertThat(proposal.needsReview()).isTrue();
    }
}
