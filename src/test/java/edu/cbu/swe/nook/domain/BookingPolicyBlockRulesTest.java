package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** SR-14: maintenance blocks follow opening hours and the grid but have no maximum length. */
class BookingPolicyBlockRulesTest {

    private final BookingPolicy policy = new BookingPolicy(BookingRules.defaults());

    private static TimeSlot slot(String from, String to) {
        return new TimeSlot(LocalDateTime.parse("2026-12-15T" + from), LocalDateTime.parse("2026-12-15T" + to));
    }

    @Test
    void wholeDayBlockIsAllowed() {
        assertThatCode(() -> policy.checkBlockRules(slot("08:00", "22:00"))).doesNotThrowAnyException();
    }

    @Test
    void blockOutsideOpeningHoursIsRejected() {
        assertThatThrownBy(() -> policy.checkBlockRules(slot("07:30", "09:00")))
                .extracting("code").isEqualTo(ViolationCode.OUTSIDE_OPENING_HOURS);
    }

    @Test
    void blockOffTheGridIsRejected() {
        assertThatThrownBy(() -> policy.checkBlockRules(slot("09:10", "10:00")))
                .extracting("code").isEqualTo(ViolationCode.NOT_ON_GRID);
    }

    @Test
    void emptyBlockIsRejected() {
        assertThatThrownBy(() -> policy.checkBlockRules(slot("09:00", "09:00")))
                .extracting("code").isEqualTo(ViolationCode.INVALID_INTERVAL);
    }
}
