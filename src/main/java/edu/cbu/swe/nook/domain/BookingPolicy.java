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
        int startMinute = requested.start().getHour() * 60 + requested.start().getMinute();
        int endMinute = requested.end().getHour() * 60 + requested.end().getMinute();
        if (startMinute % rules.stepMinutes() != 0 || endMinute % rules.stepMinutes() != 0
                || requested.start().getSecond() != 0 || requested.end().getSecond() != 0
                || requested.start().getNano() != 0 || requested.end().getNano() != 0) {
            throw new BookingRuleViolation(ViolationCode.NOT_ON_GRID,
                    "Start and end must be on a " + rules.stepMinutes() + "-minute step.");
        }
        long minutes = java.time.Duration.between(requested.start(), requested.end()).toMinutes();
        if (minutes < rules.minMinutes() || minutes > rules.maxMinutes()) {
            throw new BookingRuleViolation(ViolationCode.INVALID_DURATION,
                    "A booking must last between " + rules.minMinutes() + " and " + rules.maxMinutes() + " minutes.");
        }
    }
}
