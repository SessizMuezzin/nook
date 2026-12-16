package edu.cbu.swe.nook.service;

import edu.cbu.swe.nook.domain.BookingPolicy;
import edu.cbu.swe.nook.domain.BookingRuleViolation;
import edu.cbu.swe.nook.domain.BookingRules;
import edu.cbu.swe.nook.domain.NotFoundException;
import edu.cbu.swe.nook.domain.Reservation;
import edu.cbu.swe.nook.domain.ReservationStatus;
import edu.cbu.swe.nook.domain.Room;
import edu.cbu.swe.nook.domain.RoomBlock;
import edu.cbu.swe.nook.domain.TimeSlot;
import edu.cbu.swe.nook.domain.ViolationCode;
import edu.cbu.swe.nook.persistence.ReservationRepository;
import edu.cbu.swe.nook.persistence.RoomBlockRepository;
import edu.cbu.swe.nook.persistence.RoomRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Front-desk view of a day and maintenance blocks (SR-13, SR-14). Callers are restricted to STAFF by SecurityConfig. */
@Service
public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    public record BlockView(Long id, String roomCode, LocalDateTime start, LocalDateTime end, String reason, String createdBy) {
        static BlockView of(RoomBlock b) {
            return new BlockView(b.getId(), b.getRoom().getCode(), b.slot().start(), b.slot().end(), b.getReason(),
                    b.getCreatedBy());
        }
    }

    public record DayOverview(LocalDate date, List<ReservationView> reservations, List<BlockView> blocks) {
    }

    private final RoomRepository rooms;
    private final ReservationRepository reservations;
    private final RoomBlockRepository blocks;
    private final BookingPolicy policy;
    private final BookingRules rules;
    private final Clock clock;

    public AdminService(RoomRepository rooms, ReservationRepository reservations, RoomBlockRepository blocks,
                        BookingPolicy policy, BookingRules rules, Clock clock) {
        this.rooms = rooms;
        this.reservations = reservations;
        this.blocks = blocks;
        this.policy = policy;
        this.rules = rules;
        this.clock = clock;
    }

    /** Everything that happens on one day, including cancelled and ended bookings, so the desk can answer questions. */
    @Transactional(readOnly = true)
    public DayOverview day(LocalDate date) {
        LocalDateTime from = date.atTime(rules.opening());
        LocalDateTime to = date.atTime(rules.closing());
        List<ReservationView> all = reservations
                .findAllOverlapping(from, to, EnumSet.allOf(ReservationStatus.class)).stream()
                .map(ReservationView::of).toList();
        List<BlockView> dayBlocks = blocks.findAllOverlapping(from, to).stream().map(BlockView::of).toList();
        return new DayOverview(date, all, dayBlocks);
    }

    /** The block that the Location header of POST /api/admin/blocks points to (review of PR #8). */
    @Transactional(readOnly = true)
    public BlockView block(Long blockId) {
        return BlockView.of(blocks.findById(blockId).orElseThrow(() -> new NotFoundException("Unknown block " + blockId)));
    }

    @Transactional
    public void unblock(String staffUsername, Long blockId) {
        RoomBlock block = blocks.findById(blockId).orElseThrow(() -> new NotFoundException("Unknown block " + blockId));
        LocalDateTime now = LocalDateTime.now(clock);
        if (now.isAfter(block.slot().start())) {
            throw new BookingRuleViolation(ViolationCode.ALREADY_STARTED, "Cannot delete a block that has already started.");
        }
        blocks.delete(block);
        log.info("room block removed id={} by={}", blockId, staffUsername);
    }

    @Transactional
    public BlockView block(String staffUsername, String roomCode, LocalDateTime start, LocalDateTime end, String reason) {
        Room room = rooms.findByCodeForUpdate(roomCode).orElseThrow(() -> new NotFoundException("Unknown room " + roomCode));
        TimeSlot slot = new TimeSlot(start, end);
        policy.checkBlockRules(slot);
        LocalDateTime now = LocalDateTime.now(clock);
        policy.checkTiming(slot, now, "block");   // not in the past; NOOK-22 / SR-28: at most 14 days ahead, like a booking
        List<Reservation> clashing = reservations.findOverlapping(room.getId(), start, end, ReservationService.HOLDING_STATUSES)
                .stream().filter(r -> r.holdsRoomAt(now)).toList();
        if (!clashing.isEmpty() || !blocks.findOverlapping(room.getId(), start, end).isEmpty()) {
            throw new BookingRuleViolation(ViolationCode.ROOM_NOT_AVAILABLE,
                    "Room " + roomCode + " has " + clashing.size() + " booking(s) or a block in this interval. Cancel them first.");
        }
        RoomBlock saved = blocks.save(new RoomBlock(room, slot, reason, staffUsername));
        log.info("room blocked id={} room={} by={} slot={}..{}", saved.getId(), roomCode, staffUsername, start, end);
        return BlockView.of(saved);
    }
}
