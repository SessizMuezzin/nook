package edu.cbu.swe.nook.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** SR-13 day overview and SR-14 maintenance blocks; both restricted to STAFF (SR-15). */
class AdminApiIT extends IntegrationTestBase {

    static final String BLOCK_A1_MORNING = """
            {"roomCode":"A-1","start":"2026-12-16T08:00","end":"2026-12-16T12:00","reason":"Deep cleaning"}""";

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    @Test
    void studentsCannotUseAdminEndpoints() throws Exception {
        api.get("ayse", "/api/admin/day?date=2026-12-16").andExpect(status().isForbidden());
        api.postJson("ayse", "/api/admin/blocks", BLOCK_A1_MORNING).andExpect(status().isForbidden());
        org.assertj.core.api.Assertions.assertThat(blocks.count()).isZero();
    }

    @Test
    void staffSeesTheWholeDayIncludingCancelledBookings() throws Exception {
        long id = api.bookId("ayse", "B-2", "2026-12-16T14:00", "2026-12-16T15:00");
        api.book("mert", "B-3", "2026-12-16T09:00", "2026-12-16T10:00");
        api.book("emre", "B-3", "2026-12-17T09:00", "2026-12-17T10:00");   // another day
        api.cancel("ayse", id);
        api.get("desk", "/api/admin/day?date=2026-12-16")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservations", hasSize(2)))
                .andExpect(jsonPath("$.reservations[0].owner").value("mert"))
                .andExpect(jsonPath("$.reservations[1].status").value("CANCELLED"));
    }

    @Test
    void blockedRoomCannotBeBookedAndShowsAsBlocked() throws Exception {
        api.postJson("desk", "/api/admin/blocks", BLOCK_A1_MORNING)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdBy").value("desk"));
        api.book("ayse", "A-1", "2026-12-16T11:30", "2026-12-16T12:30")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROOM_NOT_AVAILABLE"));
        api.book("ayse", "A-1", "2026-12-16T12:00", "2026-12-16T13:00").andExpect(status().isCreated());
        api.get("ayse", "/api/availability?date=2026-12-16")
                .andExpect(jsonPath("$[0].slots[0].state").value("BLOCKED"))
                .andExpect(jsonPath("$[0].slots[8].state").value("BOOKED"));
    }

    @Test
    void blockOverAnExistingBookingIsRefused() throws Exception {
        api.book("ayse", "A-1", "2026-12-16T10:00", "2026-12-16T11:00").andExpect(status().isCreated());
        api.postJson("desk", "/api/admin/blocks", BLOCK_A1_MORNING)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROOM_NOT_AVAILABLE"));
    }

    @Test
    void blockLongerThanABookingIsAllowedButMustBeInsideOpeningHours() throws Exception {
        api.postJson("desk", "/api/admin/blocks", """
                {"roomCode":"B-1","start":"2026-12-16T08:00","end":"2026-12-16T22:00","reason":"Exam venue"}""")
                .andExpect(status().isCreated());
        api.postJson("desk", "/api/admin/blocks", """
                {"roomCode":"B-2","start":"2026-12-16T07:00","end":"2026-12-16T09:00","reason":"Early"}""")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("OUTSIDE_OPENING_HOURS"));
    }

    @Test
    void staffRemovesABlockAndTheRoomIsBookableAgain() throws Exception {
        String json = api.postJson("desk", "/api/admin/blocks", BLOCK_A1_MORNING).andReturn().getResponse().getContentAsString();
        long id = ((Number) com.jayway.jsonpath.JsonPath.read(json, "$.id")).longValue();
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/admin/blocks/{id}", id)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic("ayse", ApiClient.PASSWORD)))
                .andExpect(status().isForbidden());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/admin/blocks/{id}", id)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic("desk", ApiClient.PASSWORD)))
                .andExpect(status().isNoContent());
        api.book("ayse", "A-1", "2026-12-16T09:00", "2026-12-16T10:00").andExpect(status().isCreated());
    }

    @Test
    void theLocationOfACreatedBlockCanBeRead() throws Exception {
        // review of PR #8: POST answered with a Location that had no GET behind it
        String location = api.postJson("desk", "/api/admin/blocks", BLOCK_A1_MORNING)
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        api.get("desk", location).andExpect(status().isOk())
                .andExpect(jsonPath("$.roomCode").value("A-1"))
                .andExpect(jsonPath("$.createdBy").value("desk"));
        api.get("ayse", location).andExpect(status().isForbidden());
        api.get("desk", "/api/admin/blocks/999999").andExpect(status().isNotFound());
    }

    @Test
    void blockInThePastIsRefused() throws Exception {
        api.postJson("desk", "/api/admin/blocks", """
                {"roomCode":"B-1","start":"2026-12-15T08:00","end":"2026-12-15T09:00","reason":"Too late"}""")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("IN_THE_PAST"));
    }

    @Test
    void blockWithoutReasonIsABadRequest() throws Exception {
        api.postJson("desk", "/api/admin/blocks", """
                {"roomCode":"B-1","start":"2026-12-16T08:00","end":"2026-12-16T09:00","reason":""}""")
                .andExpect(status().isBadRequest());
    }
}
