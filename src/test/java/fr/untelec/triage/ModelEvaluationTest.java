package fr.untelec.triage;

import static org.assertj.core.api.Assertions.assertThat;

import fr.untelec.triage.agent.ModelTriageAgent;
import fr.untelec.triage.agent.OllamaModelClient;
import fr.untelec.triage.agent.ProposalParser;
import fr.untelec.triage.domain.Proposal;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Specification, section 8: a real local model must classify at least 17 of the 20 reference phrases.
 * Skipped by default because it needs Ollama running. To run it:
 *
 *   mvn test -Dexcluded.groups= -Dgroups=model -Dtriage.model.name=NAME_FROM_OLLAMA_LIST
 */
@Tag("model")
class ModelEvaluationTest {

    private static final int REQUIRED = 17;

    @Test
    void theLocalModelClassifiesAtLeastSeventeenPhrasesOutOfTwenty() throws IOException {
        String url = System.getProperty("triage.model.url", "http://localhost:11434");
        String name = System.getProperty("triage.model.name");
        assertThat(name).as("pass -Dtriage.model.name=<name shown by 'ollama list'>").isNotBlank();

        ModelTriageAgent agent = new ModelTriageAgent(
                new OllamaModelClient(url, name, Duration.ofSeconds(120)), new ProposalParser());

        List<String> lines = Files.readAllLines(Path.of("src/test/resources/reference_phrases.csv"), StandardCharsets.UTF_8);
        List<String> misses = new ArrayList<>();
        int total = 0;
        for (String line : lines.subList(1, lines.size())) {
            String[] expected = line.split(";", -1);
            Proposal proposal = agent.propose(expected[1]);
            String actual = proposal.category() + ";" + proposal.urgency() + ";" + proposal.unit();
            String wanted = expected[2] + ";" + expected[3] + ";" + expected[4];
            total++;
            if (!actual.equals(wanted)) {
                misses.add(expected[1] + " -> expected " + wanted + ", got " + actual);
            }
        }

        misses.forEach(System.out::println);
        System.out.println("Correct: " + (total - misses.size()) + " / " + total);
        assertThat(total - misses.size()).isGreaterThanOrEqualTo(REQUIRED);
    }
}
