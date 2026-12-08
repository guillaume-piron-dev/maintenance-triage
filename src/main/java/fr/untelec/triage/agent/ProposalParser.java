package fr.untelec.triage.agent;

import fr.untelec.triage.domain.Category;
import fr.untelec.triage.domain.Facts;
import fr.untelec.triage.domain.Language;
import fr.untelec.triage.domain.Proposal;
import fr.untelec.triage.domain.Urgency;
import fr.untelec.triage.domain.UrgencyPolicy;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Turns the raw answer of a model into a Proposal, or into the fallback when the answer cannot be trusted.
 * This is where rules R2 to R7 are enforced: the model suggests, this class checks.
 * Since specification 0.3 the model reports facts and the urgency is computed by {@link UrgencyPolicy}.
 */
@Component
public class ProposalParser {

    private final JsonMapper json = JsonMapper.builder().build();

    public Proposal parse(String rawAnswer, String reportText) {
        JsonNode node = readJsonObject(rawAnswer);
        if (node == null) {
            return Proposal.fallback(reportText);
        }

        Language language = enumValue(Language.class, text(node, "language"));
        Category category = enumValue(Category.class, text(node, "category"));
        JsonNode factsNode = node.get("facts");
        String summaryFr = text(node, "summary_fr");
        String summaryEs = text(node, "summary_es");

        // R7: any value outside the lists, missing facts or a missing summary make the whole answer untrustworthy.
        if (language == null || category == null || factsNode == null || !factsNode.isObject()
                || summaryFr.isEmpty() || summaryEs.isEmpty()) {
            return Proposal.fallback(reportText);
        }

        // R4: the model never chooses the urgency, even if its answer contains one.
        Urgency urgency = UrgencyPolicy.of(readFacts(factsNode));

        // R5: a unit is an identifier with a number, really written in the report. Anything else is dropped.
        String unit = identifierOf(text(node, "unit"));
        if (!isWrittenIn(unit, reportText)) {
            unit = "";
        }

        return new Proposal(language, category, urgency, unit, summaryFr, summaryEs, false);
    }

    /** Models often wrap their JSON in a sentence or in ``` marks: keep what is between the first { and the last }. */
    private JsonNode readJsonObject(String rawAnswer) {
        if (rawAnswer == null) {
            return null;
        }
        int start = rawAnswer.indexOf('{');
        int end = rawAnswer.lastIndexOf('}');
        if (start < 0 || end <= start) {
            return null;
        }
        try {
            JsonNode node = json.readTree(rawAnswer.substring(start, end + 1));
            return node.isObject() ? node : null;
        } catch (JacksonException unreadable) {
            return null;
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull() || value.isContainer()) {
            return "";
        }
        return value.asString().strip();
    }

    private static <E extends Enum<E>> E enumValue(Class<E> type, String value) {
        try {
            return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException outsideTheList) {
            return null;
        }
    }

    /** Only a real JSON true counts: "maybe", 1 or a missing field all mean false. */
    private static Facts readFacts(JsonNode facts) {
        boolean[] values = new boolean[Facts.FIELD_NAMES.size()];
        for (int i = 0; i < values.length; i++) {
            JsonNode value = facts.get(Facts.FIELD_NAMES.get(i));
            values[i] = value != null && value.isBoolean() && value.asBoolean();
        }
        return new Facts(values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7]);
    }

    /** "mobil-home 7" becomes "7", "chambre A12" becomes "A12", "terrasse" becomes "" (no number, so not a unit). */
    private static String identifierOf(String unit) {
        String[] words = unit.trim().split("\\s+");
        for (int i = words.length - 1; i >= 0; i--) {
            if (words[i].chars().anyMatch(Character::isDigit)) {
                return words[i];
            }
        }
        return "";
    }

    /** True when the unit appears in the report as a whole word or number ("1" is not written in "la 12"). */
    private static boolean isWrittenIn(String unit, String reportText) {
        if (unit.isEmpty() || reportText == null) {
            return false;
        }
        Pattern wholeToken = Pattern.compile(
                "(?<![\\p{L}\\p{N}])" + Pattern.quote(unit) + "(?![\\p{L}\\p{N}])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        return wholeToken.matcher(reportText).find();
    }
}
