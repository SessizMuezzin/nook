package edu.cbu.swe.nook.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Staff closes a room for an interval (cleaning, maintenance, an event). No booking may overlap a block. */
@Entity
@Table(name = "room_block")
public class RoomBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private String reason;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    protected RoomBlock() {
    }

    public RoomBlock(Room room, TimeSlot slot, String reason, String createdBy) {
        this.room = room;
        this.startTime = slot.start();
        this.endTime = slot.end();
        this.reason = reason;
        this.createdBy = createdBy;
    }

    public TimeSlot slot() {
        return new TimeSlot(startTime, endTime);
    }

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public String getReason() {
        return reason;
    }

    public String getCreatedBy() {
        return createdBy;
    }
}
