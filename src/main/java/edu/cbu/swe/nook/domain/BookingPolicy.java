package edu.cbu.swe.nook.domain;

/** Pure business rules for a new booking request. No framework code, so it is unit-testable. */
public class BookingPolicy {

    private final BookingRules rules;

    public BookingPolicy(BookingRules rules) {
        this.rules = rules;
    }

    /** Checks the time rules of a requested interval. Throws {@link BookingRuleViolation} on the first broken rule. */
    public void checkTimeRules(TimeSlot requested) {
        // not implemented yet
    }
}
