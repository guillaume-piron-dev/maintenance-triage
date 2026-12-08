package fr.untelec.triage.agent;

import static org.assertj.core.api.Assertions.assertThat;

import fr.untelec.triage.domain.Facts;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

/** Keeps the instructions and the parser in step, and keeps the held-out phrases out of the instructions. */
class TriagePromptTest {

    @Test
    void theInstructionsAskForEveryFactTheParserReads() {
        for (String fact : Facts.FIELD_NAMES) {
            assertThat(TriagePrompt.INSTRUCTIONS).as("fact %s", fact).contains("\"" + fact + "\"");
        }
    }

    @Test
    void theInstructionsNoLongerAskTheModelForAnUrgency() {
        assertThat(TriagePrompt.INSTRUCTIONS).doesNotContain("\"urgency\"");
    }

    @Test
    void noReferencePhraseIsCopiedIntoTheInstructions() throws Exception {
        List<String> lines = Files.readAllLines(Path.of("src/test/resources/reference_phrases.csv"), StandardCharsets.UTF_8);
        String instructions = TriagePrompt.INSTRUCTIONS.toLowerCase(Locale.ROOT);
        for (String line : lines.subList(1, lines.size())) {
            String phrase = line.split(";", -1)[1].toLowerCase(Locale.ROOT);
            assertThat(instructions).as("reference phrase copied: %s", phrase).doesNotContain(phrase);
        }
    }
}
