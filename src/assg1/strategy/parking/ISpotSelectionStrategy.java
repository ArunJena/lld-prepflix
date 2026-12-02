package assg1.strategy.parking;

import assg1.entities.common.ParkingLot;
import assg1.entities.parking.ParkingSpot;
import assg1.enums.parking.VEHICLE_TYPE;

public interface ISpotSelectionStrategy {
    ParkingSpot findSpot(ParkingLot parkingLot, VEHICLE_TYPE vehicleType);
}
