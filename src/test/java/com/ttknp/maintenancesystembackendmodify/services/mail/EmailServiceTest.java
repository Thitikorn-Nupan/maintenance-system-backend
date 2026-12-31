package com.ttknp.maintenancesystembackendmodify.services.mail;

import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EmailServiceTest {

    private static final Map<String, String> VALUES = Map.of("name", "<b>Somsri</b>", "email", "new@example.com", "link", "http://localhost/confirm-email?token=t", "code", "012345");

    @Test
    void fillsBothVersionsOfTheEmail() throws Exception {
        for (String template : new String[]{"confirm-email", "invitation", "sign-up", "code"}) {
            String html = EmailService.fill(template + ".html", VALUES, true);
            String text = EmailService.fill(template + ".txt", VALUES, false);
            assertFalse(html.contains("{{") || text.contains("{{"));
            String found = template.equals("code") ? "012345" : "http://localhost/confirm-email?token=t";
            assertTrue(html.contains(found) && text.contains(found));
            assertTrue(html.contains("&lt;b&gt;Somsri"), "a name is text, never part of the page");
        }
    }

    @Test
    void saysSoWhenEmailIsNotSetUp() {
        EmailService service = new EmailService("", 587, "", "", false, "", "", "http://localhost");
        assertThrows(ContentNotAllowed.class, () -> service.sendEmailConfirmation("new@example.com", "Somsri", "t"));
    }

}
