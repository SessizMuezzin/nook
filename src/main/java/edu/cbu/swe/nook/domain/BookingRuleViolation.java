package edu.cbu.swe.nook.domain;

/** Thrown when a request breaks a business rule. The code is part of the API contract. */
public class BookingRuleViolation extends RuntimeException {

    private final ViolationCode code;

    public BookingRuleViolation(ViolationCode code, String message) {
        super(message);
        this.code = code;
    }

    public ViolationCode code() {
        return code;
    }
}
