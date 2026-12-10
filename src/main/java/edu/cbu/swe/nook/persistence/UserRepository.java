package edu.cbu.swe.nook.persistence;

import edu.cbu.swe.nook.domain.AppUser;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    /**
     * Loads the user with a row lock (SELECT ... FOR UPDATE). Bookings by the same person are serialised,
     * so the daily quota (SR-16) and the own-overlap rule (SR-24) hold under concurrent requests for
     * different rooms. Lock order is always user, then room (no deadlock with room-only paths).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from AppUser u where u.username = :username")
    Optional<AppUser> findByUsernameForUpdate(@Param("username") String username);
}
