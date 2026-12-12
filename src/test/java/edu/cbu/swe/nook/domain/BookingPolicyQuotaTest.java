package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * CR-01 / SR-16 / BR-10 (instructor change challenge, Topic 1): a student may hold at most
 * 4 hours (240 min) of bookings per calendar day across all rooms. Staff are exempt.
 */
class BookingPolicyQuotaTest {

    static final AppUser STUDENT = new AppUser("ayse", "Ayşe", "x", Role.STUDENT);
    static final AppUser STAFF = new AppUser("desk", "Desk", "x", Role.STAFF);
    private final BookingPolicy policy = new BookingPolicy(BookingRules.defaults());

    static TimeSlot hours(double h) {
        LocalDateTime start = LocalDateTime.parse("2026-12-15T10:00");
        return new TimeSlot(start, start.plusMinutes((long) (h * 60)));
    }

    @Test
    void firstBookingOfTheDayIsWithinQuota() {
        assertThatCode(() -> policy.checkDailyQuota(STUDENT, hours(3), 0)).doesNotThrowAnyException();
    }

    @Test
    void reachingExactlyFourHoursIsAllowed() {
        assertThatCode(() -> policy.checkDailyQuota(STUDENT, hours(1), 180)).doesNotThrowAnyException();
    }

    @Test
    void goingThirtyMinutesOverTheQuotaIsRejected() {
        assertThatThrownBy(() -> policy.checkDailyQuota(STUDENT, hours(1.5), 180))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.QUOTA_EXCEEDED);
    }

    @Test
    void aStudentWhoUsedTheWholeQuotaCannotAddEvenTheMinimum() {
        assertThatThrownBy(() -> policy.checkDailyQuota(STUDENT, hours(0.5), 240))
                .extracting("code").isEqualTo(ViolationCode.QUOTA_EXCEEDED);
    }

    @Test
    void staffAreNotLimited() {
        assertThatCode(() -> policy.checkDailyQuota(STAFF, hours(3), 600)).doesNotThrowAnyException();
    }
}
