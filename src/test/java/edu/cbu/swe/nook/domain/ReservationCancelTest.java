package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * SR-11 / BR-07: only the owner or staff may cancel, and only until the booking starts.
 * Booking under test: Ayşe, room B-2, 2026-12-15 14:00-15:00.
 */
class ReservationCancelTest {

    static final Room B2 = new Room("B-2", "Group study room B-2", RoomType.STUDY_ROOM, 6);
    static final AppUser AYSE = new AppUser("ayse", "Ayşe", "x", Role.STUDENT);
    static final AppUser MERT = new AppUser("mert", "Mert", "x", Role.STUDENT);
    static final AppUser DESK = new AppUser("desk", "Front desk", "x", Role.STAFF);
    static final LocalDateTime START = LocalDateTime.parse("2026-12-15T14:00");

    static Reservation booking() {
        return Reservation.book(B2, AYSE, new TimeSlot(START, START.plusHours(1)), START.minusDays(1));
    }

    @Test
    void ownerCancelsBeforeStart() {
        Reservation r = booking();
        r.cancel(AYSE, START.minusMinutes(10));
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(r.getClosedBy()).isEqualTo("ayse");
        assertThat(r.getClosedAt()).isEqualTo(START.minusMinutes(10));
        assertThat(r.holdsRoom()).isFalse();
    }

    @Test
    void staffCancelsSomeoneElsesBooking() {
        Reservation r = booking();
        r.cancel(DESK, START.minusHours(2), "Event in B-2"); // NOOK-18: staff now give a reason
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(r.getClosedBy()).isEqualTo("desk");
    }

    @Test
    void anotherStudentMayNotCancel() {
        Reservation r = booking();
        assertThatThrownBy(() -> r.cancel(MERT, START.minusHours(2)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.NOT_ALLOWED);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(r.getClosedBy()).isNull();
    }

    @Test
    void cancellingAtTheStartMinuteIsStillAllowed() {
        Reservation r = booking();
        r.cancel(AYSE, START);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void thirtySecondsAfterTheStartIsAlreadyTooLate() {
        // review of PR #6/#7: the rule compares instants, not minutes
        Reservation r = booking();
        assertThatThrownBy(() -> r.cancel(AYSE, START.plusSeconds(30)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.ALREADY_STARTED);
    }

    @Test
    void cancellingAfterTheStartIsRefused() {
        Reservation r = booking();
        assertThatThrownBy(() -> r.cancel(AYSE, START.plusMinutes(1)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.ALREADY_STARTED);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
    }

    @Test
    void staffMayNotCancelAfterTheStartEither() {
        Reservation r = booking();
        assertThatThrownBy(() -> r.cancel(DESK, START.plusMinutes(5)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.ALREADY_STARTED);
    }

    @Test
    void aCancelledBookingCannotBeCancelledAgain() {
        Reservation r = booking();
        r.cancel(AYSE, START.minusHours(1));
        assertThatThrownBy(() -> r.cancel(DESK, START.minusMinutes(30)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.INVALID_STATE);
        assertThat(r.getClosedBy()).isEqualTo("ayse");
    }
}
