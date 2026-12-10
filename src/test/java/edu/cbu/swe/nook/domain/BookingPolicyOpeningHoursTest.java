package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** SR-04 / BR-02: a booking must lie inside opening hours (08:00-22:00) on one day, and end after it starts. */
class BookingPolicyOpeningHoursTest {

    private final BookingPolicy policy = new BookingPolicy(BookingRules.defaults());

    private static TimeSlot slot(String from, String to) {
        return new TimeSlot(LocalDateTime.parse(from), LocalDateTime.parse(to));
    }

    @ParameterizedTest(name = "{0} - {1} is accepted")
    @CsvSource({
        "2026-12-15T08:00, 2026-12-15T09:00",   // opens at 08:00 (lower boundary)
        "2026-12-15T21:00, 2026-12-15T22:00",   // ends exactly at closing (upper boundary)
        "2026-12-15T12:00, 2026-12-15T13:30"
    })
    void intervalsInsideOpeningHoursAreAccepted(String from, String to) {
        assertThatCode(() -> policy.checkTimeRules(slot(from, to))).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0} - {1} is rejected")
    @CsvSource({
        "2026-12-15T07:30, 2026-12-15T08:30",   // starts before opening
        "2026-12-15T21:30, 2026-12-15T22:30",   // ends after closing
        "2026-12-15T21:30, 2026-12-16T08:30"    // crosses midnight
    })
    void intervalsOutsideOpeningHoursAreRejected(String from, String to) {
        assertThatThrownBy(() -> policy.checkTimeRules(slot(from, to)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.OUTSIDE_OPENING_HOURS);
    }

    @Test
    void endBeforeStartIsRejectedAsInvalidInterval() {
        assertThatThrownBy(() -> policy.checkTimeRules(slot("2026-12-15T11:00", "2026-12-15T10:00")))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.INVALID_INTERVAL);
    }

    @Test
    void emptyIntervalIsRejectedAsInvalidInterval() {
        assertThatThrownBy(() -> policy.checkTimeRules(slot("2026-12-15T11:00", "2026-12-15T11:00")))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.INVALID_INTERVAL);
    }
}
