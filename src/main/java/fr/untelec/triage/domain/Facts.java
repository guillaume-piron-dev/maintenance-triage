package fr.untelec.triage.domain;

import java.util.List;

/**
 * R4 (specification 0.3): what the agent reports about a problem, as yes / no answers.
 * The agent states facts; {@link UrgencyPolicy} turns them into an urgency.
 */
public record Facts(
        boolean danger,
        boolean waterLeaking,
        boolean noPower,
        boolean guestsLockedOut,
        boolean unitUnusable,
        boolean broken,
        boolean quickFix,
        boolean nuisanceOnly) {

    /** The names the model must use in its answer, in the order of the record. */
    public static final List<String> FIELD_NAMES = List.of(
            "danger",
            "water_leaking",
            "no_power",
            "guests_locked_out",
            "unit_unusable",
            "broken",
            "quick_fix",
            "nuisance_only");
}
