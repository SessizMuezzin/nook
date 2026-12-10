package edu.cbu.swe.nook.web;

import edu.cbu.swe.nook.persistence.RoomRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    public record RoomView(String code, String name, String type, int capacity, boolean active) {
    }

    private final RoomRepository rooms;

    public RoomController(RoomRepository rooms) {
        this.rooms = rooms;
    }

    @GetMapping
    public List<RoomView> all() {
        return rooms.findAllByOrderByCodeAsc().stream()
                .map(r -> new RoomView(r.getCode(), r.getName(), r.getType().name(), r.getCapacity(), r.isActive()))
                .toList();
    }
}
