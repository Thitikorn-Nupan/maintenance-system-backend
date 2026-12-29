package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.RoomDTO;
import com.ttknp.maintenancesystembackendmodify.entities.Room;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** For the admin */
@CommonRestAPI(configPath = "/api/room")
public class RoomController {

    private final RoomDTO roomDTO;

    @Autowired
    public RoomController(RoomDTO roomDTO) {
        this.roomDTO = roomDTO;
    }

    @GetMapping(value = "/selectAll") // For the rooms page, and the dropdown in the user form
    public ResponseEntity<List<Room>> selectAll() {
        return ResponseEntity.ok(roomDTO.findAll());
    }

    @PostMapping(value = "/insertOne")
    public ResponseEntity<Boolean> insertOne(@RequestBody Room room) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(roomDTO.saveModel(room) > 0);
    }

    @PutMapping(value = "/updateOne")
    public ResponseEntity<Boolean> updateOne(@RequestBody Room room) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(roomDTO.editModelByPk(room) > 0);
    }

    @DeleteMapping(value = "/deleteOne",params = "rid")
    public ResponseEntity<Boolean> deleteOne(Long rid) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(roomDTO.removeModelByPk(rid) > 0);
    }

}
