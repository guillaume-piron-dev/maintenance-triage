package fr.untelec.triage.agent;

import fr.untelec.triage.domain.Proposal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Asks the model, then lets the parser decide what can be kept. A model that fails never blocks a report (R7). */
@Component
public class ModelTriageAgent implements TriageAgent {

    private static final Logger log = LoggerFactory.getLogger(ModelTriageAgent.class);

    private final ModelClient model;
    private final ProposalParser parser;

    public ModelTriageAgent(ModelClient model, ProposalParser parser) {
        this.model = model;
        this.parser = parser;
    }

    @Override
    public Proposal propose(String reportText) {
        String rawAnswer;
        try {
            rawAnswer = model.complete(TriagePrompt.INSTRUCTIONS, reportText);
        } catch (RuntimeException modelFailure) {
            log.warn("The model did not answer, the ticket will be marked for review: {}", modelFailure.getMessage());
            return Proposal.fallback(reportText);
        }
        return parser.parse(rawAnswer, reportText);
    }
}
