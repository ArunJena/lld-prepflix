package assg1.common.entities;

import assg1.eventManagement.entities.Hall;

import java.util.List;

public class Venue {
    private String id;
    private List<Hall> halls;
    private ParkingLot parkingLot;

    public Venue(String id, List<Hall> halls) {
        this.id = id;
        this.halls = halls;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<Hall> getHalls() {
        return halls;
    }

    public void setHalls(List<Hall> halls) {
        this.halls = halls;
    }

    public void setParkingLot(ParkingLot parkingLot){
        this.parkingLot = parkingLot;
    }
}
