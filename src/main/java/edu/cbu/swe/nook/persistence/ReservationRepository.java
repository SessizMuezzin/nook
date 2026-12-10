package edu.cbu.swe.nook.persistence;

import edu.cbu.swe.nook.domain.Reservation;
import edu.cbu.swe.nook.domain.ReservationStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** Reservations in the given states whose half-open interval overlaps [start, end). */
    @Query("""
            select r from Reservation r
            where r.room.id = :roomId and r.status in :statuses
              and r.startTime < :end and r.endTime > :start
            order by r.startTime
            """)
    List<Reservation> findOverlapping(@Param("roomId") Long roomId,
                                      @Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end,
                                      @Param("statuses") Collection<ReservationStatus> statuses);

    @Query("select r from Reservation r join fetch r.room where r.owner.username = :username order by r.startTime desc")
    List<Reservation> findByOwnerUsername(@Param("username") String username);
}
