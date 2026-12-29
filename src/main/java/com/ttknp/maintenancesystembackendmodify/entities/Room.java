package com.ttknp.maintenancesystembackendmodify.entities;

import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.IgnoreGenerateSQL;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.List;

/** A room of the dormitory. Users point to it by its number, and the database keeps the two the same */
@Table(name = "rooms")
public class Room {

    /** Somebody who lives in the room */
    public record Resident(Long id, String fullname) {
    }

    @IgnoreGenerateSQL
    private Long rid;
    @Column(value = "room_number")
    private String roomNumber;
    @IgnoreGenerateSQL
    private List<Resident> residents;

    public Room() {
    }

    public Long getRid() {
        return rid;
    }

    public void setRid(Long rid) {
        this.rid = rid;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public List<Resident> getResidents() {
        return residents;
    }

    public void setResidents(List<Resident> residents) {
        this.residents = residents;
    }
}
