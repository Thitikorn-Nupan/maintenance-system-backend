package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.select.JdbcSelectExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.update.JdbcUpdateExecute;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UserDTOTest {

    private final JdbcSelectExecute select = mock(JdbcSelectExecute.class);
    private final JdbcUpdateExecute update = mock(JdbcUpdateExecute.class);
    private final UserDTO userDTO = new UserDTO(null, null, mock(RoomDTO.class));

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

    private void stored(String authorities) {
        User user = sent();
        user.setAuthorities(authorities);
        when(select.selectCount(User.class, "id", 1L)).thenReturn(1);
        when(select.selectOne(User.class, "id", 1L)).thenReturn(user);
    }

    private static User sent() {
        User user = new User();
        user.setId(1L);
        user.setFullname("somebody");
        return user;
    }

}
