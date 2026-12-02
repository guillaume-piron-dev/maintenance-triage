package fr.untelec.triage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/** The three routes of the specification (section 6), through HTTP, in "recorded answers" mode. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping mappings;

    private String submit(String text) throws Exception {
        return mvc.perform(post("/signalements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"" + text + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void submittingAReportReturnsAProposedTicket() throws Exception {
        mvc.perform(post("/signalements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"la ducha de la 12 pierde agua\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.reportText").value("la ducha de la 12 pierde agua"))
                .andExpect(jsonPath("$.language").value("ES"))
                .andExpect(jsonPath("$.category").value("PLUMBING"))
                .andExpect(jsonPath("$.urgency").value("HIGH"))
                .andExpect(jsonPath("$.unit").value("12"))
                .andExpect(jsonPath("$.summaryFr").isNotEmpty())
                .andExpect(jsonPath("$.summaryEs").isNotEmpty())
                .andExpect(jsonPath("$.status").value("PROPOSED"))
                .andExpect(jsonPath("$.needsReview").value(false))
                .andExpect(jsonPath("$.incomplete").value(false));
    }

    @Test
    void r1_aTooShortReportIsRefusedWithAClearMessage() throws Exception {
        mvc.perform(post("/signalements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"eau\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void theManagerValidatesWithACorrection() throws Exception {
        int id = JsonPath.read(submit("no hay luz en la parcela 42"), "$.id");

        mvc.perform(post("/tickets/" + id + "/decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"action\":\"VALIDATE\",\"urgency\":\"NORMAL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VALIDATED"))
                .andExpect(jsonPath("$.urgency").value("NORMAL"))
                .andExpect(jsonPath("$.proposed.urgency").value("HIGH"))
                .andExpect(jsonPath("$.decidedAt").isNotEmpty());
    }

    @Test
    void r8_decidingTwiceIsAConflict() throws Exception {
        int id = JsonPath.read(submit("el inodoro de la 18 está atascado"), "$.id");
        String reject = "{\"action\":\"REJECT\"}";

        mvc.perform(post("/tickets/" + id + "/decision").contentType(MediaType.APPLICATION_JSON).content(reject))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
        mvc.perform(post("/tickets/" + id + "/decision").contentType(MediaType.APPLICATION_JSON).content(reject))
                .andExpect(status().isConflict());
    }

    @Test
    void decidingAnUnknownTicketIsNotFound() throws Exception {
        mvc.perform(post("/tickets/999999/decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"action\":\"VALIDATE\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void anUnknownActionIsABadRequest() throws Exception {
        int id = JsonPath.read(submit("falta una silla en la terraza"), "$.id");

        mvc.perform(post("/tickets/" + id + "/decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"action\":\"DELETE\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ticketsCanBeListedByStatus() throws Exception {
        int id = JsonPath.read(submit("clim en panne au mobil-home 7"), "$.id");

        mvc.perform(get("/tickets").param("status", "PROPOSED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")].status").value("PROPOSED"));
        mvc.perform(get("/tickets").param("status", "VALIDATED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());
    }

    @Test
    void r10_theApiExposesExactlyTheThreeRoutesOfTheSpecification() {
        Set<String> routes = new TreeSet<>();
        mappings.getHandlerMethods().forEach((info, method) -> {
            if (method.getBeanType().getPackageName().startsWith("fr.untelec.triage")) {
                info.getMethodsCondition().getMethods().forEach(httpMethod ->
                        info.getPathPatternsCondition().getPatternValues().forEach(path ->
                                routes.add(httpMethod + " " + path)));
            }
        });

        assertThat(routes).containsExactlyInAnyOrder(
                "POST /signalements",
                "GET /tickets",
                "POST /tickets/{id}/decision");
    }
}
