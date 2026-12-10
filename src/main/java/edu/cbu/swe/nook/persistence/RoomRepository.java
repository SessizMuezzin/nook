package edu.cbu.swe.nook.persistence;

import edu.cbu.swe.nook.domain.Room;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomRepository extends JpaRepository<Room, Long> {

    Optional<Room> findByCode(String code);

    List<Room> findAllByOrderByCodeAsc();

    /**
     * Loads the room with a row lock (SELECT ... FOR UPDATE). Booking requests for the same room
     * are serialised on this lock, so two requests cannot both pass the conflict check (ADR-002).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.code = :code")
    Optional<Room> findByCodeForUpdate(@Param("code") String code);
}
