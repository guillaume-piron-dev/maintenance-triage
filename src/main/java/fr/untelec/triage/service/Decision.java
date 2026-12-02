package fr.untelec.triage.service;

import fr.untelec.triage.domain.Category;
import fr.untelec.triage.domain.Urgency;

/**
 * What the manager decides about a proposed ticket.
 * The three correction fields are optional and only allowed when validating (R9).
 */
public record Decision(Action action, Category category, Urgency urgency, String unit) {

    public enum Action {
        VALIDATE,
        REJECT
    }

    public static Decision validate() {
        return new Decision(Action.VALIDATE, null, null, null);
    }

    public static Decision validateWith(Category category, Urgency urgency, String unit) {
        return new Decision(Action.VALIDATE, category, urgency, unit);
    }

    public static Decision reject() {
        return new Decision(Action.REJECT, null, null, null);
    }

    boolean hasCorrections() {
        return category != null || urgency != null || unit != null;
    }
}
