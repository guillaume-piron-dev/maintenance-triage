package fr.untelec.triage.agent;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Chooses which model is plugged in, from application.properties. This is the only place that knows. */
@Configuration
public class AgentConfiguration {

    @Bean
    ModelClient modelClient(
            @Value("${triage.model.mode}") String mode,
            @Value("${triage.model.url}") String url,
            @Value("${triage.model.name}") String name,
            @Value("${triage.model.timeout-seconds}") long timeoutSeconds) {
        return switch (mode) {
            case "recorded" -> new RecordedModelClient();
            case "ollama" -> new OllamaModelClient(url, name, Duration.ofSeconds(timeoutSeconds));
            default -> throw new IllegalStateException(
                    "triage.model.mode must be 'recorded' or 'ollama', but was '" + mode + "'");
        };
    }
}
