package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * CR-02 / SR-17..SR-19 / BR-11 (instructor change challenge, Topic 1: approval requirement for a
 * resource category). A student's booking of a COMPUTER_LAB starts as PENDING_APPROVAL and holds the
 * slot; staff approve (-> ACTIVE) or reject (-> REJECTED, slot free) before the start.
 * Study rooms and staff bookings are confirmed immediately, as before the change.
 */
class ReservationApprovalTest {

    static final Room LAB = new Room("LAB-1", "Computer lab 1", RoomType.COMPUTER_LAB, 20);
    static final Room STUDY = new Room("A-1", "Group study room A-1", RoomType.STUDY_ROOM, 6);
    static final AppUser EMRE = new AppUser("emre", "Emre", "x", Role.STUDENT);
    static final AppUser MERT = new AppUser("mert", "Mert", "x", Role.STUDENT);
    static final AppUser DESK = new AppUser("desk", "Desk", "x", Role.STAFF);
    static final LocalDateTime START = LocalDateTime.parse("2026-12-16T10:00");
    static final LocalDateTime BOOKED_AT = LocalDateTime.parse("2026-12-15T09:00");

    static Reservation labBooking() {
        return Reservation.book(LAB, EMRE, new TimeSlot(START, START.plusHours(2)), BOOKED_AT);
    }

    @Test
    void studentLabBookingWaitsForApprovalAndHoldsTheSlot() {
        Reservation r = labBooking();
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.PENDING_APPROVAL);
        assertThat(r.holdsRoom()).isTrue();
    }

    @Test
    void studyRoomBookingIsStillConfirmedImmediately() {
        Reservation r = Reservation.book(STUDY, EMRE, new TimeSlot(START, START.plusHours(2)), BOOKED_AT);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
    }

    @Test
    void staffLabBookingIsConfirmedImmediately() {
        Reservation r = Reservation.book(LAB, DESK, new TimeSlot(START, START.plusHours(2)), BOOKED_AT);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
    }

    @Test
    void staffApprovesBeforeTheStart() {
        Reservation r = labBooking();
        r.approve(DESK, START.minusHours(1));
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(r.getDecidedBy()).isEqualTo("desk");
        assertThat(r.getDecidedAt()).isEqualTo(START.minusHours(1));
        assertThat(r.holdsRoom()).isTrue();
    }

    @Test
    void staffRejectsAndTheSlotIsReleased() {
        Reservation r = labBooking();
        r.reject(DESK, START.minusHours(1), "Lab maintenance");
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.REJECTED);
        assertThat(r.getRejectionReason()).isEqualTo("Lab maintenance");
        assertThat(r.getDecidedBy()).isEqualTo("desk");
        assertThat(r.holdsRoom()).isFalse();
    }

    @Test
    void studentsCannotApproveOrReject() {
        Reservation r = labBooking();
        assertThatThrownBy(() -> r.approve(MERT, START.minusHours(1)))
                .extracting("code").isEqualTo(ViolationCode.NOT_ALLOWED);
        assertThatThrownBy(() -> r.reject(EMRE, START.minusHours(1), "Not allowed"))
                .extracting("code").isEqualTo(ViolationCode.NOT_ALLOWED);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.PENDING_APPROVAL);
    }

    @Test
    void approvalAfterTheStartIsRefused() {
        Reservation r = labBooking();
        assertThatThrownBy(() -> r.approve(DESK, START.plusMinutes(1)))
                .extracting("code").isEqualTo(ViolationCode.ALREADY_STARTED);
    }

    @Test
    void onlyPendingBookingsCanBeDecided() {
        Reservation r = labBooking();
        r.approve(DESK, START.minusHours(2));
        assertThatThrownBy(() -> r.approve(DESK, START.minusHours(1)))
                .extracting("code").isEqualTo(ViolationCode.INVALID_STATE);
        assertThatThrownBy(() -> r.reject(DESK, START.minusHours(1), "Already decided"))
                .extracting("code").isEqualTo(ViolationCode.INVALID_STATE);
    }

    @Test
    void ownerCanWithdrawAPendingRequest() {
        Reservation r = labBooking();
        r.cancel(EMRE, START.minusHours(3));
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(r.holdsRoom()).isFalse();
    }

    @Test
    void aPendingBookingCannotBeEndedEarly() {
        Reservation r = labBooking();
        assertThatThrownBy(() -> r.endNow(EMRE, START.plusMinutes(10)))
                .extracting("code").isEqualTo(ViolationCode.INVALID_STATE);
    }

    // NOOK-21 / SR-22: an undecided request lapses at its start (review finding, A-05)

    @Test
    void undecidedRequestStillHoldsTheLabAtItsExactStart() {
        assertThat(labBooking().holdsRoomAt(START)).isTrue();
    }

    @Test
    void undecidedRequestNoLongerHoldsTheLabAfterItsStart() {
        assertThat(labBooking().holdsRoomAt(START.plusMinutes(1))).isFalse();
    }

    @Test
    void approvedBookingKeepsHoldingTheLabWhileInProgress() {
        Reservation r = labBooking();
        r.approve(DESK, START.minusHours(1));
        assertThat(r.holdsRoomAt(START.plusHours(1))).isTrue();
    }
}
