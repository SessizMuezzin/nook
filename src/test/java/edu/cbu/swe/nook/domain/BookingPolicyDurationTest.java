package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * SR-05 / BR-03: a booking lasts between 30 minutes and 3 hours.
 * SR-06 / BR-04: start and end lie on the 30-minute grid (hh:00 or hh:30).
 */
class BookingPolicyDurationTest {

    private final BookingPolicy policy = new BookingPolicy(BookingRules.defaults());

    private static TimeSlot slot(String from, String to) {
        return new TimeSlot(LocalDateTime.parse("2026-12-15T" + from), LocalDateTime.parse("2026-12-15T" + to));
    }

    @ParameterizedTest(name = "{0}-{1} ({2}) is accepted")
    @CsvSource({
        "10:00, 10:30, minimum 30 min",
        "10:00, 13:00, maximum 3 h",
        "10:30, 12:00, 90 min on half hours"
    })
    void durationsWithinLimitsAreAccepted(String from, String to, String label) {
        assertThatCode(() -> policy.checkTimeRules(slot(from, to))).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0}-{1} ({2}) is rejected")
    @CsvSource({
        "10:00, 13:30, 3.5 h is one step above maximum",
        "09:00, 14:00, 5 h"
    })
    void durationsAboveMaximumAreRejected(String from, String to, String label) {
        assertThatThrownBy(() -> policy.checkTimeRules(slot(from, to)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.INVALID_DURATION);
    }

    @ParameterizedTest(name = "{0}-{1} ({2}) is rejected")
    @CsvSource({
        "10:00, 10:15, 15 min is below the 30 min grid step",
        "10:15, 11:00, start not on grid",
        "10:00, 10:45, end not on grid",
        "10:00, 11:00:30, end has seconds"
    })
    void intervalsOffTheGridAreRejected(String from, String to, String label) {
        assertThatThrownBy(() -> policy.checkTimeRules(slot(from, to)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.NOT_ON_GRID);
    }

    @Test
    void minimumDurationIsCheckedEvenWhenTheGridIsFiner() {
        // NOOK-21 (review finding): with the default 30-min grid a 15-min booking already fails NOT_ON_GRID,
        // so the minimum-duration check itself was never exercised. A 15-min grid isolates it.
        BookingPolicy fineGrid = new BookingPolicy(new BookingRules(
                java.time.LocalTime.of(8, 0), java.time.LocalTime.of(22, 0), 30, 180, 15, 14, 240));
        assertThatThrownBy(() -> fineGrid.checkTimeRules(new TimeSlot(
                LocalDateTime.parse("2026-12-15T10:00"), LocalDateTime.parse("2026-12-15T10:15"))))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.INVALID_DURATION);
    }
}
