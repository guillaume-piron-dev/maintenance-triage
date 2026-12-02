package fr.untelec.triage.agent;

import fr.untelec.triage.domain.Proposal;

/**
 * R10: the agent can only return a proposal.
 * It receives no repository and no service, so it has no way to validate, delete or change a ticket.
 */
public interface TriageAgent {

    Proposal propose(String reportText);
}
