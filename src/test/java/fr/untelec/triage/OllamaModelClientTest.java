package fr.untelec.triage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import fr.untelec.triage.agent.OllamaModelClient;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Checks the Ollama plug against a fake local server: what is sent, and what is read back.
 * No real model is needed here. The real model is evaluated by ModelEvaluationTest.
 */
class OllamaModelClientTest {

    private HttpServer server;
    private final AtomicReference<String> receivedPath = new AtomicReference<>();
    private final AtomicReference<String> receivedBody = new AtomicReference<>();
    private volatile int answerStatus = 200;
    private volatile String answerBody = "";

    @BeforeEach
    void startFakeServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            receivedPath.set(exchange.getRequestURI().getPath());
            receivedBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] bytes = answerBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(answerStatus, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopFakeServer() {
        server.stop(0);
    }

    private OllamaModelClient client() {
        return new OllamaModelClient(
                "http://127.0.0.1:" + server.getAddress().getPort(), "some-local-model", Duration.ofSeconds(5));
    }

    @Test
    void sendsTheChatRequestAndReturnsTheContentOfTheAnswer() {
        answerBody = """
                {"model":"some-local-model","created_at":"2026-12-02T12:00:00Z",
                 "message":{"role":"assistant","content":"{\\"category\\":\\"PLUMBING\\"}"},"done":true}
                """;

        String answer = client().complete("the instructions", "la ducha de la 12 pierde agua");

        assertThat(answer).isEqualTo("{\"category\":\"PLUMBING\"}");
        assertThat(receivedPath.get()).isEqualTo("/api/chat");
        assertThat(receivedBody.get())
                .contains("\"model\":\"some-local-model\"")
                .contains("\"stream\":false")
                .contains("the instructions")
                .contains("la ducha de la 12 pierde agua");
    }

    @Test
    void aServerErrorIsReportedAsAnException() {
        answerStatus = 500;
        answerBody = "{\"error\":\"model not found\"}";

        assertThatThrownBy(() -> client().complete("the instructions", "no hay luz en la parcela 42"))
                .isInstanceOf(RuntimeException.class);
    }
}
