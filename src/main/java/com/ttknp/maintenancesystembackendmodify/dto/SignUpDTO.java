package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.SignUp;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.select.JdbcSelectExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.update.JdbcUpdateExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.links.SecretToken;
import com.ttknp.maintenancesystembackendmodify.services.mail.EmailService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Signing up with an email. Nobody becomes a user before they opened the link that we send there. Anybody may ask for
 * such an email, so there are limits that keep others from being flooded, and our own mail account from being blocked
 */
@Service
public class SignUpDTO {

    private static final int MAX_EMAILS_TO_ONE = 5;
    private static final int MAX_EMAILS_IN_AN_HOUR = 30;

    private final UserDTO userDTO;
    private final EmailChangeDTO emailChangeDTO;
    private final EmailService emailService;
    private final JdbcSelectExecute jdbcSelectExecute;
    private final JdbcUpdateExecute jdbcUpdateExecute;

    public SignUpDTO(UserDTO userDTO, EmailChangeDTO emailChangeDTO, EmailService emailService, JdbcSelectExecute jdbcSelectExecute, JdbcUpdateExecute jdbcUpdateExecute) {
        this.userDTO = userDTO;
        this.emailChangeDTO = emailChangeDTO;
        this.emailService = emailService;
        this.jdbcSelectExecute = jdbcSelectExecute;
        this.jdbcUpdateExecute = jdbcUpdateExecute;
    }

    /** Sends the link, or sends it again */
    @Transactional
    public void signUp(String name, String newEmail) {
        String fullname = UserDTO.checkIsName(name);
        String email = EmailChangeDTO.checkIsEmail(newEmail);
        emailChangeDTO.checkIsFree(email);
        LocalDateTime now = LocalDateTime.now();
        int sentCount = 0;
        int sentLately = 0;
        for (SignUp signUp : jdbcSelectExecute.selectAll(SignUp.class)) {
            if (!isWaiting(signUp)) {
                remove(signUp);
                continue;
            }
            if (signUp.getSentAt().plusHours(1).isAfter(now)) {
                sentLately++;
            }
            if (signUp.getEmail().equalsIgnoreCase(email)) {
                Duration passed = Duration.between(signUp.getSentAt(), now);
                if (passed.compareTo(EmailChangeDTO.WAIT_BETWEEN_EMAILS) < 0) {
                    throw notAllowed("An email was sent less than a minute ago. Wait a moment, then try again");
                }
                sentCount = signUp.getSentCount();
            }
        }
        if (sentCount >= MAX_EMAILS_TO_ONE) {
            throw notAllowed("We already sent " + sentCount + " emails to this address. Look in the spam folder too, or ask the dormitory office");
        }
        if (sentLately >= MAX_EMAILS_IN_AN_HOUR) {
            throw notAllowed("Many people are signing up right now. Try again in an hour");
        }
        String token = SecretToken.create();
        jdbcUpdateExecute.deleteOne(SignUp.class, "email", email);
        try {
            jdbcUpdateExecute.insertOne(SignUp.class, new SignUp(email, fullname, SecretToken.hash(token), now, sentCount + 1));
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
        emailService.sendSignUp(email, fullname, token);
    }

    /** null when the link was not from a sign up, is too old or was already used */
    public SignUp findByToken(String token) {
        List<SignUp> found = token == null ? List.of() : jdbcSelectExecute.selectAllWhere(SignUp.class, "token_hash", SecretToken.hash(token));
        return found.isEmpty() || !isWaiting(found.get(0)) ? null : found.get(0);
    }

    /** Makes them a user. Returns false when the same link was used at the same moment */
    @Transactional
    public boolean complete(SignUp signUp, String encodedPassword) {
        if (remove(signUp) == 0) {
            return false;
        }
        userDTO.addConfirmed(signUp.getFullname(), signUp.getEmail(), encodedPassword);
        return true;
    }

    private Integer remove(SignUp signUp) {
        return jdbcUpdateExecute.deleteOne(SignUp.class, "token_hash", signUp.getTokenHash());
    }

    private static boolean isWaiting(SignUp signUp) {
        return signUp.getSentAt().plus(EmailChangeDTO.INVITATION_WORKS_FOR).isAfter(LocalDateTime.now());
    }

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

}
