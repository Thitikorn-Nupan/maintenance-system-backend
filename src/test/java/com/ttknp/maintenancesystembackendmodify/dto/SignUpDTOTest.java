package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.SignUp;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.select.JdbcSelectExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.update.JdbcUpdateExecute;
import com.ttknp.maintenancesystembackendmodify.services.mail.EmailService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SignUpDTOTest {

    private final UserDTO userDTO = mock(UserDTO.class);
    private final EmailService emailService = mock(EmailService.class);
    private final JdbcSelectExecute select = mock(JdbcSelectExecute.class);
    private final JdbcUpdateExecute update = mock(JdbcUpdateExecute.class);
    private final SignUpDTO signUpDTO = new SignUpDTO(userDTO, new EmailChangeDTO(emailService, select, update), emailService, select, update);

    @Test
    void sendsALinkAndAddsNobodyYet() {
        signUpDTO.signUp(" Somsri ", " new@example.com ");
        verify(emailService).sendSignUp(eq("new@example.com"), eq("Somsri"), anyString());
        verifyNoInteractions(userDTO);
    }

    @Test
    void doesNotFloodAMailbox() {
        stored(signUp("new@example.com", 0, 1));
        assertThrows(ContentNotAllowed.class, () -> signUpDTO.signUp("Somsri", "NEW@example.com"));
        stored(signUp("new@example.com", 120, 5));
        assertThrows(ContentNotAllowed.class, () -> signUpDTO.signUp("Somsri", "new@example.com"));
        when(select.selectAll(SignUp.class)).thenReturn(IntStream.range(0, 30).mapToObj(i -> signUp(i + "@example.com", 5, 1)).toList());
        assertThrows(ContentNotAllowed.class, () -> signUpDTO.signUp("Somsri", "new@example.com"));
        verifyNoInteractions(emailService);

        stored(signUp("new@example.com", 3 * 24 * 60 + 1, 5)); // forgotten by now
        signUpDTO.signUp("Somsri", "new@example.com");
        verify(emailService).sendSignUp(any(), any(), any());
    }

    @Test
    void aLinkWorksOnce() {
        SignUp signUp = signUp("new@example.com", 5, 1);
        when(select.selectAllWhere(eq(SignUp.class), eq("token_hash"), any())).thenReturn(List.of(signUp));
        when(update.deleteOne(eq(SignUp.class), eq("token_hash"), any())).thenReturn(1, 0);
        assertSame(signUp, signUpDTO.findByToken("t"));
        assertTrue(signUpDTO.complete(signUp, "encoded"));
        assertFalse(signUpDTO.complete(signUp, "encoded"));
        verify(userDTO, times(1)).addConfirmed("Somsri", "new@example.com", "encoded");
        signUp.setSentAt(LocalDateTime.now().minusDays(3).minusMinutes(1));
        assertNull(signUpDTO.findByToken("t"));
    }

    private void stored(SignUp signUp) {
        when(select.selectAll(SignUp.class)).thenReturn(List.of(signUp));
    }

    private static SignUp signUp(String email, int minutesAgo, int sentCount) {
        return new SignUp(email, "Somsri", "hash", LocalDateTime.now().minusMinutes(minutesAgo), sentCount);
    }

}
