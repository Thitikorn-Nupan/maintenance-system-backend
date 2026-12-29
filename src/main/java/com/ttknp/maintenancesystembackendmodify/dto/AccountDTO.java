package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Account;
import com.ttknp.maintenancesystembackendmodify.entities.EmailChange;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.entities.UserPhoto;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.select.JdbcSelectExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.update.JdbcUpdateExecute;
import com.ttknp.maintenancesystembackendmodify.services.mail.EmailService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.List;

/** What somebody may change about themselves. The id always comes from their login, never from what they send */
@Service
public class AccountDTO {

    /** The page sends a small square picture, so this is more than enough */
    public static final int MAX_PHOTO_BYTES = 1024 * 1024;
    private static final int MAX_PHOTO_PIXELS = 1024;
    private static final Duration LINK_WORKS_FOR = Duration.ofHours(1);
    private static final Duration WAIT_BETWEEN_CHANGES = Duration.ofDays(3);
    private static final Duration WAIT_BETWEEN_EMAILS = Duration.ofMinutes(1);

    private final UserDTO userDTO;
    private final EmailService emailService;
    private final JdbcSelectExecute jdbcSelectExecute;
    private final JdbcUpdateExecute jdbcUpdateExecute;
    private final SecureRandom random = new SecureRandom();

    public AccountDTO(UserDTO userDTO, EmailService emailService, JdbcSelectExecute jdbcSelectExecute, JdbcUpdateExecute jdbcUpdateExecute) {
        this.userDTO = userDTO;
        this.emailService = emailService;
        this.jdbcSelectExecute = jdbcSelectExecute;
        this.jdbcUpdateExecute = jdbcUpdateExecute;
    }

    public Account find(Long id) {
        List<UserPhoto> photos = jdbcSelectExecute.selectAllWhere(UserPhoto.class, "uid", id);
        EmailChange change = findChange("uid", id);
        LocalDateTime lockedUntil = lockedUntil(change);
        return new Account(
                findUser(id),
                photos.isEmpty() ? null : "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(photos.get(0).getPhoto()),
                isWaiting(change) ? change.getEmail() : null,
                lockedUntil == null ? null : lockedUntil.atZone(ZoneId.systemDefault()).toInstant());
    }

    /** The room and the role stay with the admin */
    public Account editDetails(Long id, User details) {
        if (details.getFullname() == null || details.getFullname().isBlank()) {
            throw notAllowed("Enter your full name");
        }
        if (details.getPhone() != null && !details.getPhone().isBlank() && !details.getPhone().matches("0\\d{9}")) {
            throw notAllowed("Enter a phone number of 10 digits that starts with 0");
        }
        User user = findUser(id);
        user.setFullname(details.getFullname().trim());
        user.setPhone(details.getPhone());
        user.setBirthday(details.getBirthday());
        user.setGender(details.getGender());
        userDTO.update(user);
        return find(id);
    }

    public Account changePassword(Long id, String current, String next) {
        User user = findUser(id);
        checkPassword(user, current);
        user.setPassword(userDTO.encodeNew(next == null ? "" : next));
        userDTO.update(user);
        return find(id);
    }

    @Transactional
    public Account savePhoto(Long id, byte[] photo) {
        if (!isSmallJpeg(photo)) {
            throw notAllowed("The photo needs to be a JPEG of up to 1 MB and 1024 x 1024 pixels");
        }
        jdbcUpdateExecute.deleteOne(UserPhoto.class, "uid", id);
        insert(UserPhoto.class, new UserPhoto(id, photo));
        return find(id);
    }

    public Account removePhoto(Long id) {
        jdbcUpdateExecute.deleteOne(UserPhoto.class, "uid", id);
        return find(id);
    }

    /** Sends a link to the new email. The current one stays until that link is opened */
    @Transactional
    public Account requestEmailChange(Long id, String newEmail, String password) {
        User user = findUser(id);
        checkPassword(user, password);
        if (lockedUntil(findChange("uid", id)) != null) {
            throw notAllowed("The email was changed less than " + WAIT_BETWEEN_CHANGES.toDays() + " days ago");
        }
        String email = newEmail == null ? "" : newEmail.trim();
        if (!email.matches("[^\\s@<>(),;:\"\\[\\]]+@[^\\s@<>(),;:\"\\[\\]]+") || email.length() > 200) {
            throw notAllowed("Enter a full email, for example name@example.com");
        }
        if (email.equalsIgnoreCase(user.getEmail())) {
            throw notAllowed("This is already your email");
        }
        sendLink(user, email);
        return find(id);
    }

