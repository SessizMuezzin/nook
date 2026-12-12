package edu.cbu.swe.nook.domain;

/** Machine-readable reasons why a request breaks a business rule. Returned to API clients. */
public enum ViolationCode {
    INVALID_INTERVAL,
    OUTSIDE_OPENING_HOURS,
    INVALID_DURATION,
    NOT_ON_GRID,
    IN_THE_PAST,
    BEYOND_BOOKING_HORIZON,
    QUOTA_EXCEEDED,
    OVER_CAPACITY,
    INVALID_GROUP_SIZE,
    REASON_REQUIRED,
    OVERLAPS_OWN_BOOKING,
    TOO_MANY_PENDING,
    ROOM_NOT_AVAILABLE,
    NOT_ALLOWED,
    ALREADY_STARTED,
    NOT_IN_PROGRESS,
    INVALID_STATE
}
