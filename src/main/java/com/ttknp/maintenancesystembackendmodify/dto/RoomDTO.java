package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Room;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RoomDTO extends ModelJdbcExecuteHelper<Room> {

    private static final int MAX_LENGTH = 10;

    /** Every room with who lives there, newest first */
    @Override
    public List<Room> findAll() {
        String sql = "select r.rid, r.room_number, u.id, u.fullname from rooms r \n" +
                "left join users u \n" +
                "on u.room_number = r.room_number \n" +
                "order by r.rid desc, u.fullname";
        return jdbcSelectExecute.selectDynamicRelation(sql, (ResultSetExtractor<List<Room>>) rs -> {
            Map<Long, Room> rooms = new LinkedHashMap<>();
            while (rs.next()) {
                Room room = rooms.get(rs.getLong("rid"));
                if (room == null) {
                    room = new Room();
                    room.setRid(rs.getLong("rid"));
                    room.setRoomNumber(rs.getString("room_number"));
                    room.setResidents(new ArrayList<>());
                    rooms.put(room.getRid(), room);
                }
                if (rs.getObject("id") != null) {
                    room.getResidents().add(new Room.Resident(rs.getLong("id"), rs.getString("fullname")));
                }
            }
            return new ArrayList<>(rooms.values());
        });
    }

    @Override
    public <U> List<U> findAllOnlyColumn(String columnName) {
        return List.of();
    }

    @Override
    public <U> Room findOneIncludeRelation(U pk) {
        return null;
    }

    @Override
    public <U> Room findOneByPk(U pk) {
        return jdbcSelectExecute.selectOne(Room.class, "rid", pk);
    }

    @Override
    public Integer saveModel(Room model) {
        cleanUp(model);
        try {
            return jdbcUpdateExecute.insertOne(Room.class, model);
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    /** The users who live there get the new number too, by the foreign key */
    @Override
    public Integer editModelByPk(Room model) {
        cleanUp(model);
        try {
            return jdbcUpdateExecute.updateOne(Room.class, model, "rid");
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    /** Only an empty room. The database refuses the others, also when somebody moves in at this very moment */
    @Override
    public <U> Integer removeModelByPk(U pk) {
        try {
            return jdbcUpdateExecute.deleteOne(Room.class, "rid", pk);
        } catch (DataIntegrityViolationException exception) {
            throw notAllowed("Somebody still lives in this room. Move them to another room first");
        }
    }

    /** Gives a user a room that exists, with its number written the way the room has it. No room is fine too */
    void checkRoomOf(User user) {
        if (user.getRoomNumber() == null) {
            return;
        }
        List<Room> found = jdbcSelectExecute.selectAllWhere(Room.class, "room_number", user.getRoomNumber());
        if (found.isEmpty()) {
            throw notAllowed("Room " + user.getRoomNumber() + " does not exist. Choose another room");
        }
        user.setRoomNumber(found.get(0).getRoomNumber());
    }

    private static void cleanUp(Room room) {
        String number = room.getRoomNumber() == null ? "" : room.getRoomNumber().replaceAll("\\s", "");
        if (number.isEmpty()) {
            throw notAllowed("The room number is required");
        }
        if (number.length() > MAX_LENGTH) {
            throw notAllowed("A room number has up to " + MAX_LENGTH + " characters");
        }
        room.setRoomNumber(number);
    }

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

}
