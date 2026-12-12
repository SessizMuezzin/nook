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

    @Test
    void theHorizonMovesWithTheClock() throws Exception {
        CLOCK.set(LocalDateTime.parse("2026-12-16T08:00"));
        api.postJson("desk", "/api/admin/blocks", block("2026-12-30")).andExpect(status().isCreated());
    }
}
