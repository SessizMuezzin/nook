package edu.cbu.swe.nook.domain;

/** Lifecycle of a reservation. See docs/design/uml/reservation-state.puml. */
public enum ReservationStatus {
    ACTIVE,
    CANCELLED,
    ENDED_EARLY
}
