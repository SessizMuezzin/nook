package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * SR-12 / BR-09: a booking in progress can be ended early by its owner or staff;
 * the end time becomes "now" so the rest of the interval is free again (proposal scenario, 15:10).
 * Booking under test: Zeynep, room A-1, 2026-12-15 14:00-16:00.
 */
class ReservationEndNowTest {

    static final Room A1 = new Room("A-1", "Group study room A-1", RoomType.STUDY_ROOM, 6);
    static final AppUser ZEYNEP = new AppUser("zeynep", "Zeynep", "x", Role.STUDENT);
    static final AppUser EMRE = new AppUser("emre", "Emre", "x", Role.STUDENT);
    static final AppUser DESK = new AppUser("desk", "Front desk", "x", Role.STAFF);
    static final LocalDateTime START = LocalDateTime.parse("2026-12-15T14:00");
    static final LocalDateTime END = LocalDateTime.parse("2026-12-15T16:00");

    static Reservation booking() {
        return Reservation.book(A1, ZEYNEP, new TimeSlot(START, END), START.minusMinutes(10));
    }

    @Test
    void ownerEndsABookingInProgressAndTheRestIsFreed() {
        Reservation r = booking();
        LocalDateTime now = LocalDateTime.parse("2026-12-15T15:10");
        r.endNow(ZEYNEP, now);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ENDED_EARLY);
        assertThat(r.getEndTime()).isEqualTo(now);
        assertThat(r.getStartTime()).isEqualTo(START);
        assertThat(r.getClosedBy()).isEqualTo("zeynep");
        assertThat(r.slot().overlaps(new TimeSlot(now, END))).isFalse();
    }

    @Test
    void staffMayEndSomeoneElsesBooking() {
        Reservation r = booking();
        r.endNow(DESK, START.plusMinutes(30), "Room maintenance");
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ENDED_EARLY);
        assertThat(r.getClosedBy()).isEqualTo("desk");
        assertThat(r.getClosedReason()).isEqualTo("Room maintenance");
    }

    @Test
    void anotherStudentMayNotEndIt() {
        Reservation r = booking();
        assertThatThrownBy(() -> r.endNow(EMRE, START.plusMinutes(30)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.NOT_ALLOWED);
        assertThat(r.getEndTime()).isEqualTo(END);
    }

    @Test
    void aBookingThatHasNotStartedCannotBeEnded() {
        Reservation r = booking();
        assertThatThrownBy(() -> r.endNow(ZEYNEP, START))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.NOT_IN_PROGRESS);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
    }

    @Test
    void aBookingThatIsOverCannotBeEnded() {
        Reservation r = booking();
        assertThatThrownBy(() -> r.endNow(ZEYNEP, END))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.NOT_IN_PROGRESS);
        assertThat(r.getEndTime()).isEqualTo(END);
    }

    @Test
    void aCancelledBookingCannotBeEnded() {
        Reservation r = booking();
        r.cancel(ZEYNEP, START.minusMinutes(5));
        assertThatThrownBy(() -> r.endNow(ZEYNEP, START.plusMinutes(5)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.INVALID_STATE);
    }
}
