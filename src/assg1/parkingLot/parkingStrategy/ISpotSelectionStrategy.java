package assg1.parkingLot.parkingStrategy;

import assg1.parkingLot.entities.ParkingLot;
import assg1.parkingLot.entities.ParkingSpot;
import assg1.parkingLot.VEHICLE_TYPE;

public interface ISpotSelectionStrategy {
    ParkingSpot findSpot(ParkingLot parkingLot, VEHICLE_TYPE vehicleType);
}
