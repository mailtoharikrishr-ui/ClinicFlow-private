package com.cts.service;
import com.cts.entity.Room;
import com.cts.repository.RoomRepository;
import com.cts.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RoomService {
    @Autowired
    private RoomRepository roomRepository;

    public Room addRoom(Room room) {
        return roomRepository.save(room);
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room updateRoomStatus(Long id, String newStatus) {
        Room room = roomRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Room not found with id: " + id));
        room.setStatus(newStatus);
        return roomRepository.save(room);
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
    }
}
