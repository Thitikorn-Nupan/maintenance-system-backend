package com.ttknp.maintenancesystembackendmodify.controllers;


import com.ttknp.maintenancesystembackendmodify.dto.SignUpDTO;
import com.ttknp.maintenancesystembackendmodify.dto.SocialLoginDTO;
import com.ttknp.maintenancesystembackendmodify.dto.UserDTO;
import com.ttknp.maintenancesystembackendmodify.entities.security.JwtResponse;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import com.ttknp.maintenancesystembackendmodify.helpers.jwt.JwtSpringSecurityContextHelper;
import com.ttknp.maintenancesystembackendmodify.services.social.SocialLoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@CommonRestAPI(configPath = "/api/register")
public class UserRegisterController {

    // Spring writes what it receives to its debug log, and these are not for the log
    public record SocialStart(String provider) {
    }

    public record SocialCode(String provider, String code, String nonce, String codeVerifier) {
        @Override
        public String toString() {
            return "SocialCode";
        }
    }

    public record SocialTicket(String ticket, String fullname, String email, String code) {
        @Override
        public String toString() {
            return "SocialTicket";
        }
    }

    private final UserDTO userDTO;
    private final SignUpDTO signUpDTO;
    private final SocialLoginDTO socialLoginDTO;
    private final SocialLoginService socialLoginService;

    @Autowired
    public UserRegisterController(UserDTO userDTO, SignUpDTO signUpDTO, SocialLoginDTO socialLoginDTO, SocialLoginService socialLoginService) {
        this.userDTO = userDTO;
        this.signUpDTO = signUpDTO;
        this.socialLoginDTO = socialLoginDTO;
        this.socialLoginService = socialLoginService;
    }

    @PostMapping(value = "/login")
    public ResponseEntity<JwtResponse> login(@RequestBody User user) throws Exception {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userDTO.login(user));
    }

    /** Takes a name and an email, and sends the link that finishes it */
    @PostMapping(value = "/signUp")
    public ResponseEntity<Boolean> signUp(@RequestBody User user) {
        signUpDTO.signUp(user.getFullname(), user.getEmail());
        return ResponseEntity.ok(true);
    }

    /** The address of LINE or Google to go to. The account settings use it too */
    @PostMapping(value = "/social/start")
    public SocialLoginService.Start startSocial(@RequestBody SocialStart start) {
        return socialLoginService.start(start.provider());
    }

    @PostMapping(value = "/social/login")
    public SocialLoginDTO.Result loginSocial(@RequestBody SocialCode code) {
        return socialLoginDTO.login(socialLoginService.identify(code.provider(), code.code(), code.nonce(), code.codeVerifier()));
    }

    @PostMapping(value = "/social/signUp")
    public SocialLoginDTO.Result signUpSocial(@RequestBody SocialTicket ticket) {
        return socialLoginDTO.signUp(ticket.ticket(), ticket.fullname());
    }

    /** Sends a code to the email, for somebody whose email LINE or Google does not prove */
    @PostMapping(value = "/social/email")
    public ResponseEntity<Boolean> sendSocialCode(@RequestBody SocialTicket ticket) {
        socialLoginDTO.sendCode(ticket.ticket(), ticket.fullname(), ticket.email());
        return ResponseEntity.ok(true);
    }

    @PostMapping(value = "/social/confirm")
    public SocialLoginDTO.Result confirmSocialCode(@RequestBody SocialTicket ticket) {
        return socialLoginDTO.confirmCode(ticket.ticket(), ticket.code());
    }

    @GetMapping(value = "/selectOne",params = "id")
    private ResponseEntity<User> selectOne(Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userDTO.findOneByPk(id));
    }

    @GetMapping("/principal")
    public ResponseEntity<Object> principal()  {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(JwtSpringSecurityContextHelper.getPrincipal());
    }
}
