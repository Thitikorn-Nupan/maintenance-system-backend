package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.EmailChange;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.select.JdbcSelectExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.update.JdbcUpdateExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.links.SecretToken;
import com.ttknp.maintenancesystembackendmodify.services.mail.EmailService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * The links that prove an email. Somebody who has one confirms their new email with it. Somebody without one is
 * invited, or asked for it themselves: with the link they choose their first password too. Callers need a transaction, so that nothing is saved when
 * the email can not be sent
 */
@Service
public class EmailChangeDTO {

    private static final Duration CHANGE_WORKS_FOR = Duration.ofHours(1);
    static final Duration INVITATION_WORKS_FOR = Duration.ofDays(3); // nobody is waiting for it at their inbox
    static final Duration WAIT_BETWEEN_EMAILS = Duration.ofMinutes(1);

    private final EmailService emailService;
    private final JdbcSelectExecute jdbcSelectExecute;
    private final JdbcUpdateExecute jdbcUpdateExecute;

    public EmailChangeDTO(EmailService emailService, JdbcSelectExecute jdbcSelectExecute, JdbcUpdateExecute jdbcUpdateExecute) {
        this.emailService = emailService;
        this.jdbcSelectExecute = jdbcSelectExecute;
        this.jdbcUpdateExecute = jdbcUpdateExecute;
    }

    public List<EmailChange> findAll() {
        return jdbcSelectExecute.selectAll(EmailChange.class);
    }

    /** null when there is none */
    public EmailChange findOf(Long uid) {
        return findOne("uid", uid);
    }

    /** null when there is none */
    public EmailChange findByToken(String token) {
        return token == null ? null : findOne("token_hash", SecretToken.hash(token));
    }

    /** Somebody without a login that the admin invited with this email, or null. Also when the link is too old by now */
    public User findInvited(String email) {
        return jdbcSelectExecute.selectAllWhere(EmailChange.class, "email", email).stream()
                .filter(EmailChangeDTO::isOpen)
                .flatMap(change -> jdbcSelectExecute.selectAllWhere(User.class, "id", change.getUid()).stream())
                .filter(EmailChangeDTO::isInvitation)
                .findFirst().orElse(null);
    }

    /** Without the spaces around it */
    static String checkIsEmail(String text) {
        String email = text == null ? "" : text.trim();
        if (!email.matches("[^\\s@<>(),;:\"\\[\\]]+@[^\\s@<>(),;:\"\\[\\]]+") || email.length() > 200) {
            throw notAllowed("Enter a full email, for example name@example.com");
        }
        return email;
    }

    /** Sends a link to the email. A newer link replaces the older one */
    public void send(User user, String newEmail, boolean byAdmin) {
        String email = checkIsEmail(newEmail);
        checkIsFree(email);
        String token = SecretToken.create();
        remove(user.getId());
        try {
            jdbcUpdateExecute.insertOne(EmailChange.class, new EmailChange(user.getId(), email, SecretToken.hash(token), LocalDateTime.now()));
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
        if (!isInvitation(user)) {
            emailService.sendEmailConfirmation(email, user.getFullname(), token);
        } else if (byAdmin) {
            emailService.sendInvitation(email, user.getFullname(), token);
        } else {
            emailService.sendSignUp(email, user.getFullname(), token);
        }
    }

    public void checkWaitedSince(EmailChange previous) {
        if (previous != null && previous.getSentAt().plus(WAIT_BETWEEN_EMAILS).isAfter(LocalDateTime.now())) {
            throw notAllowed("An email was sent less than a minute ago. Wait a moment, then try again");
        }
    }

    public void checkIsFree(String email) {
        if (jdbcSelectExecute.selectCount(User.class, "email", email) > 0) {
            throw notAllowed(email + " is already in use");
        }
    }

    public Integer remove(Long uid) {
        return jdbcUpdateExecute.deleteOne(EmailChange.class, "uid", uid);
    }

    /** Whether the link that was sent still works */
    public static boolean isWaiting(User user, EmailChange change) {
        return isOpen(change) && worksUntil(user, change).isAfter(LocalDateTime.now());
    }

    /** Whether the email was not confirmed yet, also when the link is too old by now */
    public static boolean isOpen(EmailChange change) {
        return change != null && change.getConfirmedAt() == null;
    }

    public static LocalDateTime worksUntil(User user, EmailChange change) {
        return change.getSentAt().plus(isInvitation(user) ? INVITATION_WORKS_FOR : CHANGE_WORKS_FOR);
    }

    /** Somebody without an email logs in with LINE or Google, or not at all */
    public static boolean isInvitation(User user) {
        return user.getEmail() == null;
    }

    private EmailChange findOne(String column, Object value) {
        List<EmailChange> changes = jdbcSelectExecute.selectAllWhere(EmailChange.class, column, value);
        return changes.isEmpty() ? null : changes.get(0);
    }

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

}
