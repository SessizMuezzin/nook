package edu.cbu.swe.nook.domain;

/** Lifecycle of a reservation. See docs/design/uml/reservation-state.puml. */
public enum ReservationStatus {
    /** CR-02: a student's computer-lab booking waits for staff approval; it already holds the slot. */
    PENDING_APPROVAL,
    ACTIVE,
    REJECTED,
    CANCELLED,
    ENDED_EARLY
}
