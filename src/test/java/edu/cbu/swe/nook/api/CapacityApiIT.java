package edu.cbu.swe.nook.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** NOOK-17 / SR-20 through the API: A-3 has 4 seats; groupSize is optional. */
class CapacityApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    private static String body(int groupSize) {
        return "{\"roomCode\":\"A-3\",\"start\":\"2026-12-16T10:00\",\"end\":\"2026-12-16T11:00\",\"groupSize\":" + groupSize + "}";
    }

    @Test
    void groupLargerThanTheRoomIsRefusedWith422() throws Exception {
        api.postJson("ayse", "/api/reservations", body(5))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("OVER_CAPACITY"));
    }

    @Test
    void groupOfZeroOrNegativeIsRefusedWith422() throws Exception {
        // review of PR #16: the lower boundary through the API
        for (int size : new int[] {0, -1}) {
            api.postJson("ayse", "/api/reservations", body(size))
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.code").value("INVALID_GROUP_SIZE"));
        }
    }

    @Test
    void groupThatFitsIsBooked() throws Exception {
        api.postJson("ayse", "/api/reservations", body(4)).andExpect(status().isCreated());
    }

    @Test
    void requestWithoutGroupSizeStillWorks() throws Exception {
        api.book("ayse", "A-3", "2026-12-16T10:00", "2026-12-16T11:00").andExpect(status().isCreated());
    }
}
