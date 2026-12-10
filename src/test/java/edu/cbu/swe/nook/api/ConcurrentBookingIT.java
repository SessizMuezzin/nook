package edu.cbu.swe.nook.api;

import static org.assertj.core.api.Assertions.assertThat;

import edu.cbu.swe.nook.domain.BookingRuleViolation;
import edu.cbu.swe.nook.domain.ViolationCode;
import edu.cbu.swe.nook.service.ReservationService;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * SR-09 / BR-08 / NFR-02: when several students ask for the same free slot at the same moment,
 * exactly one booking is stored and every other request gets ROOM_NOT_AVAILABLE.
 * Repeated to make an interleaving bug likely to show up.
 */
class ConcurrentBookingIT extends IntegrationTestBase {

    static final int PARALLEL_REQUESTS = 8;
    static final String[] STUDENTS = {"ayse", "mert", "zeynep", "emre"};

    @Autowired
    ReservationService service;

    @RepeatedTest(5)
    void exactlyOneOfManySimultaneousRequestsWins() throws Exception {
        LocalDateTime start = LocalDateTime.parse("2026-12-15T14:00");
        LocalDateTime end = LocalDateTime.parse("2026-12-15T16:00");
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(PARALLEL_REQUESTS);
        List<Future<String>> results = new ArrayList<>();
        try {
            for (int i = 0; i < PARALLEL_REQUESTS; i++) {
                String student = STUDENTS[i % STUDENTS.length];
                Callable<String> request = () -> {
                    go.await();
                    try {
                        service.book(student, "A-1", start, end);
                        return "CREATED";
                    } catch (BookingRuleViolation ex) {
                        return ex.code().name();
                    }
                };
                results.add(pool.submit(request));
            }
            go.countDown();
            List<String> outcomes = new ArrayList<>();
            for (Future<String> f : results) {
                outcomes.add(f.get(30, TimeUnit.SECONDS));
            }
            assertThat(outcomes).filteredOn("CREATED"::equals).hasSize(1);
            assertThat(outcomes).filteredOn(o -> !o.equals("CREATED"))
                    .hasSize(PARALLEL_REQUESTS - 1)
                    .allMatch(ViolationCode.ROOM_NOT_AVAILABLE.name()::equals);
            assertThat(reservations.count()).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }
}
