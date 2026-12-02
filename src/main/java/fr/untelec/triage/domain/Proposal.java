package fr.untelec.triage.domain;

/**
 * What the agent is allowed to say about a report, and nothing more.
 * There is no status and no "out of service" here: the agent cannot express a decision (R10).
 */
public record Proposal(
        Language language,
        Category category,
        Urgency urgency,
        String unit,
        String summaryFr,
        String summaryEs,
        boolean needsReview) {

    private static final int SUMMARY_MAX_LENGTH = 120;

    /** R7: used whenever the model answer cannot be trusted. */
    public static Proposal fallback(String reportText) {
        String summary = shorten(reportText);
        return new Proposal(null, Category.OTHER, Urgency.NORMAL, "", summary, summary, true);
    }

    private static String shorten(String text) {
        String trimmed = text == null ? "" : text.strip();
        return trimmed.length() <= SUMMARY_MAX_LENGTH ? trimmed : trimmed.substring(0, SUMMARY_MAX_LENGTH);
    }
}
