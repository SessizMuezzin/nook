package edu.cbu.swe.nook.service;

import edu.cbu.swe.nook.domain.AppUser;
import edu.cbu.swe.nook.domain.BookingRuleViolation;
import edu.cbu.swe.nook.domain.Reservation;
import edu.cbu.swe.nook.domain.ReservationStatus;
import edu.cbu.swe.nook.domain.Role;
import edu.cbu.swe.nook.domain.Room;
import edu.cbu.swe.nook.domain.RoomType;
import edu.cbu.swe.nook.domain.TimeSlot;
import edu.cbu.swe.nook.domain.ViolationCode;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReservationRejectTest {

    private static Room computerLab() {
        return new Room("LAB-1", "Computer Lab 1", RoomType.COMPUTER_LAB, 30);
    }

    private static AppUser studentUser() {
        return new AppUser("student1", "Student One", "hash", Role.STUDENT);
    }

    private static AppUser staffUser() {
        return new AppUser("staff1", "Staff One", "hash", Role.STAFF);
    }

    private static TimeSlot futureSlot(LocalDateTime now) {
        return new TimeSlot(now.plusHours(2), now.plusHours(3));
    }

    @Test
    void reject_withoutReason_throwsReasonRequiredAndKeepsPendingApproval() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 15, 10, 0);
        Reservation reservation = Reservation.book(computerLab(), studentUser(), futureSlot(now), now);

        BookingRuleViolation ex = assertThrows(
                BookingRuleViolation.class,
                () -> reservation.reject(staffUser(), now, "   ")
        );

        assertEquals(ViolationCode.REASON_REQUIRED, ex.code());
        assertEquals(ReservationStatus.PENDING_APPROVAL, reservation.getStatus());
        assertNull(reservation.getRejectionReason());
    }

    @Test
    void reject_withNullReason_throwsReasonRequired() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 15, 10, 0);
        Reservation reservation = Reservation.book(computerLab(), studentUser(), futureSlot(now), now);

        BookingRuleViolation ex = assertThrows(
                BookingRuleViolation.class,
                () -> reservation.reject(staffUser(), now, null)
        );

        assertEquals(ViolationCode.REASON_REQUIRED, ex.code());
        assertEquals(ReservationStatus.PENDING_APPROVAL, reservation.getStatus());
    }

    @Test
    void reject_withBoundaryLengths1And200_succeeds() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 15, 10, 0);

        Reservation r1 = Reservation.book(computerLab(), studentUser(), futureSlot(now), now);
        r1.reject(staffUser(), now, "x");
        assertEquals(ReservationStatus.REJECTED, r1.getStatus());
        assertEquals("x", r1.getRejectionReason());

        Reservation r200 = Reservation.book(computerLab(), studentUser(), futureSlot(now), now);
        String exact200 = "a".repeat(200);
        r200.reject(staffUser(), now, exact200);
        assertEquals(ReservationStatus.REJECTED, r200.getStatus());
        assertEquals(exact200, r200.getRejectionReason());
    }

    @Test
    void reject_with201Chars_throwsReasonRequired() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 15, 10, 0);
        Reservation reservation = Reservation.book(computerLab(), studentUser(), futureSlot(now), now);

        BookingRuleViolation ex = assertThrows(
                BookingRuleViolation.class,
                () -> reservation.reject(staffUser(), now, "a".repeat(201))
        );

        assertEquals(ViolationCode.REASON_REQUIRED, ex.code());
        assertEquals(ReservationStatus.PENDING_APPROVAL, reservation.getStatus());
    }

    @Test
    void reject_withValidReason_setsRejectedAndSavesReason() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 15, 10, 0);
        Reservation reservation = Reservation.book(computerLab(), studentUser(), futureSlot(now), now);

        String reason = "Scheduled hardware maintenance on lab workstations.";
        reservation.reject(staffUser(), now, reason);

        assertEquals(ReservationStatus.REJECTED, reservation.getStatus());
        assertEquals(reason, reservation.getRejectionReason());
    }
}
