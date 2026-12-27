package com.ttknp.maintenancesystembackendmodify.controllers;


import com.ttknp.maintenancesystembackendmodify.dto.security.UserForRegisterDTO;
import com.ttknp.maintenancesystembackendmodify.entities.security.JwtResponse;
import com.ttknp.maintenancesystembackendmodify.entities.security.UserForRegister;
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

    private final UserForRegisterDTO userRegisterDTO;

    @Autowired
    public UserRegisterController(UserForRegisterDTO userRegisterDTO) {
        this.userRegisterDTO = userRegisterDTO;
    }

    @PostMapping(value = "/login")
    public ResponseEntity<JwtResponse> login(@RequestBody UserForRegister user) throws Exception {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userRegisterDTO.login(user));
    }

    @PostMapping(value = "/signIn")
    private ResponseEntity<Boolean> signIn(@RequestBody UserForRegister user) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userRegisterDTO.saveModel(user) > 0 );
    }

    @GetMapping(value = "/selectOne",params = "id")
    private ResponseEntity<UserForRegister> selectOne(Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userRegisterDTO.findOneByPk(id));
    }

    @PutMapping(value = "/updateOne")
    private ResponseEntity<Boolean> selectOne(@RequestBody UserUpdateForRegister userUpdateForRegister) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userRegisterDTO.editUserForRegister(userUpdateForRegister) > 0);
    }


    @GetMapping("/principal")
    public ResponseEntity<Object> principal()  {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(JwtSpringSecurityContextHelper.getPrincipal());
    }
}
