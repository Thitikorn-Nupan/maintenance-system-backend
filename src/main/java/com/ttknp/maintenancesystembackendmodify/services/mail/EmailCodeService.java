package com.ttknp.maintenancesystembackendmodify.services.mail;

import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Codes of 6 digits that prove an email while somebody waits on the page. A code is short, so there are limits on how
 * many somebody can try. All of it is in memory: after a restart they start again
 */
@Service
public class EmailCodeService {

    private static final Duration CODE_WORKS_FOR = Duration.ofMinutes(10);
    private static final Duration WAIT_BETWEEN_EMAILS = Duration.ofMinutes(1);
    private static final int MAX_WRONG_CODES = 5;
    private static final int MAX_EMAILS_TO_ONE_IN_A_DAY = 8;
    private static final int MAX_EMAILS_IN_AN_HOUR = 30;

    /** A code that was sent. It counts the wrong answers */
    public static final class Code {
        private final String email;
        private final String digits;
        private final Instant until;
        private int wrongAnswers;

        private Code(String email, String digits, Instant until) {
            this.email = email;
            this.digits = digits;
            this.until = until;
        }

        public String email() {
            return email;
        }
    }

    private record Sent(String email, Instant at) {
    }

    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();
    private final List<Sent> sentToday = new ArrayList<>();

    public EmailCodeService(EmailService emailService) {
        this.emailService = emailService;
    }

    public Code send(String email, String fullname) {
        Sent sent = new Sent(email.toLowerCase(Locale.ROOT), Instant.now());
        checkLimits(sent);
        String digits = "%06d".formatted(random.nextInt(1_000_000));
        try {
            emailService.sendCode(email, fullname, digits);
        } catch (RuntimeException exception) {
            synchronized (this) {
                sentToday.remove(sent); // so that a typo can be corrected right away
            }
            throw exception;
        }
        return new Code(email, digits, Instant.now().plus(CODE_WORKS_FOR));
    }

    /** Says what is wrong with an answer that is not the code */
    public void check(Code code, String answer) {
        if (code == null) {
            throw notAllowed("Send a code to your email first");
        }
        synchronized (code) {
            if (code.until.isBefore(Instant.now())) {
                throw notAllowed("This code has expired. Send a new one");
            }
            if (code.wrongAnswers >= MAX_WRONG_CODES) {
                throw notAllowed("Too many wrong codes. Send a new one");
            }
            byte[] given = (answer == null ? "" : answer.trim()).getBytes(StandardCharsets.UTF_8);
            if (!MessageDigest.isEqual(code.digits.getBytes(StandardCharsets.UTF_8), given)) {
                code.wrongAnswers++;
                throw notAllowed("This code is not right. Look at the newest email");
            }
        }
    }

    private synchronized void checkLimits(Sent next) {
        Instant now = next.at();
        sentToday.removeIf(sent -> sent.at().isBefore(now.minus(Duration.ofDays(1))));
        List<Sent> toThisOne = sentToday.stream().filter(sent -> sent.email().equals(next.email())).toList();
        if (toThisOne.stream().anyMatch(sent -> sent.at().isAfter(now.minus(WAIT_BETWEEN_EMAILS)))) {
            throw notAllowed("An email was sent less than a minute ago. Wait a moment, then try again");
        }
        if (toThisOne.size() >= MAX_EMAILS_TO_ONE_IN_A_DAY) {
            throw notAllowed("We already sent many emails to this address today. Look in the spam folder too, or try again tomorrow");
        }
        if (sentToday.stream().filter(sent -> sent.at().isAfter(now.minus(Duration.ofHours(1)))).count() >= MAX_EMAILS_IN_AN_HOUR) {
            throw notAllowed("Many people are signing up right now. Try again in an hour");
        }
        sentToday.add(next);
    }

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

}
