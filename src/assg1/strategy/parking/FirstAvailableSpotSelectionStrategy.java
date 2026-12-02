package assg1.strategy.parking;

import assg1.entities.common.ParkingLot;
import assg1.entities.parking.ParkingSpot;
import assg1.enums.parking.VEHICLE_TYPE;

public class FirstAvailableSpotSelectionStrategy implements ISpotSelectionStrategy{

    @Override
    public ParkingSpot findSpot(ParkingLot parkingLot, VEHICLE_TYPE vehicleType) {
        for (ParkingSpot spot : parkingLot.getParkingSpots()) {
            if (spot != null && !spot.isOccupied() && spot.getType() == vehicleType) {
                return spot;
            }
        }
        return null;
    }
}
