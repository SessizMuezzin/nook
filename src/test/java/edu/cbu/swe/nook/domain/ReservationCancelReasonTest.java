package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** NOOK-18 / SR-21 (member kit M-2): staff give a reason when they cancel someone else's booking. */
class ReservationCancelReasonTest {

    static final Room B2 = new Room("B-2", "Group study room B-2", RoomType.STUDY_ROOM, 6);
    static final AppUser AYSE = new AppUser("ayse", "Ayşe", "x", Role.STUDENT);
    static final AppUser DESK = new AppUser("desk", "Front desk", "x", Role.STAFF);
    static final LocalDateTime START = LocalDateTime.parse("2026-12-15T14:00");
    static final LocalDateTime NOW = START.minusHours(2);

    static Reservation aysesBooking() {
        return Reservation.book(B2, AYSE, new TimeSlot(START, START.plusHours(1)), START.minusDays(1));
    }

    @Test
    void staffWithoutReasonIsRefusedAndTheBookingStaysActive() {
        Reservation r = aysesBooking();
        assertThatThrownBy(() -> r.cancel(DESK, NOW, "  "))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.REASON_REQUIRED);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
    }

    @Test
    void staffWithReasonCancelsAndTheReasonIsStored() {
        Reservation r = aysesBooking();
        r.cancel(DESK, NOW, "Room flooded");
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(r.getClosedReason()).isEqualTo("Room flooded");
    }

    @Test
    void reasonLongerThan200CharactersIsRefused() {
        Reservation r = aysesBooking();
        assertThatThrownBy(() -> r.cancel(DESK, NOW, "x".repeat(201)))
                .isInstanceOf(BookingRuleViolation.class)
                .extracting("code").isEqualTo(ViolationCode.REASON_REQUIRED);
    }

    @Test
    void reasonOfExactly200CharactersIsAccepted() {
        // review of PR #17: the upper boundary itself
        Reservation r = aysesBooking();
        r.cancel(DESK, NOW, "x".repeat(200));
        assertThat(r.getClosedReason()).hasSize(200);
    }

    @Test
    void reasonIsTrimmedBeforeItsLengthIsChecked() {
        // review of PR #17: 200 characters plus surrounding spaces is still 200 characters
        Reservation r = aysesBooking();
        r.cancel(DESK, NOW, "  " + "x".repeat(200) + "  ");
        assertThat(r.getClosedReason()).hasSize(200);
    }

    @Test
    void ownerNeedsNoReason() {
        Reservation r = aysesBooking();
        r.cancel(AYSE, NOW, null);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }
}
