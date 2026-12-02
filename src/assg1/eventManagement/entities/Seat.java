package assg1.eventManagement.entities;

public class Seat {
    private String id;
    private String seatNumber;
    private String hallId;
    private String venueId;

    public Seat(String id, String seatNumber, String hallId, String venueId, boolean isBooked) {
        this.id = id;
        this.seatNumber = seatNumber;
        this.hallId = hallId;
        this.venueId = venueId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getHallId() {
        return hallId;
    }

    public void setHallId(String hallId) {
        this.hallId = hallId;
    }

    public String getVenueId() {
        return this.venueId;
    }

    public void setVenueId(String venueId) {
        this.venueId = venueId;
    }
}
