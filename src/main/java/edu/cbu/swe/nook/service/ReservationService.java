package edu.cbu.swe.nook.service;

import edu.cbu.swe.nook.domain.AppUser;
import edu.cbu.swe.nook.domain.BookingPolicy;
import edu.cbu.swe.nook.domain.BookingRuleViolation;
import edu.cbu.swe.nook.domain.NotFoundException;
import edu.cbu.swe.nook.domain.Reservation;
import edu.cbu.swe.nook.domain.ReservationStatus;
import edu.cbu.swe.nook.domain.Room;
import edu.cbu.swe.nook.domain.TimeSlot;
import edu.cbu.swe.nook.domain.ViolationCode;
import edu.cbu.swe.nook.persistence.ReservationRepository;
import edu.cbu.swe.nook.persistence.RoomBlockRepository;
import edu.cbu.swe.nook.persistence.RoomRepository;
import edu.cbu.swe.nook.persistence.UserRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    /** Statuses that keep a room interval occupied. */
    public static final Set<ReservationStatus> HOLDING_STATUSES = EnumSet.of(ReservationStatus.ACTIVE, ReservationStatus.PENDING_APPROVAL);

    /** Statuses whose (possibly shortened) interval counts towards the daily quota. */
    private static final Set<ReservationStatus> QUOTA_STATUSES =
            EnumSet.of(ReservationStatus.ACTIVE, ReservationStatus.PENDING_APPROVAL, ReservationStatus.ENDED_EARLY);

    private final RoomRepository rooms;
    private final UserRepository users;
    private final ReservationRepository reservations;
    private final RoomBlockRepository blocks;
    private final BookingPolicy policy;
    private final Clock clock;

    public ReservationService(RoomRepository rooms, UserRepository users, ReservationRepository reservations,
                              RoomBlockRepository blocks, BookingPolicy policy, Clock clock) {
        this.rooms = rooms;
        this.users = users;
        this.reservations = reservations;
        this.blocks = blocks;
        this.policy = policy;
        this.clock = clock;
    }

    @Transactional
    public ReservationView book(String username, String roomCode, LocalDateTime start, LocalDateTime end) {
        return book(username, roomCode, start, end, 1);
    }

    @Transactional
    public ReservationView book(String username, String roomCode, LocalDateTime start, LocalDateTime end, int groupSize) {
        AppUser owner = users.findByUsernameForUpdate(username)
                .orElseThrow(() -> new NotFoundException("Unknown user " + username));
        Room room = rooms.findByCodeForUpdate(roomCode)
                .orElseThrow(() -> new NotFoundException("Unknown room " + roomCode));
        TimeSlot slot = new TimeSlot(start, end);
        LocalDateTime now = LocalDateTime.now(clock);
        policy.checkRoomOpen(room);
        policy.checkTimeRules(slot);
        policy.checkCapacity(room, groupSize);
        policy.checkTiming(slot, now);
        policy.checkDailyQuota(owner, slot, minutesHeldOn(owner, start.toLocalDate(), now));
        if (reservations.findOverlapping(room.getId(), start, end, HOLDING_STATUSES).stream().anyMatch(r -> r.holdsRoomAt(now))
                || !blocks.findOverlapping(room.getId(), start, end).isEmpty()) {
            throw new BookingRuleViolation(ViolationCode.ROOM_NOT_AVAILABLE,
                    "Room " + roomCode + " is not available in this interval.");
        }
        // After the room check on purpose: if the room itself is taken, "not available" is the useful answer.
        policy.checkNoOwnOverlap(owner,
                reservations.findOwnedOverlapping(owner.getId(), start, end, HOLDING_STATUSES).stream()
                        .anyMatch(r -> r.holdsRoomAt(now)));
        // Review of PR #27: count pending requests only when the limit applies, not for study rooms or staff
        if (policy.pendingLimitApplies(owner, room)) {
            policy.checkPendingLimit(owner, room, reservations.countPendingOwnedFrom(owner.getId(), now));
        }
        Reservation saved = reservations.save(Reservation.book(room, owner, slot, now));
        log.info("booking created id={} room={} owner={} slot={}..{}", saved.getId(), roomCode, username, start, end);
        return ReservationView.of(saved);
    }

    @Transactional
    public ReservationView cancel(String username, Long reservationId) {
        return cancel(username, reservationId, null);
    }

    @Transactional
    public ReservationView cancel(String username, Long reservationId, String reason) {
        Reservation reservation = reservation(reservationId);
        reservation.cancel(user(username), LocalDateTime.now(clock), reason);
        log.info("booking cancelled id={} by={} reason={}", reservationId, username, reservation.getClosedReason());
        return ReservationView.of(reservation);
    }

    @Transactional
    public ReservationView endNow(String username, Long reservationId) {
        return endNow(username, reservationId, null);
    }

    @Transactional
    public ReservationView endNow(String username, Long reservationId, String reason) {
        Reservation reservation = reservation(reservationId);
        reservation.endNow(user(username), LocalDateTime.now(clock), reason);
        log.info("booking ended early id={} by={} reason={}", reservationId, username, reservation.getClosedReason());
        return ReservationView.of(reservation);
    }

    /** CR-02: staff approve a pending computer-lab booking. */
    @Transactional
    public ReservationView approve(String staffUsername, Long reservationId) {
        Reservation reservation = reservation(reservationId);
        reservation.approve(user(staffUsername), LocalDateTime.now(clock));
        log.info("lab booking approved id={} by={}", reservationId, staffUsername);
        return ReservationView.of(reservation);
    }

    /** NOOK-24: staff reject a pending computer-lab booking with a 1-200 char reason; the slot becomes free. */
    @Transactional
    public ReservationView reject(String staffUsername, Long reservationId, String reason) {
        Reservation reservation = reservation(reservationId);
        reservation.reject(user(staffUsername), LocalDateTime.now(clock), reason);
        log.info("lab booking rejected id={} by={} reason={}", reservationId, staffUsername, reservation.getRejectionReason());
        return ReservationView.of(reservation);
    }

    /** CR-02: pending lab bookings that have not started yet, oldest request first. */
    @Transactional(readOnly = true)
    public List<ReservationView> pendingApprovals() {
        return reservations.findPendingFrom(LocalDateTime.now(clock)).stream().map(ReservationView::of).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationView> mine(String username) {
        return reservations.findByOwnerUsername(username).stream().map(ReservationView::of).toList();
    }

    private long minutesHeldOn(AppUser owner, LocalDate day, LocalDateTime now) {
        return reservations.findOwnedStartingBetween(owner.getId(), day.atStartOfDay(), day.plusDays(1).atStartOfDay(),
                        QUOTA_STATUSES).stream()
                .filter(r -> r.countsTowardsQuotaAt(now))
                .mapToLong(r -> Duration.between(r.getStartTime(), r.getEndTime()).toMinutes())
                .sum();
    }

    private Reservation reservation(Long id) {
        return reservations.findById(id).orElseThrow(() -> new NotFoundException("Unknown reservation " + id));
    }

    private AppUser user(String username) {
        return users.findByUsername(username).orElseThrow(() -> new NotFoundException("Unknown user " + username));
    }
}
