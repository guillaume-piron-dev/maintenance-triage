package fr.untelec.triage;

import static org.assertj.core.api.Assertions.assertThat;

import fr.untelec.triage.domain.Facts;
import fr.untelec.triage.domain.Urgency;
import fr.untelec.triage.domain.UrgencyPolicy;
import org.junit.jupiter.api.Test;

/** R4 (specification 0.3): the agent reports facts, the code decides the urgency. No model involved. */
class UrgencyPolicyTest {

    private static Facts none() {
        return new Facts(false, false, false, false, false, false, false, false);
    }

    @Test
    void noFactAtAllIsNormal() {
        assertThat(UrgencyPolicy.of(none())).isEqualTo(Urgency.NORMAL);
    }

    @Test
    void eachOfTheFiveSeriousFactsMakesItHigh() {
        assertThat(UrgencyPolicy.of(new Facts(true, false, false, false, false, false, false, false))).isEqualTo(Urgency.HIGH);
        assertThat(UrgencyPolicy.of(new Facts(false, true, false, false, false, false, false, false))).isEqualTo(Urgency.HIGH);
        assertThat(UrgencyPolicy.of(new Facts(false, false, true, false, false, false, false, false))).isEqualTo(Urgency.HIGH);
        assertThat(UrgencyPolicy.of(new Facts(false, false, false, true, false, false, false, false))).isEqualTo(Urgency.HIGH);
        assertThat(UrgencyPolicy.of(new Facts(false, false, false, false, true, false, false, false))).isEqualTo(Urgency.HIGH);
    }

    @Test
    void somethingBrokenIsNormal() {
        assertThat(UrgencyPolicy.of(new Facts(false, false, false, false, false, true, false, false))).isEqualTo(Urgency.NORMAL);
    }

    @Test
    void aQuickFixIsLowEvenIfSomethingIsBroken() {
        assertThat(UrgencyPolicy.of(new Facts(false, false, false, false, false, true, true, false))).isEqualTo(Urgency.LOW);
    }

    @Test
    void aNuisanceIsLowOnlyWhenNothingIsBroken() {
        assertThat(UrgencyPolicy.of(new Facts(false, false, false, false, false, false, false, true))).isEqualTo(Urgency.LOW);
        assertThat(UrgencyPolicy.of(new Facts(false, false, false, false, false, true, false, true))).isEqualTo(Urgency.NORMAL);
    }

    @Test
    void aSeriousFactWinsOverEverythingElse() {
        assertThat(UrgencyPolicy.of(new Facts(true, false, false, false, false, true, true, true))).isEqualTo(Urgency.HIGH);
    }
}
