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

    /** Creates an active booking. Callers must have checked the booking rules first (see ReservationService). */
    public static Reservation book(Room room, AppUser owner, TimeSlot slot, LocalDateTime now) {
        return new Reservation(room, owner, slot, ReservationStatus.ACTIVE, now);
    }

    /**
     * Cancels the booking. Allowed for the owner or staff, up to and including the start minute.
     */
    public void cancel(AppUser actor, LocalDateTime now) {
        requireStatus(ReservationStatus.ACTIVE, "Only an active booking can be cancelled.");
        requireOwnerOrStaff(actor);
        if (now.isAfter(startTime)) {
            throw new BookingRuleViolation(ViolationCode.ALREADY_STARTED,
                    "The booking has already started. Use 'end now' instead of cancelling.");
        }
        close(ReservationStatus.CANCELLED, actor, now);
    }

    /**
     * Ends a booking that is in progress; the rest of the interval becomes free.
     * Allowed for the owner or staff while start &lt; now &lt; end.
     */
    public void endNow(AppUser actor, LocalDateTime now) {
        requireStatus(ReservationStatus.ACTIVE, "Only an active booking can be ended.");
        requireOwnerOrStaff(actor);
        if (!now.isAfter(startTime) || !now.isBefore(endTime)) {
            throw new BookingRuleViolation(ViolationCode.NOT_IN_PROGRESS, "Only a booking in progress can be ended now.");
        }
        endTime = now;
        close(ReservationStatus.ENDED_EARLY, actor, now);
    }

    public boolean isOwnedBy(AppUser user) {
        return owner.getUsername().equals(user.getUsername());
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
        // not implemented yet
    }

    /** CR-02: staff refuse a pending computer-lab booking; the slot becomes free. */
    public void reject(AppUser staff, LocalDateTime now) {
        // not implemented yet
    }

    public TimeSlot slot() {
        return new TimeSlot(startTime, endTime);
    }

    /** True while the reservation keeps its room interval from other bookings. */
    public boolean holdsRoom() {
        return status == ReservationStatus.ACTIVE;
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

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public String getClosedBy() {
        return closedBy;
    }

    public String getDecidedBy() {
        return null; // not implemented yet
    }

    public LocalDateTime getDecidedAt() {
        return null; // not implemented yet
    }
}
