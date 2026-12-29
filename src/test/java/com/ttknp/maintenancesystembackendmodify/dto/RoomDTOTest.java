package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Room;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RoomDTOTest {

    private final RoomDTO roomDTO = new RoomDTO();

    @Test
    void refusesARoomWithoutAUsableNumber() {
        for (String number : new String[]{null, "", "  \t", "12345678901"}) {
            Room room = new Room();
            room.setRoomNumber(number);
            assertThrows(ContentNotAllowed.class, () -> roomDTO.saveModel(room));
            assertThrows(ContentNotAllowed.class, () -> roomDTO.editModelByPk(room));
        }
    }

    @Test
    void spacesDoNotMakeAnotherRoom() {
        Room room = new Room();
        room.setRoomNumber(" 7 / 16 ");
        assertThrows(ContentNotAllowed.class, () -> roomDTO.saveModel(room)); // there is no database in this test
        assertEquals("7/16", room.getRoomNumber());
    }

}
