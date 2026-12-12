package edu.cbu.swe.nook.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "room")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomType type;

    private int capacity;

    private boolean active = true;

    protected Room() {
    }

    public Room(String code, String name, RoomType type, int capacity) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public RoomType getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    /** Closes the room for bookings (e.g. under renovation). It disappears from the availability grid. */
    public void deactivate() {
        active = false;
    }

    /** Opens a closed room again. */
    public void activate() {
        active = true;
    }

    public boolean isActive() {
        return active;
    }
}
