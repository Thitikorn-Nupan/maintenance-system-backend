package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Account;
import com.ttknp.maintenancesystembackendmodify.entities.EmailChange;
import com.ttknp.maintenancesystembackendmodify.entities.SignUp;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.entities.UserPhoto;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.select.JdbcSelectExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.update.JdbcUpdateExecute;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;

/** What somebody may change about themselves. The id always comes from their login, never from what they send */
@Service
public class AccountDTO {

    /** The page sends a small square picture, so this is more than enough */
    public static final int MAX_PHOTO_BYTES = 1024 * 1024;
    private static final int MAX_PHOTO_PIXELS = 1024;
    private static final Duration WAIT_BETWEEN_CHANGES = Duration.ofDays(3);
    private static final String LINK_IS_USED = "This link has expired or was already used";

    public record Invitation(String fullname, String email) {
    }

    private final UserDTO userDTO;
    private final EmailChangeDTO emailChangeDTO;
    private final SignUpDTO signUpDTO;
    private final SocialAccountDTO socialAccountDTO;
    private final JdbcSelectExecute jdbcSelectExecute;
    private final JdbcUpdateExecute jdbcUpdateExecute;

    public AccountDTO(UserDTO userDTO, EmailChangeDTO emailChangeDTO, SignUpDTO signUpDTO, SocialAccountDTO socialAccountDTO,
                      JdbcSelectExecute jdbcSelectExecute, JdbcUpdateExecute jdbcUpdateExecute) {
        this.userDTO = userDTO;
        this.emailChangeDTO = emailChangeDTO;
        this.signUpDTO = signUpDTO;
        this.socialAccountDTO = socialAccountDTO;
        this.jdbcSelectExecute = jdbcSelectExecute;
        this.jdbcUpdateExecute = jdbcUpdateExecute;
    }

    public Account find(Long id) {
        List<UserPhoto> photos = jdbcSelectExecute.selectAllWhere(UserPhoto.class, "uid", id);
        User user = findUser(id);
        EmailChange change = emailChangeDTO.findOf(id);
        LocalDateTime lockedUntil = lockedUntil(change);
        return new Account(
                user,
                photos.isEmpty() ? null : "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(photos.get(0).getPhoto()),
                EmailChangeDTO.isWaiting(user, change) ? change.getEmail() : null,
                lockedUntil == null ? null : lockedUntil.atZone(ZoneId.systemDefault()).toInstant(),
                user.getPassword() != null,
                socialAccountDTO.findProvidersOf(id));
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
        if (user.getEmail() == null) {
            throw notAllowed("Add an email first. You choose the password with the link that we send there");
        }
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
        EmailChange change = emailChangeDTO.findOf(id);
        if (lockedUntil(change) != null) {
            throw notAllowed("The email was changed less than " + WAIT_BETWEEN_CHANGES.toDays() + " days ago");
        }
        if (newEmail != null && newEmail.trim().equalsIgnoreCase(user.getEmail())) {
            throw notAllowed("This is already your email");
        }
        emailChangeDTO.checkWaitedSince(change);
        emailChangeDTO.send(user, newEmail, false);
        return find(id);
    }

    /** The password was already checked when the change was asked for */
    @Transactional
    public Account resendEmailChange(Long id) {
        EmailChange change = emailChangeDTO.findOf(id);
        if (!EmailChangeDTO.isOpen(change)) {
            throw notAllowed("There is no new email to confirm");
        }
        emailChangeDTO.checkWaitedSince(change);
        emailChangeDTO.send(findUser(id), change.getEmail(), false);
        return find(id);
    }

    public Account cancelEmailChange(Long id) {
        if (EmailChangeDTO.isOpen(emailChangeDTO.findOf(id))) { // one that is done stays, because it says when the next may be
            emailChangeDTO.remove(id);
        }
        return find(id);
    }

    /** Whoever has the link can read the mail of the new address, so this takes no login. Returns the new email */
    @Transactional
    public String confirmEmailChange(String token) {
        EmailChange change = findWaiting(token, false);
        emailChangeDTO.checkIsFree(change.getEmail());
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

    /** Who the link in an invitation or a sign up is for. Like the next method it takes no login, because the link is the proof */
    public Invitation findInvitation(String token) {
        SignUp signUp = signUpDTO.findByToken(token);
        if (signUp != null) {
            return new Invitation(signUp.getFullname(), signUp.getEmail());
        }
        EmailChange change = findWaiting(token, true);
        return new Invitation(findUser(change.getUid()).getFullname(), change.getEmail());
    }

    /** From now on they can log in, with the email that the link was sent to. Returns that email */
    @Transactional
    public String acceptInvitation(String token, String password) {
        SignUp signUp = signUpDTO.findByToken(token);
        EmailChange change = signUp == null ? findWaiting(token, true) : null;
        String encoded = userDTO.encodeNew(password == null ? "" : password);
        if (signUp != null) {
            if (!signUpDTO.complete(signUp, encoded)) {
                throw notAllowed(LINK_IS_USED);
            }
            return signUp.getEmail();
        }
        emailChangeDTO.checkIsFree(change.getEmail());
        if (emailChangeDTO.remove(change.getUid()) == 0) { // the same link was used at the same moment
            throw notAllowed(LINK_IS_USED);
        }
        User user = findUser(change.getUid());
        user.setEmail(change.getEmail());
        user.setPassword(encoded);
        userDTO.update(user);
        return change.getEmail();
    }

    private EmailChange findWaiting(String token, boolean invitation) {
        EmailChange change = emailChangeDTO.findByToken(token);
        User user = change == null ? null : findUser(change.getUid());
        if (user == null || EmailChangeDTO.isInvitation(user) != invitation || !EmailChangeDTO.isWaiting(user, change)) {
            throw notAllowed(LINK_IS_USED);
        }
        return change;
    }

    /** Somebody who only logs in with LINE or Google has none to ask for */
    private void checkPassword(User user, String password) {
        if (user.getPassword() != null && !userDTO.hasPassword(user, password)) {
            throw notAllowed("The current password is not correct");
        }
    }

    public User findUser(Long id) {
        List<User> users = jdbcSelectExecute.selectAllWhere(User.class, "id", id);
        if (users.isEmpty()) {
            throw notAllowed("This account no longer exists");
        }
        return users.get(0);
    }

    private <T> void insert(Class<T> type, T model) {
        try {
            jdbcUpdateExecute.insertOne(type, model);
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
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

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

}
