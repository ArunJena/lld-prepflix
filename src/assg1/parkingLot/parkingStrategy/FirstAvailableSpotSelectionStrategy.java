package assg1.parkingLot.parkingStrategy;

import assg1.parkingLot.entities.ParkingLot;
import assg1.parkingLot.entities.ParkingSpot;
import assg1.parkingLot.VEHICLE_TYPE;

public class FirstAvailableSpotSelectionStrategy implements ISpotSelectionStrategy{

    @Override
    public ParkingSpot findSpot(ParkingLot parkingLot, VEHICLE_TYPE vehicleType) {
        return parkingLot.getParkingSpots()[0];
    }
}
