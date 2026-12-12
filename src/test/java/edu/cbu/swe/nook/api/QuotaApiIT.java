package edu.cbu.swe.nook.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** CR-01 through the API: 4 hours per student per day, across rooms; cancelled time is given back. */
class QuotaApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    @Test
    void fifthHourOnTheSameDayIsRefusedEvenInAnotherRoom() throws Exception {
        api.book("ayse", "A-1", "2026-12-16T09:00", "2026-12-16T12:00").andExpect(status().isCreated());
        api.book("ayse", "B-2", "2026-12-16T14:00", "2026-12-16T15:00").andExpect(status().isCreated());
        api.book("ayse", "B-3", "2026-12-16T16:00", "2026-12-16T16:30")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("QUOTA_EXCEEDED"));
    }

    @Test
    void quotaIsPerDay() throws Exception {
        api.book("ayse", "A-1", "2026-12-16T09:00", "2026-12-16T12:00").andExpect(status().isCreated());
        api.book("ayse", "A-1", "2026-12-16T13:00", "2026-12-16T14:00").andExpect(status().isCreated());
        api.book("ayse", "A-1", "2026-12-17T09:00", "2026-12-17T12:00").andExpect(status().isCreated());
    }

    @Test
    void cancelledTimeDoesNotCount() throws Exception {
        long id = api.bookId("ayse", "A-1", "2026-12-16T09:00", "2026-12-16T12:00");
        api.book("ayse", "A-2", "2026-12-16T13:00", "2026-12-16T14:00").andExpect(status().isCreated());
        api.cancel("ayse", id).andExpect(status().isOk());
        api.book("ayse", "A-3", "2026-12-16T15:00", "2026-12-16T18:00").andExpect(status().isCreated());
    }

    @Test
    void otherStudentsAndStaffAreNotAffected() throws Exception {
        api.book("ayse", "A-1", "2026-12-16T09:00", "2026-12-16T12:00");
        api.book("ayse", "A-2", "2026-12-16T12:00", "2026-12-16T13:00");
        api.book("mert", "A-3", "2026-12-16T09:00", "2026-12-16T12:00").andExpect(status().isCreated());
        api.book("desk", "B-1", "2026-12-16T08:00", "2026-12-16T11:00").andExpect(status().isCreated());
        api.book("desk", "B-1", "2026-12-16T11:00", "2026-12-16T14:00").andExpect(status().isCreated());
    }

    @Test
    void timeUsedBeforeEndingEarlyStillCounts() throws Exception {
        // NOOK-21 / SR-16 (review finding): ending early gives back only the unused part
        long id = api.bookId("ayse", "A-1", "2026-12-15T10:00", "2026-12-15T13:00");
        CLOCK.set(java.time.LocalDateTime.parse("2026-12-15T12:00"));
        api.endNow("ayse", id).andExpect(status().isOk());
        api.book("ayse", "B-2", "2026-12-15T14:00", "2026-12-15T16:00").andExpect(status().isCreated());
        api.book("ayse", "B-3", "2026-12-15T16:00", "2026-12-15T16:30")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("QUOTA_EXCEEDED"));
    }
}
