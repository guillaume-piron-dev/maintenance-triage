package fr.untelec.triage.web;

import fr.untelec.triage.domain.Status;
import fr.untelec.triage.service.Decision;
import fr.untelec.triage.service.TicketService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @GetMapping("/tickets")
    public List<TicketView> list(@RequestParam(required = false) Status status) {
        return service.list(status).stream().map(TicketView::of).toList();
    }

    /** The manager validates (with optional corrections) or rejects. This is the only way a status changes. */
    @PostMapping("/tickets/{id}/decision")
    public TicketView decide(@PathVariable long id, @RequestBody Decision decision) {
        return TicketView.of(service.decide(id, decision));
    }
}
