package edu.cbu.swe.nook.api;

import static org.assertj.core.api.Assertions.assertThat;

import edu.cbu.swe.nook.domain.BookingRuleViolation;
import edu.cbu.swe.nook.persistence.ReservationRepository;
import edu.cbu.swe.nook.service.ReservationService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Persistence on the real database engine of the test environment (PostgreSQL 17):
 * the Flyway migrations apply, Hibernate validates the schema, and the row lock serialises
 * simultaneous bookings. Runs where Docker is available (CI); skipped on machines without Docker.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class PostgresPersistenceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    ReservationService service;

    @Autowired
    ReservationRepository reservations;

    @Test
    void migrationsApplyAndExactlyOneSimultaneousBookingWins() {
        LocalDate day = LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(3);
        LocalDateTime start = day.atTime(10, 0);
        String[] students = {"ayse", "mert", "zeynep", "emre"};
        // NOOK-21 (review finding): create all futures first and release them together with a latch;
        // joining inside the same stream ran the requests one after another, so no race could happen.
        var go = new java.util.concurrent.CountDownLatch(1);
        var pool = java.util.concurrent.Executors.newFixedThreadPool(8);
        try {
            var futures = IntStream.range(0, 8)
                    .mapToObj(i -> CompletableFuture.supplyAsync(() -> {
                        try {
                            go.await();
                            service.book(students[i % 4], "LAB-2", start, start.plusHours(2));
                            return "CREATED";
                        } catch (BookingRuleViolation ex) {
                            return ex.code().name();
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                            return "INTERRUPTED";
                        }
                    }, pool))
                    .toList();
            go.countDown();
            var outcomes = futures.stream().map(CompletableFuture::join).toList();
            assertThat(outcomes).filteredOn("CREATED"::equals).hasSize(1);
            assertThat(reservations.count()).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }
}
