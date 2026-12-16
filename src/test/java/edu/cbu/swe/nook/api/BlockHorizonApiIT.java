package edu.cbu.swe.nook.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * NOOK-22 / SR-28 (kit K-5): a maintenance block may start at most 14 days ahead, like a booking (SR-08).
 * "Now" is 2026-12-15 09:00, so 2026-12-29 is the last allowed day and 2026-12-30 is the first refused one.
 */
class BlockHorizonApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    private static String block(String day) {
        return "{\"roomCode\":\"B-1\",\"start\":\"" + day + "T10:00\",\"end\":\"" + day + "T12:00\",\"reason\":\"Painting\"}";
    }

    @Test
    void blockOnTheLastDayOfTheHorizonIsAccepted() throws Exception {
        api.postJson("desk", "/api/admin/blocks", block("2026-12-29")).andExpect(status().isCreated());
    }

    @Test
    void blockOneDayBeyondTheHorizonIsRefused() throws Exception {
        api.postJson("desk", "/api/admin/blocks", block("2026-12-30"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("BEYOND_BOOKING_HORIZON"));
        org.assertj.core.api.Assertions.assertThat(blocks.count()).isZero();
    }

    // Review of PR #26 (Sinem Işık), suggestion 1: the horizon is a calendar day, so the late hours of the
    // last day count too. Opening hours are 08:00-22:00, so 20:00-22:00 is the latest possible block.
    @Test
    void lateHoursOfTheLastDayAreStillInside() throws Exception {
        api.postJson("desk", "/api/admin/blocks",
                        "{\"roomCode\":\"B-1\",\"start\":\"2026-12-29T20:00\",\"end\":\"2026-12-29T22:00\",\"reason\":\"Painting\"}")
                .andExpect(status().isCreated());
    }

    @Test
    void earliestHourOfTheFirstRefusedDayIsOutside() throws Exception {
        api.postJson("desk", "/api/admin/blocks",
                        "{\"roomCode\":\"B-1\",\"start\":\"2026-12-30T08:00\",\"end\":\"2026-12-30T10:00\",\"reason\":\"Painting\"}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("BEYOND_BOOKING_HORIZON"));
    }

    // Review of PR #26 (Sinem Işık), suggestion 2: the message must fit the person who gets it.
    // A student booking must not read about "blocks"; staff placing a block must read about blocks.
    @Test
    void studentsGetABookingMessageAndStaffGetABlockMessage() throws Exception {
        api.book("ayse", "B-2", "2026-12-30T10:00", "2026-12-30T11:00")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("A booking can start at most 14 days ahead."));
        api.postJson("desk", "/api/admin/blocks", block("2026-12-30"))
                .andExpect(jsonPath("$.detail").value("A block can start at most 14 days ahead."));
        api.book("ayse", "B-2", "2026-12-14T10:00", "2026-12-14T11:00")
                .andExpect(jsonPath("$.detail").value("A booking cannot start in the past."));
    }

    @Test
    void theHorizonMovesWithTheClock() throws Exception {
        CLOCK.set(LocalDateTime.parse("2026-12-16T08:00"));
        api.postJson("desk", "/api/admin/blocks", block("2026-12-30")).andExpect(status().isCreated());
    }
}
