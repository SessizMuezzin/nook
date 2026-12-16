package edu.cbu.swe.nook.domain;

import java.time.Duration;
import java.time.LocalDateTime;

/** Pure business rules for a new booking request. No framework code, so it is unit-testable. */
public class BookingPolicy {

    /** NOOK-23 / SR-25: how many lab requests a student may have waiting for approval at the same time. */
    public static final int MAX_PENDING_LAB_REQUESTS = 2;

    private final BookingRules rules;

    public BookingPolicy(BookingRules rules) {
        this.rules = rules;
    }

    /** Checks the time rules of a requested interval. Throws {@link BookingRuleViolation} on the first broken rule. */
    public void checkTimeRules(TimeSlot requested) {
        requireValidInterval(requested);
        requireInsideOpeningHours(requested);
        requireOnGrid(requested);
        requireAllowedDuration(requested);
    }

    /**
     * Rules for a maintenance block: a valid interval inside opening hours on the grid.
     * Unlike bookings, blocks have no maximum duration (a room can be closed all day).
     */
    public void checkBlockRules(TimeSlot requested) {
        requireValidInterval(requested);
        requireInsideOpeningHours(requested);
        requireOnGrid(requested);
    }

    /**
     * CR-01: a student may hold at most {@code dailyQuotaMinutes} of bookings on one calendar day,
     * across all rooms. Staff are not limited (they book on behalf of others and for events).
     *
     * @param minutesAlreadyHeld minutes of the owner's bookings that still hold a room on that day
     */
    public void checkDailyQuota(AppUser owner, TimeSlot requested, long minutesAlreadyHeld) {
        if (owner.isStaff()) {
            return;
        }
        long requestedMinutes = Duration.between(requested.start(), requested.end()).toMinutes();
        if (minutesAlreadyHeld + requestedMinutes > rules.dailyQuotaMinutes()) {
            throw new BookingRuleViolation(ViolationCode.QUOTA_EXCEEDED,
                    "A student can hold at most " + rules.dailyQuotaMinutes() / 60.0 + " hours of bookings per day; "
                            + minutesAlreadyHeld + " minutes are already booked.");
        }
    }

    /** NOOK-19 / SR-23 (DEF-04): a closed (inactive) room cannot be booked. */
    public void checkRoomOpen(Room room) {
        if (!room.isActive()) {
            throw new BookingRuleViolation(ViolationCode.ROOM_NOT_AVAILABLE, "Room " + room.getCode() + " is closed.");
        }
    }

    /**
     * NOOK-17 / SR-20: the group must fit into the room. {@code groupSize} is at least 1.
     */
    public void checkCapacity(Room room, int groupSize) {
        if (groupSize < 1) {
            throw new BookingRuleViolation(ViolationCode.INVALID_GROUP_SIZE, "A group has at least one person.");
        }
        if (groupSize > room.getCapacity()) {
            throw new BookingRuleViolation(ViolationCode.OVER_CAPACITY,
                    "Room " + room.getCode() + " has " + room.getCapacity() + " seats; the group has " + groupSize + ".");
        }
    }

    /**
     * NOOK-20 / SR-24: a student cannot be in two rooms at once. Staff are exempt (they book for events).
     *
     * @param ownerHasOverlappingBooking whether the owner already holds a booking overlapping the request
     */
    public void checkNoOwnOverlap(AppUser owner, boolean ownerHasOverlappingBooking) {
        if (ownerHasOverlappingBooking && !owner.isStaff()) {
            throw new BookingRuleViolation(ViolationCode.OVERLAPS_OWN_BOOKING,
                    "You already have a booking that overlaps this interval.");
        }
    }

    /**
     * NOOK-23 / SR-25: a student may have at most {@link #MAX_PENDING_LAB_REQUESTS} lab requests waiting for
     * approval. Study rooms and staff are not limited (staff bookings never wait for approval).
     *
     * @param pendingRequests the owner's pending requests that still hold a room (lapsed ones do not count, SR-22)
     */
    /** NOOK-23 / SR-25: only a student's computer-lab request waits for approval, so only it is limited. */
    public boolean pendingLimitApplies(AppUser owner, Room room) {
        return room.getType() == RoomType.COMPUTER_LAB && !owner.isStaff();
    }

    public void checkPendingLimit(AppUser owner, Room room, long pendingRequests) {
        if (pendingLimitApplies(owner, room) && pendingRequests >= MAX_PENDING_LAB_REQUESTS) {
            throw new BookingRuleViolation(ViolationCode.TOO_MANY_PENDING,
                    "You already have " + MAX_PENDING_LAB_REQUESTS + " lab requests waiting for approval.");
        }
    }

    /**
     * Checks when the request is made relative to the booking or block: not in the past and not too far ahead
     * (SR-08 for bookings, SR-28 for maintenance blocks).
     * {@code now} comes from an injected clock so the rule can be tested at exact boundaries.
     */
    public void checkTiming(TimeSlot requested, LocalDateTime now) {
        checkTiming(requested, now, "booking");
    }

    /**
     * Same rule for bookings and blocks (SR-07, SR-08, SR-28); {@code what} names the thing in the message,
     * so a student reads about a booking and staff about a block (review of PR #26).
     */
    public void checkTiming(TimeSlot requested, LocalDateTime now, String what) {
        if (requested.start().isBefore(now)) {
            throw new BookingRuleViolation(ViolationCode.IN_THE_PAST, "A " + what + " cannot start in the past.");
        }
        if (requested.start().toLocalDate().isAfter(now.toLocalDate().plusDays(rules.horizonDays()))) {
            throw new BookingRuleViolation(ViolationCode.BEYOND_BOOKING_HORIZON,
                    "A " + what + " can start at most " + rules.horizonDays() + " days ahead.");
        }
    }

    private void requireValidInterval(TimeSlot requested) {
        if (!requested.start().isBefore(requested.end())) {
            throw new BookingRuleViolation(ViolationCode.INVALID_INTERVAL, "The end time must be after the start time.");
        }
    }

    private void requireInsideOpeningHours(TimeSlot requested) {
        boolean sameDay = requested.start().toLocalDate().equals(requested.end().toLocalDate());
        if (!sameDay
                || requested.start().toLocalTime().isBefore(rules.opening())
                || requested.end().toLocalTime().isAfter(rules.closing())) {
            throw new BookingRuleViolation(ViolationCode.OUTSIDE_OPENING_HOURS,
                    "Bookings must be between " + rules.opening() + " and " + rules.closing() + " on a single day.");
        }
    }

    private void requireOnGrid(TimeSlot requested) {
        if (!isOnGrid(requested.start()) || !isOnGrid(requested.end())) {
            throw new BookingRuleViolation(ViolationCode.NOT_ON_GRID,
                    "Start and end must be on a " + rules.stepMinutes() + "-minute step.");
        }
    }

    private void requireAllowedDuration(TimeSlot requested) {
        long minutes = Duration.between(requested.start(), requested.end()).toMinutes();
        if (minutes < rules.minMinutes() || minutes > rules.maxMinutes()) {
            throw new BookingRuleViolation(ViolationCode.INVALID_DURATION,
                    "A booking must last between " + rules.minMinutes() + " and " + rules.maxMinutes() + " minutes.");
        }
    }

    private boolean isOnGrid(LocalDateTime time) {
        int minuteOfDay = time.getHour() * 60 + time.getMinute();
        return minuteOfDay % rules.stepMinutes() == 0 && time.getSecond() == 0 && time.getNano() == 0;
    }
}
