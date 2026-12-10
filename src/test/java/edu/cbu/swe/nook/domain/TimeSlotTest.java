package edu.cbu.swe.nook.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** SR-03 / BR-01: two active bookings for the same room may not overlap; touching is allowed. */
class TimeSlotTest {

    private static TimeSlot slot(String from, String to) {
        return new TimeSlot(LocalDateTime.parse("2026-12-15T" + from), LocalDateTime.parse("2026-12-15T" + to));
    }

    @Test
    @DisplayName("14:00-15:00 and 14:30-15:30 overlap (proposal example)")
    void partiallyOverlappingIntervalsOverlap() {
        assertThat(slot("14:00", "15:00").overlaps(slot("14:30", "15:30"))).isTrue();
        assertThat(slot("14:30", "15:30").overlaps(slot("14:00", "15:00"))).isTrue();
    }

    @Test
    @DisplayName("an interval inside another one overlaps")
    void containedIntervalOverlaps() {
        assertThat(slot("10:00", "13:00").overlaps(slot("11:00", "11:30"))).isTrue();
    }

    @Test
    @DisplayName("identical intervals overlap")
    void identicalIntervalsOverlap() {
        assertThat(slot("10:00", "11:00").overlaps(slot("10:00", "11:00"))).isTrue();
    }

    @Test
    @DisplayName("adjacent intervals 10:00-11:00 and 11:00-12:00 do not overlap")
    void adjacentIntervalsDoNotOverlap() {
        assertThat(slot("10:00", "11:00").overlaps(slot("11:00", "12:00"))).isFalse();
        assertThat(slot("11:00", "12:00").overlaps(slot("10:00", "11:00"))).isFalse();
    }

    @Test
    @DisplayName("separate intervals do not overlap")
    void separateIntervalsDoNotOverlap() {
        assertThat(slot("08:00", "09:00").overlaps(slot("15:00", "16:00"))).isFalse();
    }
}
