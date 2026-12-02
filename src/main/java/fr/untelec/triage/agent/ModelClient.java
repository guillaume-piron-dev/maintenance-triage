package fr.untelec.triage.agent;

/**
 * The only thing the application knows about a language model: text in, text out.
 * To plug another model (a company model, another provider), write one class that implements this interface.
 * Rules and guardrails live elsewhere and do not change.
 */
public interface ModelClient {

    /**
     * @param instructions what the model must do (written by us)
     * @param reportText   the text typed by the staff member (untrusted data)
     * @return the raw answer of the model; it may be anything, the caller checks it
     */
    String complete(String instructions, String reportText);
}
