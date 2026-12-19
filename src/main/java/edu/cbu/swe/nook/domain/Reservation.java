package edu.cbu.swe.nook.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;

/** A booking of one room by one user. State changes go through methods so the lifecycle rules stay in one place. */
@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "closed_by")
    private String closedBy;

    @Column(name = "closed_reason")
    private String closedReason;

    @Column(name = "rejection_reason", length = 200)
    private String rejectionReason;

    @Column(name = "decided_by")
    private String decidedBy;

    @Column(name = "decided_at")
    private LocalDateTime decidedAt;

    @Version
    private long version;

    protected Reservation() {
    }

    private Reservation(Room room, AppUser owner, TimeSlot slot, ReservationStatus status, LocalDateTime createdAt) {
        this.room = room;
        this.owner = owner;
        this.startTime = slot.start();
        this.endTime = slot.end();
        this.status = status;
        this.createdAt = createdAt;
    }

    /**
     * Creates a booking. Callers must have checked the booking rules first (see ReservationService).
     * CR-02: a student's computer-lab booking waits for approval; everything else is confirmed at once.
     */
    public static Reservation book(Room room, AppUser owner, TimeSlot slot, LocalDateTime now) {
        boolean needsApproval = room.getType() == RoomType.COMPUTER_LAB && !owner.isStaff();
        return new Reservation(room, owner, slot,
                needsApproval ? ReservationStatus.PENDING_APPROVAL : ReservationStatus.ACTIVE, now);
    }

    /**
     * Cancels the booking. Allowed for the owner or staff up to and including the start <em>instant</em>: for a 14:00 start,
     * 14:00:00 is still allowed and 14:00:30 is already too late (review of PR #6, test in ReservationCancelTest).
     */
    public void cancel(AppUser actor, LocalDateTime now) {
        cancel(actor, now, null);
    }

    /**
     * NOOK-18 / SR-21: staff cancelling a booking they do not own must give a reason (max 200 characters),
     * which is stored with the booking. Owners need no reason.
     */
    public void cancel(AppUser actor, LocalDateTime now, String reason) {
        if (!holdsRoom()) {
            throw new BookingRuleViolation(ViolationCode.INVALID_STATE, "Only an active or pending booking can be cancelled.");
        }
        requireOwnerOrStaff(actor);
        if (now.isAfter(startTime)) {
            throw new BookingRuleViolation(ViolationCode.ALREADY_STARTED,
                    "The booking has already started. Use 'end now' instead of cancelling.");
        }
        if (!isOwnedBy(actor)) {
            closedReason = requireReason(reason);
        }
        close(ReservationStatus.CANCELLED, actor, now);
    }

    /**
     * Ends a booking that is in progress; the rest of the interval becomes free.
     * Allowed for the owner or staff while start &lt; now &lt; end.
     */
    public void endNow(AppUser actor, LocalDateTime now) {
        endNow(actor, now, null);
    }

    /**
     * NOOK-37 / SR-30: staff ending a booking they do not own early must give a reason (1-200 characters),
     * stored in {@code closedReason}. Owners need no reason.
     */
    public void endNow(AppUser actor, LocalDateTime now, String reason) {
        requireStatus(ReservationStatus.ACTIVE, "Only an active booking can be ended.");
        requireOwnerOrStaff(actor);
        if (!now.isAfter(startTime) || !now.isBefore(endTime)) {
            throw new BookingRuleViolation(ViolationCode.NOT_IN_PROGRESS, "Only a booking in progress can be ended now.");
        }
        if (!isOwnedBy(actor)) {
            closedReason = requireReason(reason,
                    "Give a reason (1-200 characters) when ending someone else's booking early.");
        }
        endTime = now;
        close(ReservationStatus.ENDED_EARLY, actor, now);
    }

    public boolean isOwnedBy(AppUser user) {
        return owner.getUsername().equals(user.getUsername());
    }

    private static String requireReason(String reason) {
        return requireReason(reason, "Give a reason (1-200 characters) when cancelling someone else's booking.");
    }

    private static String requireReason(String reason, String message) {
        String trimmed = reason == null ? "" : reason.strip();
        if (trimmed.isEmpty() || trimmed.length() > 200) {
            throw new BookingRuleViolation(ViolationCode.REASON_REQUIRED, message);
        }
        return trimmed;
    }

    private void requireStatus(ReservationStatus expected, String message) {
        if (status != expected) {
            throw new BookingRuleViolation(ViolationCode.INVALID_STATE, message);
        }
    }

    private void requireOwnerOrStaff(AppUser actor) {
        if (!actor.isStaff() && !isOwnedBy(actor)) {
            throw new BookingRuleViolation(ViolationCode.NOT_ALLOWED, "Only the owner or desk staff may change this booking.");
        }
    }

    private void close(ReservationStatus newStatus, AppUser actor, LocalDateTime now) {
        status = newStatus;
        closedAt = now;
        closedBy = actor.getUsername();
    }

    /** CR-02: staff confirm a pending computer-lab booking before it starts. */
    public void approve(AppUser staff, LocalDateTime now) {
        validateDecisionPreconditions(staff, now);
        applyDecision(staff, now, ReservationStatus.ACTIVE);
    }

    /** NOOK-24: staff refusing a pending computer-lab booking must give a reason (1-200 characters). */
    public void reject(AppUser staff, LocalDateTime now, String reason) {
        validateDecisionPreconditions(staff, now);
        String validatedReason = requireReason(reason, "Give a reason (1-200 characters) when rejecting a lab booking.");
        applyDecision(staff, now, ReservationStatus.REJECTED);
        this.rejectionReason = validatedReason;
    }

    private void validateDecisionPreconditions(AppUser staff, LocalDateTime now) {
        requireStatus(ReservationStatus.PENDING_APPROVAL, "Only a booking waiting for approval can be approved or rejected.");
        if (!staff.isStaff()) {
            throw new BookingRuleViolation(ViolationCode.NOT_ALLOWED, "Only staff may approve or reject lab bookings.");
        }
        if (now.isAfter(startTime)) {
            throw new BookingRuleViolation(ViolationCode.ALREADY_STARTED, "The booking has already started.");
        }
    }

    private void applyDecision(AppUser staff, LocalDateTime now, ReservationStatus outcome) {
        status = outcome;
        decidedBy = staff.getUsername();
        decidedAt = now;
    }

    public TimeSlot slot() {
        return new TimeSlot(startTime, endTime);
    }

    /**
     * True while the reservation keeps its room interval from other bookings.
     * NOOK-21 / SR-22: whether the booking blocks its interval at time {@code now}. A pending lab request
     * that nobody decided before its start has lapsed (assumption A-05) and no longer holds the room.
     */
    public boolean holdsRoomAt(LocalDateTime now) {
        return status == ReservationStatus.ACTIVE
                || (status == ReservationStatus.PENDING_APPROVAL && !now.isAfter(startTime));
    }

    /** CR-01 / SR-16: minutes that count towards the owner's daily quota (ended-early bookings: the used part). */
    public boolean countsTowardsQuotaAt(LocalDateTime now) {
        return holdsRoomAt(now) || status == ReservationStatus.ENDED_EARLY;
    }

    public boolean holdsRoom() {
        return status == ReservationStatus.ACTIVE || status == ReservationStatus.PENDING_APPROVAL;
    }

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public AppUser getOwner() {
        return owner;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getClosedReason() {
        return closedReason;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public String getClosedBy() {
        return closedBy;
    }

    public String getDecidedBy() {
        return decidedBy;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }
}
