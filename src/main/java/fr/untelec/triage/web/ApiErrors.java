package fr.untelec.triage.web;

import fr.untelec.triage.service.InvalidDecisionException;
import fr.untelec.triage.service.InvalidReportException;
import fr.untelec.triage.service.TicketAlreadyDecidedException;
import fr.untelec.triage.service.TicketNotFoundException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns the errors of the service into HTTP answers with a readable message. */
@RestControllerAdvice
public class ApiErrors {

    @ExceptionHandler({InvalidReportException.class, InvalidDecisionException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String, String> badRequest(RuntimeException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(TicketNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Map<String, String> notFound(RuntimeException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(TicketAlreadyDecidedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String, String> conflict(RuntimeException e) {
        return Map.of("error", e.getMessage());
    }
}
