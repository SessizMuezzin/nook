package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * SR-07 / BR-05: a booking may not start in the past.
 * SR-08 / BR-06: a booking may start at most 14 days ahead (by calendar date).
 * "now" is fixed: Tuesday 2026-12-15 13:50.
 */
class BookingPolicyTimingTest {

    private static final LocalDateTime NOW = LocalDateTime.parse("2026-12-15T13:50");
    private final BookingPolicy policy = new BookingPolicy(BookingRules.defaults());

    private static TimeSlot slot(String from, String to) {
        return new TimeSlot(LocalDateTime.parse(from), LocalDateTime.parse(to));
    }

    @Test
    void bookingLaterTodayIsAccepted() {
        assertThatCode(() -> policy.checkTiming(slot("2026-12-15T14:00", "2026-12-15T16:00"), NOW))
                .doesNotThrowAnyException();
    }

    @Test
    void bookingStartingExactlyNowIsAccepted() {
        LocalDateTime now = LocalDateTime.parse("2026-12-15T14:00");
        assertThatCode(() -> policy.checkTiming(slot("2026-12-15T14:00", "2026-12-15T15:00"), now))
                .doesNotThrowAnyException();
    }

    @Test
    void bookingThatAlreadyStartedIsRejected() {
        assertThatThrownBy(() -> policy.checkTiming(slot("2026-12-15T13:30", "2026-12-15T14:30"), NOW))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.IN_THE_PAST);
    }

    @Test
    void bookingOnAnEarlierDayIsRejected() {
        assertThatThrownBy(() -> policy.checkTiming(slot("2026-12-14T10:00", "2026-12-14T11:00"), NOW))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.IN_THE_PAST);
    }

    @Test
    void bookingOnTheLastDayOfTheHorizonIsAccepted() {
        // 15 Dec + 14 days = 29 Dec, any time that day
        assertThatCode(() -> policy.checkTiming(slot("2026-12-29T20:00", "2026-12-29T22:00"), NOW))
                .doesNotThrowAnyException();
    }

    @Test
    void bookingOneDayBeyondTheHorizonIsRejected() {
        assertThatThrownBy(() -> policy.checkTiming(slot("2026-12-30T08:00", "2026-12-30T09:00"), NOW))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.BEYOND_BOOKING_HORIZON);
    }
}
