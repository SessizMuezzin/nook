package edu.cbu.swe.nook.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.cbu.swe.nook.domain.Room;
import edu.cbu.swe.nook.persistence.RoomRepository;
import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** NOOK-19 / SR-23 / DEF-04 through the API: a closed room is refused even if a client knows its code. */
class InactiveRoomApiIT extends IntegrationTestBase {

    @Autowired
    RoomRepository rooms;

    ApiClient api;
    boolean wasActive;

    // review of PR #18: put B-3 back into the state it had before the test, not always "active"
    @BeforeEach
    void closeB3() {
        api = new ApiClient(mvc);
        wasActive = rooms.findByCode("B-3").orElseThrow().isActive();
        setActive(false);
    }

    @AfterEach
    void restoreB3() {
        setActive(wasActive);
    }

    private void setActive(boolean active) {
        Room room = rooms.findByCode("B-3").orElseThrow();
        if (active) {
            room.activate();
        } else {
            room.deactivate();
        }
        rooms.save(room);
    }

    @Test
    void bookingAClosedRoomReturns409() throws Exception {
        api.book("ayse", "B-3", "2026-12-16T10:00", "2026-12-16T11:00")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROOM_NOT_AVAILABLE"))
                .andExpect(jsonPath("$.detail").value("Room B-3 is closed."));
    }
}
