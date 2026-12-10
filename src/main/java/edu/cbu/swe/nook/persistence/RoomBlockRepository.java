package edu.cbu.swe.nook.persistence;

import edu.cbu.swe.nook.domain.RoomBlock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomBlockRepository extends JpaRepository<RoomBlock, Long> {

    @Query("select b from RoomBlock b where b.room.id = :roomId and b.startTime < :end and b.endTime > :start")
    List<RoomBlock> findOverlapping(@Param("roomId") Long roomId, @Param("start") LocalDateTime start,
                                    @Param("end") LocalDateTime end);

    @Query("select b from RoomBlock b join fetch b.room where b.startTime < :end and b.endTime > :start order by b.startTime")
    List<RoomBlock> findAllOverlapping(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
