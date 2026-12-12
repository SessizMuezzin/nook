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

    /** All reservations of any room in the given states that overlap [start, end), with room and owner loaded. */
    @Query("""
            select r from Reservation r join fetch r.room join fetch r.owner
            where r.status in :statuses and r.startTime < :end and r.endTime > :start
            order by r.startTime
            """)
    List<Reservation> findAllOverlapping(@Param("start") LocalDateTime start,
                                         @Param("end") LocalDateTime end,
                                         @Param("statuses") Collection<ReservationStatus> statuses);

    /** Bookings of one owner in the given states that start on [dayStart, dayEnd). Used by the daily quota (CR-01). */
    @Query("""
            select r from Reservation r
            where r.owner.id = :ownerId and r.status in :statuses
              and r.startTime >= :dayStart and r.startTime < :dayEnd
            """)
    List<Reservation> findOwnedStartingBetween(@Param("ownerId") Long ownerId,
                                               @Param("dayStart") LocalDateTime dayStart,
                                               @Param("dayEnd") LocalDateTime dayEnd,
                                               @Param("statuses") Collection<ReservationStatus> statuses);

    /** NOOK-20: bookings of one owner in the given states that overlap [start, end), in any room. */
    @Query("""
            select r from Reservation r
            where r.owner.id = :ownerId and r.status in :statuses
              and r.startTime < :end and r.endTime > :start
            """)
    List<Reservation> findOwnedOverlapping(@Param("ownerId") Long ownerId,
                                           @Param("start") LocalDateTime start,
                                           @Param("end") LocalDateTime end,
                                           @Param("statuses") Collection<ReservationStatus> statuses);

    /** NOOK-23 / SR-25: pending requests of one owner that still hold a room (not lapsed, SR-22). */
    @Query("""
            select count(r) from Reservation r
            where r.owner.id = :ownerId and r.status = edu.cbu.swe.nook.domain.ReservationStatus.PENDING_APPROVAL
              and r.startTime >= :now
            """)
    long countPendingOwnedFrom(@Param("ownerId") Long ownerId, @Param("now") LocalDateTime now);

    @Query("""
            select r from Reservation r join fetch r.room join fetch r.owner
            where r.status = edu.cbu.swe.nook.domain.ReservationStatus.PENDING_APPROVAL and r.startTime >= :now
            order by r.createdAt
            """)
    List<Reservation> findPendingFrom(@Param("now") LocalDateTime now);

    @Query("select r from Reservation r join fetch r.room where r.owner.username = :username order by r.startTime desc")
    List<Reservation> findByOwnerUsername(@Param("username") String username);
}
