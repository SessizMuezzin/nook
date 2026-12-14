package edu.cbu.swe.nook.service;

import edu.cbu.swe.nook.domain.Reservation;
import java.time.LocalDateTime;

/** Read model returned by the API. Built inside the transaction so lazy associations are loaded. */
public record ReservationView(
        Long id,
        String roomCode,
        String owner,
        LocalDateTime start,
        LocalDateTime end,
        String status,
        LocalDateTime closedAt,
        String closedBy,
        String closedReason,
        String decidedBy,
        String rejectionReason) {

    public static ReservationView of(Reservation r) {
        return new ReservationView(r.getId(), r.getRoom().getCode(), r.getOwner().getUsername(),
                r.getStartTime(), r.getEndTime(), r.getStatus().name(), r.getClosedAt(), r.getClosedBy(),
                r.getClosedReason(), r.getDecidedBy(), r.getRejectionReason());
    }
}
