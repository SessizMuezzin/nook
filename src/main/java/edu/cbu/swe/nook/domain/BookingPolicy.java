package edu.cbu.swe.nook.domain;

/** Pure business rules for a new booking request. No framework code, so it is unit-testable. */
public class BookingPolicy {

    private final BookingRules rules;

    public BookingPolicy(BookingRules rules) {
        this.rules = rules;
    }

    /** Checks the time rules of a requested interval. Throws {@link BookingRuleViolation} on the first broken rule. */
    public void checkTimeRules(TimeSlot requested) {
        if (!requested.start().isBefore(requested.end())) {
            throw new BookingRuleViolation(ViolationCode.INVALID_INTERVAL, "The end time must be after the start time.");
        }
        boolean sameDay = requested.start().toLocalDate().equals(requested.end().toLocalDate());
        if (!sameDay
                || requested.start().toLocalTime().isBefore(rules.opening())
                || requested.end().toLocalTime().isAfter(rules.closing())) {
            throw new BookingRuleViolation(ViolationCode.OUTSIDE_OPENING_HOURS,
                    "Bookings must be between " + rules.opening() + " and " + rules.closing() + " on a single day.");
        }
    }
}
