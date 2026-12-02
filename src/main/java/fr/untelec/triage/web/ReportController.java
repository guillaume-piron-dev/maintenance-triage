package fr.untelec.triage.web;

import fr.untelec.triage.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {

    private final TicketService service;

    public ReportController(TicketService service) {
        this.service = service;
    }

    public record ReportRequest(String text) {
    }

    /** A staff member submits a report; the answer is the ticket proposed by the agent. */
    @PostMapping("/signalements")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketView submit(@RequestBody ReportRequest request) {
        return TicketView.of(service.submitReport(request.text()));
    }
}
