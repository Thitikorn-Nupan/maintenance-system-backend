package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.EmailChange;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.select.JdbcSelectExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.update.JdbcUpdateExecute;
import com.ttknp.maintenancesystembackendmodify.services.mail.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AccountDTOTest {

    private final UserDTO userDTO = mock(UserDTO.class);
    private final EmailService emailService = mock(EmailService.class);
    private final JdbcSelectExecute select = mock(JdbcSelectExecute.class);
    private final JdbcUpdateExecute update = mock(JdbcUpdateExecute.class);
    private final AccountDTO accountDTO = new AccountDTO(userDTO, new EmailChangeDTO(emailService, select, update),
            mock(SignUpDTO.class), new SocialAccountDTO(select, update), select, update);
    private final User user = new User();

    @BeforeEach
    void somebodyWithALogin() {
        user.setId(5L);
        user.setEmail("old@example.com");
        user.setPassword("encoded");
        when(select.selectAllWhere(User.class, "id", 5L)).thenReturn(List.of(user));
        when(userDTO.hasPassword(user, "right")).thenReturn(true);
    }

    @Test
    void theEmailOnlyChangesWithTheLink() throws Exception {
        accountDTO.requestEmailChange(5L, "new@example.com", "right");
        assertEquals("old@example.com", user.getEmail());

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<EmailChange> change = ArgumentCaptor.forClass(EmailChange.class);
        verify(emailService).sendEmailConfirmation(eq("new@example.com"), any(), token.capture());
        verify(update).insertOne(eq(EmailChange.class), change.capture());
        assertNotEquals(token.getValue(), change.getValue().getTokenHash());

        when(select.selectAllWhere(EmailChange.class, "token_hash", change.getValue().getTokenHash())).thenReturn(List.of(change.getValue()));
        assertThrows(ContentNotAllowed.class, () -> accountDTO.confirmEmailChange("something else"));
        assertEquals("new@example.com", accountDTO.confirmEmailChange(token.getValue()));
        assertEquals("new@example.com", user.getEmail());
        verify(userDTO).update(user);
        verify(update).updateOne(EmailChange.class, change.getValue(), "uid");
        assertThrows(ContentNotAllowed.class, () -> accountDTO.confirmEmailChange(token.getValue())); // works once
    }

    @Test
    void anEmailStaysForThreeDays() {
        EmailChange change = new EmailChange(5L, "old@example.com", "", LocalDateTime.now().minusDays(3));
        when(select.selectAllWhere(EmailChange.class, "uid", 5L)).thenReturn(List.of(change));

        change.setConfirmedAt(LocalDateTime.now().minusDays(3).plusMinutes(1));
        assertNotNull(accountDTO.find(5L).emailLockedUntil());
        assertNull(accountDTO.find(5L).pendingEmail());
        assertThrows(ContentNotAllowed.class, () -> accountDTO.requestEmailChange(5L, "new@example.com", "right"));
        assertThrows(ContentNotAllowed.class, () -> accountDTO.resendEmailChange(5L));
        accountDTO.cancelEmailChange(5L);
        verify(update, never()).deleteOne(any(), any(), any()); // otherwise cancelling would end the wait

        change.setConfirmedAt(LocalDateTime.now().minusDays(3).minusMinutes(1));
        assertNull(accountDTO.find(5L).emailLockedUntil());
        accountDTO.requestEmailChange(5L, "new@example.com", "right");
        verify(emailService).sendEmailConfirmation(eq("new@example.com"), any(), anyString());
    }

    @Test
    void aPhoneNumberHasTenDigits() {
        User details = new User();
        details.setFullname("Somebody");
        for (String wrong : List.of("081234567", "08123456789", "8123456789", "081-234-5678", "08123x5678")) {
            details.setPhone(wrong);
            assertThrows(ContentNotAllowed.class, () -> accountDTO.editDetails(5L, details), wrong);
        }
        details.setPhone("0812345678");
        accountDTO.editDetails(5L, details);
        assertEquals("0812345678", user.getPhone());
        details.setPhone(null);
        accountDTO.editDetails(5L, details);
        assertNull(user.getPhone());
    }

    @Test
    void anInvitationIsForSomebodyWithoutALogin() throws Exception {
        user.setEmail(null);
        EmailChange change = new EmailChange(5L, "new@example.com", "", LocalDateTime.now().minusDays(3).plusMinutes(1));
        when(select.selectAllWhere(eq(EmailChange.class), eq("token_hash"), any())).thenReturn(List.of(change));
        when(userDTO.encodeNew("Good-pass-1")).thenReturn("encoded");
        when(update.deleteOne(EmailChange.class, "uid", 5L)).thenReturn(1, 0);

        assertThrows(ContentNotAllowed.class, () -> accountDTO.confirmEmailChange("t")); // that would be a login without a password
        assertEquals("new@example.com", accountDTO.findInvitation("t").email());
        assertNull(user.getEmail());
        assertEquals("new@example.com", accountDTO.acceptInvitation("t", "Good-pass-1"));
        assertEquals("new@example.com", user.getEmail());
        assertEquals("encoded", user.getPassword());
        assertThrows(ContentNotAllowed.class, () -> accountDTO.acceptInvitation("t", "Other-pass-1")); // has a login now

        user.setEmail(null);
        assertThrows(ContentNotAllowed.class, () -> accountDTO.acceptInvitation("t", "Good-pass-1")); // somebody was faster
        change.setSentAt(LocalDateTime.now().minusDays(3).minusMinutes(1));
        assertThrows(ContentNotAllowed.class, () -> accountDTO.findInvitation("t"));
    }

    @Test
    void somebodyWithoutAPasswordIsNotAskedForIt() {
        user.setPassword(null);
        accountDTO.changePassword(5L, null, "Good-pass-1");
        verify(userDTO).encodeNew("Good-pass-1");

        user.setPassword(null);
        user.setEmail(null);
        assertThrows(ContentNotAllowed.class, () -> accountDTO.changePassword(5L, null, "Good-pass-1")); // nothing to log in with
        accountDTO.requestEmailChange(5L, "new@example.com", null);
        verify(emailService).sendSignUp(eq("new@example.com"), any(), anyString());
    }

    @Test
    void anOldLinkDoesNothing() {
        when(select.selectAllWhere(eq(EmailChange.class), eq("token_hash"), any()))
                .thenReturn(List.of(new EmailChange(5L, "new@example.com", "", LocalDateTime.now().minusMinutes(61))));
        assertThrows(ContentNotAllowed.class, () -> accountDTO.confirmEmailChange("t"));
        verify(userDTO, never()).update(any());
    }

    @Test
    void sendsNothingWithoutGoodReason() {
        when(select.selectCount(User.class, "email", "taken@example.com")).thenReturn(1);
        assertThrows(ContentNotAllowed.class, () -> accountDTO.requestEmailChange(5L, "new@example.com", "wrong"));
        assertThrows(ContentNotAllowed.class, () -> accountDTO.requestEmailChange(5L, "taken@example.com", "right"));
        assertThrows(ContentNotAllowed.class, () -> accountDTO.requestEmailChange(5L, "OLD@example.com", "right"));
        assertThrows(ContentNotAllowed.class, () -> accountDTO.requestEmailChange(5L, "a@b.com, c@d.com", "right"));
        when(select.selectAllWhere(EmailChange.class, "uid", 5L))
                .thenReturn(List.of(new EmailChange(5L, "new@example.com", "", LocalDateTime.now().minusSeconds(30))));
        assertThrows(ContentNotAllowed.class, () -> accountDTO.resendEmailChange(5L));
        verify(emailService, never()).sendEmailConfirmation(anyString(), any(), anyString());
    }

    @Test
    void aPhotoIsASmallJpeg() throws Exception {
        assertTrue(AccountDTO.isSmallJpeg(picture("jpg", 512)));
        assertFalse(AccountDTO.isSmallJpeg(picture("jpg", 1025)));
        assertFalse(AccountDTO.isSmallJpeg(picture("png", 512)));
        assertFalse(AccountDTO.isSmallJpeg("<script>".getBytes()));
        assertFalse(AccountDTO.isSmallJpeg(new byte[0]));
    }

    private static byte[] picture(String format, int size) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB), format, output);
        return output.toByteArray();
    }

}
