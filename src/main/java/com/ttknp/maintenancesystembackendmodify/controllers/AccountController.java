package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.AccountDTO;
import com.ttknp.maintenancesystembackendmodify.dto.SocialLoginDTO;
import com.ttknp.maintenancesystembackendmodify.entities.Account;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import com.ttknp.maintenancesystembackendmodify.services.social.SocialLoginService;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/** Everybody's own account. Each change answers with the account as it is now */
@CommonRestAPI(configPath = "/api/account")
public class AccountController {

    // Spring writes what it receives to its debug log, and these are not for the log
    public record PasswordChange(String current, String next) {
        @Override
        public String toString() {
            return "PasswordChange";
        }
    }

    public record EmailConfirmation(String token) {
        @Override
        public String toString() {
            return "EmailConfirmation";
        }
    }

    public record InvitationAnswer(String token, String password) {
        @Override
        public String toString() {
            return "InvitationAnswer";
        }
    }

    private final AccountDTO accountDTO;
    private final SocialLoginDTO socialLoginDTO;
    private final SocialLoginService socialLoginService;

    public AccountController(AccountDTO accountDTO, SocialLoginDTO socialLoginDTO, SocialLoginService socialLoginService) {
        this.accountDTO = accountDTO;
        this.socialLoginDTO = socialLoginDTO;
        this.socialLoginService = socialLoginService;
    }

    @GetMapping
    public Account find(@AuthenticationPrincipal User user) {
        return accountDTO.find(user.getId());
    }

    @PutMapping("/details")
    public Account editDetails(@AuthenticationPrincipal User user, @RequestBody User details) {
        return accountDTO.editDetails(user.getId(), details);
    }

    @PutMapping("/password")
    public Account changePassword(@AuthenticationPrincipal User user, @RequestBody PasswordChange change) {
        return accountDTO.changePassword(user.getId(), change.current(), change.next());
    }

    @PutMapping(value = "/photo", consumes = MediaType.IMAGE_JPEG_VALUE)
    public Account savePhoto(@AuthenticationPrincipal User user, InputStream photo) throws IOException {
        return accountDTO.savePhoto(user.getId(), photo.readNBytes(AccountDTO.MAX_PHOTO_BYTES + 1)); // does not read on when it is too big
    }

    @DeleteMapping("/photo")
    public Account removePhoto(@AuthenticationPrincipal User user) {
        return accountDTO.removePhoto(user.getId());
    }

    /** Takes the new email and the current password */
    @PostMapping("/email")
    public Account requestEmailChange(@AuthenticationPrincipal User user, @RequestBody User login) {
        return accountDTO.requestEmailChange(user.getId(), login.getEmail(), login.getPassword());
    }

    @PostMapping("/email/resend")
    public Account resendEmailChange(@AuthenticationPrincipal User user) {
        return accountDTO.resendEmailChange(user.getId());
    }

    @DeleteMapping("/email")
    public Account cancelEmailChange(@AuthenticationPrincipal User user) {
        return accountDTO.cancelEmailChange(user.getId());
    }

    @PostMapping("/social")
    public Account connectSocial(@AuthenticationPrincipal User user, @RequestBody UserRegisterController.SocialCode code) {
        socialLoginDTO.connect(user.getId(), socialLoginService.identify(code.provider(), code.code(), code.nonce(), code.codeVerifier()));
        return accountDTO.find(user.getId());
    }

    @DeleteMapping("/social")
    public Account disconnectSocial(@AuthenticationPrincipal User user, @RequestParam String provider) {
        socialLoginDTO.disconnect(accountDTO.findUser(user.getId()), provider);
        return accountDTO.find(user.getId());
    }

    /** Open to everybody, because the link may be opened on a phone where nobody is logged in */
    @PostMapping("/email/confirm")
    public Map<String, String> confirmEmailChange(@RequestBody EmailConfirmation confirmation) {
        return Map.of("email", accountDTO.confirmEmailChange(confirmation.token()));
    }

    /** Open to everybody too: whoever is invited has no login yet. A POST keeps the token out of the logs */
    @PostMapping("/invitation")
    public AccountDTO.Invitation findInvitation(@RequestBody EmailConfirmation confirmation) {
        return accountDTO.findInvitation(confirmation.token());
    }

    @PostMapping("/invitation/accept")
    public Map<String, String> acceptInvitation(@RequestBody InvitationAnswer answer) {
        return Map.of("email", accountDTO.acceptInvitation(answer.token(), answer.password()));
    }

}
