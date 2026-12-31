package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.UserDTO;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** For the admin. Logging in and signing up are in UserRegisterController */
@CommonRestAPI(configPath = "/api/user")
public class UserController {

    private final UserDTO userDTO;

    @Autowired
    public UserController(UserDTO userDTO) {
        this.userDTO = userDTO;
    }

    @GetMapping(value = "/selectAll")
    public ResponseEntity<List<User>> selectAll() {
        return ResponseEntity.ok(userDTO.findAll());
    }

    @PostMapping(value = "/insertOne")
    public ResponseEntity<Boolean> insertOne(@RequestBody User user) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userDTO.saveModel(user) > 0);
    }

    @PutMapping(value = "/updateOne")
    public ResponseEntity<Boolean> updateOne(@RequestBody User user) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(userDTO.editModelByPk(user) > 0);
    }

    /** For an email that is not confirmed yet */
    @PostMapping(value = "/resendLink", params = "id")
    public ResponseEntity<Boolean> resendLink(Long id) {
        userDTO.resendLink(id);
        return ResponseEntity.ok(true);
    }

    @DeleteMapping(value = "/deleteOne",params = "id")
    public ResponseEntity<Boolean> deleteOne(Long id) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(userDTO.removeModelByPk(id) > 0);
    }

}
