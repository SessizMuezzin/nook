package edu.cbu.swe.nook.service;

import edu.cbu.swe.nook.domain.BookingRules;
import edu.cbu.swe.nook.domain.Reservation;
import edu.cbu.swe.nook.domain.Room;
import edu.cbu.swe.nook.domain.RoomBlock;
import edu.cbu.swe.nook.domain.TimeSlot;
import edu.cbu.swe.nook.persistence.ReservationRepository;
import edu.cbu.swe.nook.persistence.RoomBlockRepository;
import edu.cbu.swe.nook.persistence.RoomRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Builds the day grid shown to students: every room, every 30-minute step, and whether it is free (SR-01, SR-02). */
@Service
public class AvailabilityService {

    public enum SlotState { FREE, BOOKED, BLOCKED, PAST }

    public record SlotView(LocalDateTime start, LocalDateTime end, SlotState state) {
    }

    public record RoomDay(String roomCode, String name, String type, int capacity, List<SlotView> slots) {
    }

    private final RoomRepository rooms;
    private final ReservationRepository reservations;
    private final RoomBlockRepository blocks;
    private final BookingRules rules;
    private final Clock clock;

    public AvailabilityService(RoomRepository rooms, ReservationRepository reservations, RoomBlockRepository blocks,
                               BookingRules rules, Clock clock) {
        this.rooms = rooms;
        this.reservations = reservations;
        this.blocks = blocks;
        this.rules = rules;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<RoomDay> day(LocalDate date) {
        LocalDateTime dayStart = date.atTime(rules.opening());
        LocalDateTime dayEnd = date.atTime(rules.closing());
        LocalDateTime now = LocalDateTime.now(clock);
        Map<Long, List<TimeSlot>> booked = reservations
                .findAllOverlapping(dayStart, dayEnd, ReservationService.HOLDING_STATUSES).stream()
                .filter(r -> r.holdsRoomAt(now))
                .collect(Collectors.groupingBy(r -> r.getRoom().getId(),
                        Collectors.mapping(Reservation::slot, Collectors.toList())));
        Map<Long, List<TimeSlot>> blocked = blocks.findAllOverlapping(dayStart, dayEnd).stream()
                .collect(Collectors.groupingBy(b -> b.getRoom().getId(),
                        Collectors.mapping(RoomBlock::slot, Collectors.toList())));

        List<RoomDay> result = new ArrayList<>();
        for (Room room : rooms.findAllByOrderByCodeAsc()) {
            if (!room.isActive()) {
                continue;
            }
            List<SlotView> slots = new ArrayList<>();
            for (LocalDateTime t = dayStart; t.isBefore(dayEnd); t = t.plusMinutes(rules.stepMinutes())) {
                TimeSlot step = new TimeSlot(t, t.plusMinutes(rules.stepMinutes()));
                slots.add(new SlotView(step.start(), step.end(), stateOf(step, now,
                        booked.getOrDefault(room.getId(), List.of()), blocked.getOrDefault(room.getId(), List.of()))));
            }
            result.add(new RoomDay(room.getCode(), room.getName(), room.getType().name(), room.getCapacity(), slots));
        }
        return result;
    }

    static SlotState stateOf(TimeSlot step, LocalDateTime now, List<TimeSlot> booked, List<TimeSlot> blocked) {
        if (blocked.stream().anyMatch(step::overlaps)) {
            return SlotState.BLOCKED;
        }
        if (booked.stream().anyMatch(step::overlaps)) {
            return SlotState.BOOKED;
        }
        if (step.start().isBefore(now)) {
            return SlotState.PAST;
        }
        return SlotState.FREE;
    }
}
