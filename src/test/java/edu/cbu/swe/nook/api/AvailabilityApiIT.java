package edu.cbu.swe.nook.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** SR-01 / SR-02: the day grid lists every active room in 30-minute steps with its state. */
class AvailabilityApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    @Test
    void emptyDayShowsAllRoomsAllFreeIn28Steps() throws Exception {
        api.get("ayse", "/api/availability?date=2026-12-16")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)))
                .andExpect(jsonPath("$[0].roomCode").value("A-1"))
                .andExpect(jsonPath("$[0].slots", hasSize(28)))
                .andExpect(jsonPath("$[0].slots[0].start").value("2026-12-16T08:00:00"))
                .andExpect(jsonPath("$[0].slots[27].end").value("2026-12-16T22:00:00"))
                .andExpect(jsonPath("$[0].slots[?(@.state != 'FREE')]", hasSize(0)));
    }

    @Test
    void bookedSlotsDisappearFromTheFreeList() throws Exception {
        api.book("ayse", "A-1", "2026-12-16T10:00", "2026-12-16T11:00").andExpect(status().isCreated());
        api.get("mert", "/api/availability?date=2026-12-16")
                .andExpect(jsonPath("$[0].slots[3].state").value("FREE"))     // 09:30
                .andExpect(jsonPath("$[0].slots[4].state").value("BOOKED"))   // 10:00
                .andExpect(jsonPath("$[0].slots[5].state").value("BOOKED"))   // 10:30
                .andExpect(jsonPath("$[0].slots[6].state").value("FREE"))     // 11:00 (adjacent is free)
                .andExpect(jsonPath("$[1].slots[4].state").value("FREE"));    // other room unaffected
    }

    @Test
    void earlierStepsOfTodayAreMarkedPast() throws Exception {
        CLOCK.set(LocalDateTime.parse("2026-12-15T13:50"));
        api.get("ayse", "/api/availability?date=2026-12-15")
                .andExpect(jsonPath("$[0].slots[11].state").value("PAST"))    // 13:30 has started
                .andExpect(jsonPath("$[0].slots[12].state").value("FREE"));   // 14:00
    }

    @Test
    void requiresSignIn() throws Exception {
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/availability?date=2026-12-16"))
                .andExpect(status().isUnauthorized());
    }
}
