package assg1.entities.common;

import assg1.config.parking.Config;
import assg1.entities.parking.ParkingSpot;
import assg1.enums.parking.VEHICLE_TYPE;

public class ParkingLot {
    private ParkingSpot[] parkingSpots;
    private String venueId;

    public ParkingLot() {
        parkingSpots = new ParkingSpot[Config.TWO_WHEELER_SPOTS + Config.FOUR_WHEELER_SPOTS];
        for(int i=0; i<Config.TWO_WHEELER_SPOTS; i++){
            parkingSpots[i] = new ParkingSpot(VEHICLE_TYPE.TWO_WHEELER, Integer.toString(i), false );
        }
        for(int i=Config.TWO_WHEELER_SPOTS; i<parkingSpots.length; i++){
            parkingSpots[i] = new ParkingSpot(VEHICLE_TYPE.FOUR_WHEELER, Integer.toString(i), false );
        }
    }

    public ParkingLot(ParkingSpot... parkingSpots) {
        this.parkingSpots = parkingSpots.clone();
    }

    public ParkingSpot[] getParkingSpots() {
        return parkingSpots;
    }

    public void setParkingSpots(ParkingSpot[] parkingSpots) {
        this.parkingSpots = parkingSpots;
    }
}
