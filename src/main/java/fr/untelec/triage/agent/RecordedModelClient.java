package fr.untelec.triage.agent;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * "Recorded answers" mode: replays the answers stored in recorded_answers.json, with no model and no network.
 * For a text nobody recorded, it answers nothing, which leads to the fallback (R7).
 */
public class RecordedModelClient implements ModelClient {

    private static final String RESOURCE = "/recorded_answers.json";

    private final Map<String, String> answersByText = new HashMap<>();

    public RecordedModelClient() {
        try (InputStream file = RecordedModelClient.class.getResourceAsStream(RESOURCE)) {
            if (file == null) {
                throw new IllegalStateException("Missing resource " + RESOURCE);
            }
            JsonNode entries = JsonMapper.builder().build().readTree(file);
            for (JsonNode entry : entries) {
                answersByText.put(key(entry.get("text").asString()), entry.get("answer").toString());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public String complete(String instructions, String reportText) {
        return answersByText.getOrDefault(key(reportText), "");
    }

    private static String key(String text) {
        return text.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
