package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.links.SecretToken;
import com.ttknp.maintenancesystembackendmodify.services.mail.EmailCodeService;
import com.ttknp.maintenancesystembackendmodify.services.social.SocialIdentity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Logging in with LINE or Google. The first time we do not know whose account it is, so then the browser gets a ticket.
 * Nobody gets an account without a confirmed email: LINE or Google may already have it, and otherwise we send a code
 * there. When that email already has an account, LINE or Google is connected to it, because the mailbox proves it is theirs
 */
@Service
public class SocialLoginDTO {

    private static final Duration TICKET_WORKS_FOR = Duration.ofMinutes(30);
    private static final int MAX_TICKETS = 1000;

    /** Either the token of the session, or a ticket with what we know about somebody new */
    public record Result(String token, String ticket, String provider, String fullname, String email,
                         String suggestedEmail, String picture) {
        @Override
        public String toString() {
            return "Result";
        }
    }

    /** The name and code are null until the code was sent */
    private record Ticket(SocialIdentity identity, Instant until, String fullname, EmailCodeService.Code code) {
    }

    private final SocialAccountDTO socialAccountDTO;
    private final UserDTO userDTO;
    private final EmailCodeService emailCodeService;
    private final TransactionTemplate transaction;
    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();

    public SocialLoginDTO(SocialAccountDTO socialAccountDTO, UserDTO userDTO, EmailCodeService emailCodeService, TransactionTemplate transaction) {
        this.socialAccountDTO = socialAccountDTO;
        this.userDTO = userDTO;
        this.emailCodeService = emailCodeService;
        this.transaction = transaction;
    }

    public Result login(SocialIdentity identity) {
        Long uid = socialAccountDTO.findUid(identity.provider(), identity.subject());
        if (uid != null) {
            return session(userDTO.findOneByPk(uid));
        }
        User user = identity.email() == null ? null : userDTO.findOneByEmailOrInvitation(identity.email());
        String email = identity.email();
        String suggestedEmail = identity.suggestedEmail();
        if (user != null) {
            if (identity.provider().equals("line") && "admin".equals(user.getAuthorities())) {
                suggestedEmail = email; // too much to lose, so an admin also needs the code from the mailbox
            } else if (!socialAccountDTO.findProvidersOf(user.getId()).contains(identity.provider())) {
                return session(transaction.execute(status -> connectOrAdd(identity, null, identity.email())));
            }
            email = null; // that account already has another one, or needs the code first
        }
        tickets.values().removeIf(ticket -> ticket.until().isBefore(Instant.now()));
        if (tickets.size() >= MAX_TICKETS) {
            throw notAllowed("Many people are signing up right now. Try again in a few minutes");
        }
        String key = SecretToken.create();
        SocialIdentity newcomer = new SocialIdentity(identity.provider(), identity.subject(), identity.fullname(), email, suggestedEmail, identity.picture());
        tickets.put(key, new Ticket(newcomer, Instant.now().plus(TICKET_WORKS_FOR), null, null));
        return new Result(null, key, newcomer.provider(), newcomer.fullname(), email, newcomer.suggestedEmail(), newcomer.picture());
    }

    /** For an email that LINE or Google already proved */
    public Result signUp(String key, String fullname) {
        String name = UserDTO.checkIsName(fullname);
        return use(key, ticket -> {
            if (ticket.identity().email() == null) {
                throw notAllowed("Confirm your email first");
            }
            return connectOrAdd(ticket.identity(), name, ticket.identity().email());
        });
    }

    /** Sends a code to the email that somebody entered */
    public void sendCode(String key, String fullname, String newEmail) {
        String name = UserDTO.checkIsName(fullname);
        String email = EmailChangeDTO.checkIsEmail(newEmail);
        Ticket ticket = take(key);
        try {
            ticket = new Ticket(ticket.identity(), Instant.now().plus(TICKET_WORKS_FOR), name, emailCodeService.send(email, name));
        } finally {
            tickets.put(key, ticket);
        }
    }

    public Result confirmCode(String key, String answer) {
        return use(key, ticket -> {
            emailCodeService.check(ticket.code(), answer);
            return connectOrAdd(ticket.identity(), ticket.fullname(), ticket.code().email());
        });
    }

    /** From the account settings */
    public void connect(Long uid, SocialIdentity identity) {
        Long owner = socialAccountDTO.findUid(identity.provider(), identity.subject());
        if (uid.equals(owner)) {
            return;
        }
        if (owner != null) {
            throw notAllowed("Somebody else already logs in with this one");
        }
        socialAccountDTO.add(uid, identity.provider(), identity.subject());
    }

    public void disconnect(User user, String provider) {
        boolean another = user.getEmail() != null && user.getPassword() != null
                || socialAccountDTO.findProvidersOf(user.getId()).stream().anyMatch(other -> !other.equals(provider));
        if (!another) {
            throw notAllowed("This is your only way to log in. Set a password first");
        }
        socialAccountDTO.remove(user.getId(), provider);
    }

    /** Gives the user who has this proved email, the resident who was invited with it, or somebody new */
    private User connectOrAdd(SocialIdentity identity, String fullname, String email) {
        User user = userDTO.findOneByEmailOrInvitation(email);
        if (user == null || user.getEmail() == null) {
            user = userDTO.addConfirmed(user == null ? fullname : user.getFullname(), email, null); // also accepts the invitation
        }
        connect(user.getId(), identity);
        return user;
    }

    /** A ticket works once, but a mistake leaves it as it was */
    private Result use(String key, Function<Ticket, User> action) {
        Ticket ticket = take(key);
        try {
            return session(transaction.execute(status -> action.apply(ticket)));
        } catch (RuntimeException exception) {
            tickets.put(key, ticket);
            throw exception;
        }
    }

    /** Nobody else can use the ticket until it is put back */
    private Ticket take(String key) {
        Ticket ticket = key == null ? null : tickets.remove(key);
        if (ticket == null || ticket.until().isBefore(Instant.now())) {
            throw notAllowed("This took too long. Start again from the login page");
        }
        return ticket;
    }

    private Result session(User user) {
        return new Result(userDTO.startSession(user).getToken(), null, null, null, null, null, null);
    }

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

}
