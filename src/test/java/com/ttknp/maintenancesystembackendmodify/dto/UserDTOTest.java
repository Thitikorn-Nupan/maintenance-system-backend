package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.EmailChange;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.select.JdbcSelectExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.update.JdbcUpdateExecute;
import com.ttknp.maintenancesystembackendmodify.services.mail.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UserDTOTest {

    private final JdbcSelectExecute select = mock(JdbcSelectExecute.class);
    private final JdbcUpdateExecute update = mock(JdbcUpdateExecute.class);
    private final EmailService emailService = mock(EmailService.class);
    private final UserDTO userDTO = new UserDTO(null, null, mock(RoomDTO.class), new EmailChangeDTO(emailService, select, update),
            new SocialAccountDTO(select, update));

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(userDTO, "jdbcSelectExecute", select);
        ReflectionTestUtils.setField(userDTO, "jdbcUpdateExecute", update);
    }

    @Test
    void anAdministratorIsNeitherChangedNorDeleted() {
        stored("admin");
        User sent = sent();
        sent.setAuthorities("user"); // what the request says about the role does not count
        assertThrows(ContentNotAllowed.class, () -> userDTO.editModelByPk(sent));
        assertThrows(ContentNotAllowed.class, () -> userDTO.removeModelByPk(1L));
        verifyNoInteractions(update);
    }

    @Test
    void aResidentIsChanged() throws Exception {
        stored("user");
        when(update.updateOne(any(), any(), any())).thenReturn(1);
        assertEquals(1, userDTO.editModelByPk(sent()));
    }

    @Test
    void aNewUserIsInvited() throws Exception {
        when(update.insertOneForId(eq(User.class), any())).thenReturn(1L);
        User user = sent();
        user.setPassword("Good-pass-1");
        assertThrows(ContentNotAllowed.class, () -> userDTO.saveModel(user)); // the admin does not choose it
        user.setPassword(null);
        user.setEmail("new@example.com");
        userDTO.saveModel(user);
        assertNull(user.getEmail()); // not theirs yet
        verify(emailService).sendInvitation(eq("new@example.com"), eq("somebody"), anyString());
    }

    @Test
    void anotherEmailHasToBeConfirmed() throws Exception {
        stored("user").setEmail("old@example.com");
        User user = sent();
        user.setEmail("OLD@example.com");
        userDTO.editModelByPk(user);
        verifyNoInteractions(emailService);

        user.setEmail("new@example.com");
        userDTO.editModelByPk(user);
        assertEquals("old@example.com", user.getEmail());
        verify(emailService).sendEmailConfirmation(eq("new@example.com"), eq("somebody"), anyString());
    }

    @Test
    void savingAnInvitedUserAgainSendsNothing() {
        stored("user");
        when(select.selectAllWhere(EmailChange.class, "uid", 1L))
                .thenReturn(List.of(new EmailChange(1L, "new@example.com", "", LocalDateTime.now().minusDays(9))));
        User user = sent();
        user.setEmail("new@example.com");
        userDTO.editModelByPk(user);
        verifyNoInteractions(emailService);
        userDTO.resendLink(1L);
        verify(emailService).sendInvitation(eq("new@example.com"), any(), anyString());
    }

    private User stored(String authorities) {
        User user = sent();
        user.setAuthorities(authorities);
        when(select.selectCount(User.class, "id", 1L)).thenReturn(1);
        when(select.selectOne(User.class, "id", 1L)).thenReturn(user);
        return user;
    }

    private static User sent() {
        User user = new User();
        user.setId(1L);
        user.setFullname("somebody");
        return user;
    }

}