    /** The password was already checked when the change was asked for */
    @Transactional
    public Account resendEmailChange(Long id) {
        EmailChange change = findChange("uid", id);
        if (change == null || change.getConfirmedAt() != null) {
            throw notAllowed("There is no new email to confirm");
        }
        sendLink(findUser(id), change.getEmail());
        return find(id);
    }

    public Account cancelEmailChange(Long id) {
        if (isWaiting(findChange("uid", id))) { // one that is done stays, because it says when the next may be
            jdbcUpdateExecute.deleteOne(EmailChange.class, "uid", id);
        }
        return find(id);
    }

    /** Whoever has the link can read the mail of the new address, so this takes no login. Returns the new email */
    @Transactional
    public String confirmEmailChange(String token) {
        EmailChange change = token == null ? null : findChange("token_hash", hash(token));
        if (!isWaiting(change)) {
            throw notAllowed("This link has expired or was already used");
        }
        checkIsFree(change.getEmail());
        User user = findUser(change.getUid());
        user.setEmail(change.getEmail());
        userDTO.update(user);
        change.setConfirmedAt(LocalDateTime.now());
        try {
            jdbcUpdateExecute.updateOne(EmailChange.class, change, "uid");
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
        return change.getEmail();
    }

    /** A newer link replaces the older one. When sending fails, the transaction brings the older one back */
    private void sendLink(User user, String email) {
        checkIsFree(email);
        EmailChange previous = findChange("uid", user.getId());
        if (previous != null && previous.getSentAt().plus(WAIT_BETWEEN_EMAILS).isAfter(LocalDateTime.now())) {
            throw notAllowed("An email was sent less than a minute ago. Wait a moment, then try again");
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        jdbcUpdateExecute.deleteOne(EmailChange.class, "uid", user.getId());
        insert(EmailChange.class, new EmailChange(user.getId(), email, hash(token), LocalDateTime.now()));
        emailService.sendEmailConfirmation(email, user.getFullname(), token);
    }

    private void checkIsFree(String email) {
        if (jdbcSelectExecute.selectCount(User.class, "email", email) > 0) {
            throw notAllowed(email + " is already in use");
        }
    }

    private void checkPassword(User user, String password) {
        if (!userDTO.hasPassword(user, password)) {
            throw notAllowed("The current password is not correct");
        }
    }

    private User findUser(Long id) {
        List<User> users = jdbcSelectExecute.selectAllWhere(User.class, "id", id);
        if (users.isEmpty()) {
            throw notAllowed("This account no longer exists");
        }
        return users.get(0);
    }

    private EmailChange findChange(String column, Object value) {
        List<EmailChange> changes = jdbcSelectExecute.selectAllWhere(EmailChange.class, column, value);
        return changes.isEmpty() ? null : changes.get(0);
    }

    private <T> void insert(Class<T> type, T model) {
        try {
            jdbcUpdateExecute.insertOne(type, model);
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    /** Whether the link that was sent still works */
    private static boolean isWaiting(EmailChange change) {
        return change != null && change.getConfirmedAt() == null
                && change.getSentAt().plus(LINK_WORKS_FOR).isAfter(LocalDateTime.now());
    }

    /** When the email may be changed again, or null when it may be changed now */
    private static LocalDateTime lockedUntil(EmailChange change) {
        if (change == null || change.getConfirmedAt() == null) {
            return null;
        }
        LocalDateTime until = change.getConfirmedAt().plus(WAIT_BETWEEN_CHANGES);
        return until.isAfter(LocalDateTime.now()) ? until : null;
    }

    /** Looks at the picture itself, because the browser of whoever sends it may claim anything */
    static boolean isSmallJpeg(byte[] photo) {
        if (photo.length == 0 || photo.length > MAX_PHOTO_BYTES) {
            return false;
        }
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(photo))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                return false;
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input);
                return "JPEG".equalsIgnoreCase(reader.getFormatName())
                        && reader.getWidth(0) <= MAX_PHOTO_PIXELS && reader.getHeight(0) <= MAX_PHOTO_PIXELS;
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            return false;
        }
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception); // every Java has it
        }
    }

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

}
