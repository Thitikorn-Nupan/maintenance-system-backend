package com.ttknp.maintenancesystembackendmodify.services.mail;

import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EmailCodeServiceTest {

    private final EmailService emailService = mock(EmailService.class);
    private final EmailCodeService codes = new EmailCodeService(emailService);

    @Test
    void onlyTheCodeInTheEmailIsRight() {
        EmailCodeService.Code code = codes.send("somsri@example.com", "Somsri");
        assertDoesNotThrow(() -> codes.check(code, " " + sentDigits() + " "));
        assertThrows(ContentNotAllowed.class, () -> codes.check(code, null));
        assertThrows(ContentNotAllowed.class, () -> codes.check(null, sentDigits()));
    }

    @Test
    void fiveWrongCodesEndIt() {
        EmailCodeService.Code code = codes.send("somsri@example.com", "Somsri");
        for (int i = 0; i < 5; i++) {
            assertThrows(ContentNotAllowed.class, () -> codes.check(code, "x"));
        }
        assertThrows(ContentNotAllowed.class, () -> codes.check(code, sentDigits()));
    }

    @Test
    void doesNotFloodAMailbox() {
        codes.send("somsri@example.com", "Somsri");
        assertThrows(ContentNotAllowed.class, () -> codes.send("SOMSRI@example.com", "Somsri"));
        for (int i = 1; i < 30; i++) {
            codes.send(i + "@example.com", "Somsri");
        }
        assertThrows(ContentNotAllowed.class, () -> codes.send("another@example.com", "Somsri"));
    }

    @Test
    void anEmailThatWasNotSentDoesNotCount() {
        doThrow(new ContentNotAllowed(new RuntimeException())).doNothing().when(emailService).sendCode(any(), any(), any());
        assertThrows(ContentNotAllowed.class, () -> codes.send("somsri@example.com", "Somsri"));
        codes.send("somsri@example.com", "Somsri");
    }

    private String sentDigits() {
        ArgumentCaptor<String> digits = ArgumentCaptor.forClass(String.class);
        verify(emailService, atLeastOnce()).sendCode(any(), any(), digits.capture());
        return digits.getValue();
    }

}
