package edu.cbu.swe.nook.service;

import static org.assertj.core.api.Assertions.assertThat;

import edu.cbu.swe.nook.domain.TimeSlot;
import edu.cbu.swe.nook.service.AvailabilityService.SlotState;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Precedence of slot states in the day grid: BLOCKED over BOOKED over PAST over FREE. */
class AvailabilityStateTest {

    static final LocalDateTime NOW = LocalDateTime.parse("2026-12-15T12:00");

    static TimeSlot slot(String from, String to) {
        return new TimeSlot(LocalDateTime.parse("2026-12-15T" + from), LocalDateTime.parse("2026-12-15T" + to));
    }

    @Test
    void freeWhenNothingOverlapsAndInTheFuture() {
        assertThat(AvailabilityService.stateOf(slot("14:00", "14:30"), NOW, List.of(), List.of())).isEqualTo(SlotState.FREE);
    }

    @Test
    void pastWhenTheStepHasStarted() {
        assertThat(AvailabilityService.stateOf(slot("11:30", "12:00"), NOW, List.of(), List.of())).isEqualTo(SlotState.PAST);
    }

    @Test
    void stepStartingExactlyNowIsStillFree() {
        assertThat(AvailabilityService.stateOf(slot("12:00", "12:30"), NOW, List.of(), List.of())).isEqualTo(SlotState.FREE);
    }

    @Test
    void bookedBeatsPast() {
        assertThat(AvailabilityService.stateOf(slot("11:30", "12:00"), NOW, List.of(slot("11:00", "12:00")), List.of()))
                .isEqualTo(SlotState.BOOKED);
    }

    @Test
    void blockedBeatsBooked() {
        assertThat(AvailabilityService.stateOf(slot("14:00", "14:30"), NOW,
                List.of(slot("14:00", "15:00")), List.of(slot("13:00", "16:00")))).isEqualTo(SlotState.BLOCKED);
    }

    @Test
    void bookingEndedEarlyAtAnOddMinuteStillMarksItsStepBooked() {
        assertThat(AvailabilityService.stateOf(slot("15:00", "15:30"), NOW, List.of(slot("14:00", "15:10")), List.of()))
                .isEqualTo(SlotState.BOOKED);
        assertThat(AvailabilityService.stateOf(slot("15:30", "16:00"), NOW, List.of(slot("14:00", "15:10")), List.of()))
                .isEqualTo(SlotState.FREE);
    }
}
