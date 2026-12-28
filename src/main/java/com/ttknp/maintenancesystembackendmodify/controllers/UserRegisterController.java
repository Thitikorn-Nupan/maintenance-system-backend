package com.ttknp.maintenancesystembackendmodify.controllers;


import com.ttknp.maintenancesystembackendmodify.dto.UserDTO;
import com.ttknp.maintenancesystembackendmodify.entities.security.JwtResponse;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.entities.security.UserUpdateForRegister;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import com.ttknp.maintenancesystembackendmodify.helpers.jwt.JwtSpringSecurityContextHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@CommonRestAPI(configPath = "/api/register")
public class UserRegisterController {

    private final UserDTO userDTO;

    @Autowired
    public UserRegisterController(UserDTO userDTO) {
        this.userDTO = userDTO;
    }

    @PostMapping(value = "/login")
    public ResponseEntity<JwtResponse> login(@RequestBody User user) throws Exception {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userDTO.login(user));
    }

    @PostMapping(value = "/signIn")
    private ResponseEntity<Boolean> signIn(@RequestBody User user) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userDTO.signUp(user) > 0 );
    }

    @GetMapping(value = "/selectOne",params = "id")
    private ResponseEntity<User> selectOne(Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userDTO.findOneByPk(id));
    }

    @PutMapping(value = "/updateOne")
    private ResponseEntity<Boolean> selectOne(@RequestBody UserUpdateForRegister userUpdateForRegister) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userDTO.editOwnAccount(userUpdateForRegister) > 0);
    }


    @GetMapping("/principal")
    public ResponseEntity<Object> principal()  {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(JwtSpringSecurityContextHelper.getPrincipal());
    }
}
