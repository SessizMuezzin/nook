package edu.cbu.swe.nook.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A half-open time interval [start, end) in library local time.
 */
public record TimeSlot(LocalDateTime start, LocalDateTime end) {

    public TimeSlot {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
    }

    /** True when the two intervals share at least one instant. Touching intervals do not overlap. */
    public boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
}
