package com.ttknp.maintenancesystembackendmodify.services.mail;

import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;

/**
 * Sends the emails of the system. The texts are in resources/mail, and the server is set in application.properties:
 * smtp_host, smtp_port, smtp_username, smtp_password, smtp_from, smtp_reply_to, app_url (the address of the website)
 * and smtp_secure (true for a port that starts encrypted, usually 465; false for 587, which switches to it).
 * Without smtp_host the system works, but can not send email.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final String SENDER_NAME = "Maintenance System";

    private final JavaMailSenderImpl sender = new JavaMailSenderImpl();
    private final String from;
    private final String replyTo;
    private final String appUrl;

    public EmailService(@Value("${smtp_host:}") String host,
                        @Value("${smtp_port:587}") int port,
                        @Value("${smtp_username:}") String username,
                        @Value("${smtp_password:}") String password,
                        @Value("${smtp_secure:false}") boolean secure,
                        @Value("${smtp_from:}") String from,
                        @Value("${smtp_reply_to:}") String replyTo,
                        @Value("${app_url:http://localhost:4200}") String appUrl) {
        this.from = from.isBlank() ? username : from;
        this.replyTo = replyTo;
        this.appUrl = appUrl.replaceAll("/+$", "");
        sender.setHost(host);
        sender.setPort(port);
        sender.setDefaultEncoding(StandardCharsets.UTF_8.name());
        Properties properties = sender.getJavaMailProperties();
        if (!username.isBlank()) {
            sender.setUsername(username);
            sender.setPassword(password);
            properties.setProperty("mail.smtp.auth", "true");
            properties.setProperty("mail.smtp.starttls.required", String.valueOf(!secure)); // the password never goes out unencrypted
        }
        properties.setProperty("mail.smtp.starttls.enable", String.valueOf(!secure));
        properties.setProperty("mail.smtp.ssl.enable", String.valueOf(secure));
        for (String timeout : new String[]{"connectiontimeout", "timeout", "writetimeout"}) {
            properties.setProperty("mail.smtp." + timeout, "10000"); // somebody is waiting for the page
        }
    }

    /** Asks the owner of a new email whether it is theirs */
    public void sendEmailConfirmation(String to, String fullname, String token) {
        send(to, "ยืนยันอีเมลใหม่ของคุณ - Maintenance System", "confirm-email", Map.of(
                "name", fullname == null ? "" : fullname,
                "email", to,
                "link", appUrl + "/confirm-email?token=" + token));
    }

    /** Lets somebody who was added by the admin choose their password */
    public void sendInvitation(String to, String fullname, String token) {
        send(to, "ยืนยันอีเมลและตั้งรหัสผ่านของคุณ - Maintenance System", "invitation", Map.of(
                "name", fullname == null ? "" : fullname,
                "email", to,
                "link", appUrl + "/set-password?token=" + token));
    }

    /** Lets somebody who asked for it themselves confirm their email and choose a password */
    public void sendSignUp(String to, String fullname, String token) {
        send(to, "ยืนยันอีเมลเพื่อสมัครสมาชิก - Maintenance System", "sign-up", Map.of(
                "name", fullname == null ? "" : fullname,
                "email", to,
                "link", appUrl + "/set-password?token=" + token));
    }

    /** For somebody who is waiting on the page. The subject has the code too, because a phone shows that on its lock screen */
    public void sendCode(String to, String fullname, String code) {
        send(to, code + " คือรหัสยืนยันอีเมลของคุณ - Maintenance System", "code", Map.of(
                "name", fullname == null ? "" : fullname,
                "email", to,
                "code", code));
    }

    private void send(String to, String subject, String template, Map<String, String> values) {
        if (sender.getHost() == null || sender.getHost().isBlank()) {
            throw new ContentNotAllowed(new IllegalStateException("Sending email is not set up on the server"));
        }
        try {
            MimeMessageHelper message = new MimeMessageHelper(sender.createMimeMessage(), true, StandardCharsets.UTF_8.name());
            message.setFrom(from, SENDER_NAME);
            message.setTo(to);
            if (!replyTo.isBlank()) message.setReplyTo(replyTo);
            message.setSubject(subject);
            message.setText(fill(template + ".txt", values, false), fill(template + ".html", values, true));
            message.addInline("logo", new ClassPathResource("pdf/logo.png"));
            sender.send(message.getMimeMessage());
        } catch (Exception exception) {
            log.error("The email could not be sent", exception);
            throw new ContentNotAllowed(new RuntimeException("The email could not be sent. Check the address, or try again later", exception));
        }
    }

    /** Replaces every {{name}} in the template */
    static String fill(String template, Map<String, String> values, boolean html) throws java.io.IOException {
        String text = new ClassPathResource("mail/" + template).getContentAsString(StandardCharsets.UTF_8);
        for (Map.Entry<String, String> value : values.entrySet()) {
            text = text.replace("{{" + value.getKey() + "}}", html ? HtmlUtils.htmlEscape(value.getValue(), "UTF-8") : value.getValue());
        }
        return text;
    }

}
