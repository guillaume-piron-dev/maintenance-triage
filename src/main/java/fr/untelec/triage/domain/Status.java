package fr.untelec.triage.domain;

/** R8: a ticket starts PROPOSED; only the manager moves it to VALIDATED or REJECTED. */
public enum Status {
    PROPOSED,
    VALIDATED,
    REJECTED
}
