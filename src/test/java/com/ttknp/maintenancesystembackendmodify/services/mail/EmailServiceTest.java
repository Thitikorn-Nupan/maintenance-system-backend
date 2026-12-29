package com.ttknp.maintenancesystembackendmodify.services.mail;

import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EmailServiceTest {

    private static final Map<String, String> VALUES = Map.of("name", "<b>Somsri</b>", "email", "new@example.com", "link", "http://localhost/confirm-email?token=t");

    @Test
    void fillsBothVersionsOfTheEmail() throws Exception {
        String html = EmailService.fill("confirm-email.html", VALUES, true);
        String text = EmailService.fill("confirm-email.txt", VALUES, false);
        assertFalse(html.contains("{{") || text.contains("{{"));
        assertTrue(html.contains("href=\"http://localhost/confirm-email?token=t\""));
        assertTrue(text.contains("http://localhost/confirm-email?token=t"));
        assertTrue(html.contains("&lt;b&gt;Somsri"), "a name is text, never part of the page");
    }

    @Test
    void saysSoWhenEmailIsNotSetUp() {
        EmailService service = new EmailService("", 587, "", "", false, "", "", "http://localhost");
        assertThrows(ContentNotAllowed.class, () -> service.sendEmailConfirmation("new@example.com", "Somsri", "t"));
    }

}
