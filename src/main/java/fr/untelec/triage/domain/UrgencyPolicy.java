package fr.untelec.triage.domain;

/**
 * R4 (specification 0.3): the urgency rule, in code, where it can be read, tested and changed by the team.
 * The model only answers factual questions; it never decides the urgency itself.
 */
public final class UrgencyPolicy {

    private UrgencyPolicy() {
    }

    public static Urgency of(Facts facts) {
        if (facts.danger() || facts.waterLeaking() || facts.noPower() || facts.guestsLockedOut() || facts.unitUnusable()) {
            return Urgency.HIGH;
        }
        if (facts.quickFix() || (facts.nuisanceOnly() && !facts.broken())) {
            return Urgency.LOW;
        }
        return Urgency.NORMAL;
    }
}
