package fr.untelec.triage.agent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** Calls a local model through the Ollama chat API. Nothing leaves the machine. */
public class OllamaModelClient implements ModelClient {

    private final RestClient http;
    private final String modelName;

    public OllamaModelClient(String baseUrl, String modelName, Duration timeout) {
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        requests.setReadTimeout(timeout);
        this.http = RestClient.builder().baseUrl(baseUrl).requestFactory(requests).build();
        this.modelName = modelName;
    }

    @Override
    public String complete(String instructions, String reportText) {
        Map<String, Object> request = Map.of(
                "model", modelName,
                "stream", false,
                "format", "json",
                "options", Map.of("temperature", 0),
                "messages", List.of(
                        Map.of("role", "system", "content", instructions),
                        Map.of("role", "user", "content", reportText)));

        ChatResponse response = http.post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ChatResponse.class);

        return response == null || response.message() == null ? "" : response.message().content();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ChatResponse(Message message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Message(String content) {
    }
}
