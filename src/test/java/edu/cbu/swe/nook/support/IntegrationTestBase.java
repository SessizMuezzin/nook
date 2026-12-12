package edu.cbu.swe.nook.support;

import edu.cbu.swe.nook.persistence.ReservationRepository;
import edu.cbu.swe.nook.persistence.RoomBlockRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Full application context on H2 with the seeded synthetic rooms and users.
 * "Now" is Tuesday 2026-12-15 09:00 unless a test moves the clock.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegrationTestBase {

    public static final LocalDateTime DEFAULT_NOW = LocalDateTime.parse("2026-12-15T09:00");
    protected static final MutableClock CLOCK = new MutableClock(DEFAULT_NOW);

    @TestBean
    Clock clock;

    static Clock clock() {
        return CLOCK;
    }

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ReservationRepository reservations;

    @Autowired
    protected RoomBlockRepository blocks;

    @BeforeEach
    void resetState() {
        reservations.deleteAll();
        blocks.deleteAll();
        CLOCK.set(DEFAULT_NOW);
    }
}
