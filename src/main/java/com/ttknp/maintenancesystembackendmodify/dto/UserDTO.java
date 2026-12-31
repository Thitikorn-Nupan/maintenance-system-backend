package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.configuration.jwt.JwtAuthenticateTokenConfiguration;
import com.ttknp.maintenancesystembackendmodify.entities.EmailChange;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.entities.security.JwtResponse;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import com.ttknp.maintenancesystembackendmodify.services.jwt.JwtService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserDTO extends ModelJdbcExecuteHelper<User> {

    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RoomDTO roomDTO;
    private final EmailChangeDTO emailChangeDTO;
    private final SocialAccountDTO socialAccountDTO;

    public UserDTO(@Qualifier("bcryptEncoder") PasswordEncoder passwordEncoder, JwtService jwtService, RoomDTO roomDTO, EmailChangeDTO emailChangeDTO, SocialAccountDTO socialAccountDTO) {
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.roomDTO = roomDTO;
        this.emailChangeDTO = emailChangeDTO;
        this.socialAccountDTO = socialAccountDTO;
    }

    public JwtResponse login(User user) {
        return startSession(findByLogin(user.getEmail(), user.getPassword()));
    }

    public JwtResponse startSession(User user) {
        String token = jwtService.generateToken(null, user).compact();
        JwtResponse jwtResponse = new JwtResponse();
        jwtResponse.setToken(token);
        // ***
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticateTokenConfiguration(user, user, null, token));
        return jwtResponse;
    }

    /** Whoever has this email and password */
    public User findByLogin(String email, String password) {
        User found = findOneByEmail(email);
        if (!hasPassword(found, password)) {
            throw notAllowed("Password didn't match");
        }
        return found;
    }

    /**
     * Adds somebody who proved that the email is theirs. An admin fills in the room. When the admin already invited that
     * email, they are that resident, with the invoices. Without an email or password they log in with LINE or Google
     */
    @Transactional
    public User addConfirmed(String fullname, String email, String encodedPassword) {
        User user = null;
        if (email != null) {
            emailChangeDTO.checkIsFree(email);
            user = emailChangeDTO.findInvited(email);
        }
        if (user != null) {
            user.setEmail(email);
            user.setPassword(encodedPassword);
            update(user);
            emailChangeDTO.remove(user.getId());
            return user;
        }
        user = new User();
        user.setFullname(checkIsName(fullname));
        user.setEmail(email);
        user.setPassword(encodedPassword);
        return findOneByPk(insert(user));
    }

    static String checkIsName(String text) {
        String name = text == null ? "" : text.trim();
        if (name.isEmpty() || name.length() > 100) {
            throw notAllowed("Enter your full name, up to 100 characters");
        }
        return name;
    }

    /** Newest first, with the emails that still have to be confirmed, and LINE and Google */
    @Override
    public List<User> findAll() {
        List<User> users = jdbcSelectExecute.selectAll(User.class);
        users.sort(Comparator.comparing(User::getId).reversed());
        Map<Long, EmailChange> changes = emailChangeDTO.findAll().stream().collect(Collectors.toMap(EmailChange::getUid, change -> change));
        Map<Long, List<String>> socials = socialAccountDTO.findAllProviders();
        for (User user : users) {
            user.setSocials(socials.get(user.getId()));
            EmailChange change = changes.get(user.getId());
            // An invitation that is too old stays visible, because somebody has to send a new one
            if (EmailChangeDTO.isWaiting(user, change) || EmailChangeDTO.isInvitation(user) && EmailChangeDTO.isOpen(change)) {
                user.setPendingEmail(change.getEmail());
                user.setLinkWorksUntil(EmailChangeDTO.worksUntil(user, change).atZone(ZoneId.systemDefault()).toInstant());
            }
        }
        return users;
    }

    @Override
    public <U> List<U> findAllOnlyColumn(String columnName) {
        return List.of();
    }

    @Override
    public <U> User findOneIncludeRelation(U pk) {
        return null;
    }

    @Override
    public <U> User findOneByPk(U pk) {
        return jdbcSelectExecute.selectOne(User.class, "id", pk);
    }

    /** With an email they get an invitation there. They have a login once they chose a password with it */
    @Override
    @Transactional
    public Integer saveModel(User model) {
        cleanUp(model);
        roomDTO.checkRoomOf(model);
        checkHasNoPassword(model);
        String email = model.getEmail();
        model.setEmail(null);
        model.setId(insert(model));
        if (email != null) {
            sendLink(model, email);
        }
        return 1;
    }

    /**
     * Without a password the current one stays, and taking away the email ends the login. Another email only counts once its
     * owner confirmed it. An administrator is only changed by themselves, through AccountDTO
     */
    @Override
    @Transactional
    public Integer editModelByPk(User model) {
        if (jdbcSelectExecute.selectCount(User.class, "id", model.getId()) == 0) {
            return 0;
        }
        User current = findOneByPk(model.getId());
        if (isAdmin(current)) {
            throw notAllowed("An administrator can not be changed here. They change their own details in the account settings");
        }
        cleanUp(model);
        roomDTO.checkRoomOf(model);
        String email = model.getEmail();
        if (EmailChangeDTO.isInvitation(current)) {
            checkHasNoPassword(model);
        } else if (email != null) {
            model.setPassword(model.getPassword() == null ? current.getPassword() : encodeNew(model.getPassword()));
        } else {
            model.setPassword(null);
        }
        model.setEmail(email == null ? null : current.getEmail());
        Integer updated = update(model);
        if (email == null) {
            emailChangeDTO.remove(model.getId());
            if (current.getEmail() != null) {
                socialAccountDTO.removeAll(model.getId());
            }
        } else if (!email.equalsIgnoreCase(current.getEmail()) && !isSentTo(email, current)) {
            sendLink(model, email);
        }
        return updated;
    }

    /** Sends a new link to the email that still has to be confirmed. The older link stops working */
    @Transactional
    public void resendLink(Long id) {
        EmailChange change = emailChangeDTO.findOf(id);
        if (!EmailChangeDTO.isOpen(change)) {
            throw notAllowed("There is no email to confirm. Reload the page to see the current list");
        }
        User user = findOneByPk(id);
        if (isAdmin(user)) {
            throw notAllowed("An administrator does this in their own account settings");
        }
        emailChangeDTO.checkWaitedSince(change);
        sendLink(user, change.getEmail());
    }

    private void sendLink(User user, String email) {
        for (EmailChange other : jdbcSelectExecute.selectAllWhere(EmailChange.class, "email", email)) {
            if (other.getUid().equals(user.getId())) {
                continue;
            }
            User invited = findOneByPk(other.getUid());
            // Only invitations count. Otherwise anybody could keep an email from being used, by asking to change to it
            if (EmailChangeDTO.isInvitation(invited) && EmailChangeDTO.isWaiting(invited, other)) {
                throw notAllowed(email + " was already invited, as " + invited.getFullname());
            }
        }
        emailChangeDTO.send(user, email, true);
    }

    /** Then saving the form again sends nothing */
    private boolean isSentTo(String email, User user) {
        EmailChange change = emailChangeDTO.findOf(user.getId());
        return EmailChangeDTO.isOpen(change) && email.equalsIgnoreCase(change.getEmail())
                && (EmailChangeDTO.isInvitation(user) || EmailChangeDTO.isWaiting(user, change));
    }

    private static void checkHasNoPassword(User user) {
        if (user.getPassword() != null) {
            throw notAllowed("They choose their own password, with the link in the email");
        }
    }

    private Long insert(User user) {
        try {
            return jdbcUpdateExecute.insertOneForId(User.class, user);
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    /** Removes the invoices of the user too */
    @Override
    @Transactional
    public <U> Integer removeModelByPk(U pk) {
        if (jdbcSelectExecute.selectCount(User.class, "id", pk) == 0) {
            return 0;
        }
        if (isAdmin(findOneByPk(pk))) {
            throw notAllowed("An administrator can not be deleted");
        }
        jdbcSelectExecute.selectAllOnlyColumn(InvoiceDetail.class, Long.class, "iv_id", "uid", pk)
                .forEach(ivId -> jdbcUpdateExecute.deleteOne(Invoice.class, "iv_id", ivId));
        jdbcUpdateExecute.deleteOne(InvoiceDetail.class, "uid", pk);
        return jdbcUpdateExecute.deleteOne(User.class, "id", pk);
    }

    /** null when there is nobody. Only for an email that was proved, because an invited resident has their invoices */
    public User findOneByEmailOrInvitation(String email) {
        List<User> users = jdbcSelectExecute.selectAllWhere(User.class, "email", email);
        return users.isEmpty() ? emailChangeDTO.findInvited(email) : users.get(0);
    }

    private User findOneByEmail(String email) {
        if (jdbcSelectExecute.selectCount(User.class, "email", email) == 0) {
            throw notAllowed("Email don't exist");
        }
        return jdbcSelectExecute.selectOne(User.class, "email", email);
    }

    /** Somebody without a password has no login yet */
    public boolean hasPassword(User user, String password) {
        return password != null && user.getPassword() != null && passwordEncoder.matches(password, user.getPassword());
    }

    /** Saves every field as it is. The password has to be encoded already */
    public Integer update(User user) {
        cleanUp(user);
        try {
            return jdbcUpdateExecute.updateOne(User.class, user, "id");
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    public String encodeNew(String password) {
        if (password.length() < 8) {
            throw notAllowed("The password needs at least 8 characters");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) { // bcrypt takes no more. A Thai letter counts as 3
            throw notAllowed("The password is too long. Use up to 72 characters, or 24 in Thai");
        }
        return passwordEncoder.encode(password);
    }

    // Email and phone are unique, and only null may occur more than once
    private static void cleanUp(User user) {
        user.setEmail(blankToNull(user.getEmail()));
        user.setPassword(blankToNull(user.getPassword()));
        user.setPhone(blankToNull(user.getPhone()));
        user.setGender(blankToNull(user.getGender()));
        user.setRoomNumber(blankToNull(user.getRoomNumber()));
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }

    private static boolean isAdmin(User user) {
        return "admin".equals(user.getAuthorities());
    }

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

}
