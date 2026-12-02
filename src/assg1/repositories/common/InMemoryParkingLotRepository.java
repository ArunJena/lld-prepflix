package assg1.repositories.common;

import assg1.entities.common.ParkingLot;

import java.util.HashMap;
import java.util.Map;

public final class InMemoryParkingLotRepository {
    private static final InMemoryParkingLotRepository INSTANCE = new InMemoryParkingLotRepository();

    private final Map<String, ParkingLot> venueIdToParkingLot = new HashMap<>();

    private InMemoryParkingLotRepository() {
    }

    public static InMemoryParkingLotRepository getInstance() {
        return INSTANCE;
    }

    public void save(String venueId, ParkingLot parkingLot) {
        if (venueIdToParkingLot.containsKey(venueId) || venueIdToParkingLot.containsValue(parkingLot)) {
            throw new IllegalStateException("The venue or parking lot is already assigned");
        }
        venueIdToParkingLot.put(venueId, parkingLot);
    }

    public ParkingLot findByVenueId(String venueId) {
        return venueIdToParkingLot.get(venueId);
    }
}
