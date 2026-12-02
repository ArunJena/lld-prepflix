package assg1.controller.parking;

import assg1.config.parking.Config;
import assg1.entities.common.ParkingLot;
import assg1.entities.parking.ParkingSpot;
import assg1.entities.parking.ParkingTicket;
import assg1.enums.parking.VEHICLE_TYPE;
import assg1.repositories.common.InMemoryParkingLotRepository;
import assg1.strategy.parking.ISpotSelectionStrategy;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ParkingController {
    private final Map<String, ActiveParking> activeParkingByVehicle = new HashMap<>();
    private final InMemoryParkingLotRepository parkingLots = InMemoryParkingLotRepository.getInstance();
    private final ISpotSelectionStrategy spotSelectionStrategy;

    public ParkingController(ISpotSelectionStrategy spotSelectionStrategy) {
        this.spotSelectionStrategy = spotSelectionStrategy;
    }

    public ParkingTicket entry(String venueId, String vehicleNumber) {
        if (vehicleNumber == null || vehicleNumber.isBlank()) {
            throw new IllegalArgumentException("Vehicle number is required");
        }
        if (activeParkingByVehicle.containsKey(vehicleNumber)) {
            throw new IllegalStateException("Vehicle is already parked: " + vehicleNumber);
        }

        ParkingLot parkingLot = parkingLots.findByVenueId(venueId);
        if (parkingLot == null) {
            throw new IllegalArgumentException("No parking lot for venue: " + venueId);
        }

        VEHICLE_TYPE vehicleType = VEHICLE_TYPE.FOUR_WHEELER;
        ParkingSpot spot = spotSelectionStrategy.findSpot(parkingLot, vehicleType);
        if (spot == null) {
            throw new IllegalStateException("No compatible parking spot available");
        }

        ParkingTicket ticket = new ParkingTicket(UUID.randomUUID().toString(), vehicleType,
                Instant.now(), null, spot.getId(), vehicleNumber);
        spot.setOccupied(true);
        activeParkingByVehicle.put(vehicleNumber, new ActiveParking(ticket, spot));
        return ticket;
    }

    public long exit(String vehicleNumber) {
        ActiveParking parking = activeParkingByVehicle.get(vehicleNumber);
        if (parking == null) {
            throw new IllegalStateException("No active ticket for vehicle: " + vehicleNumber);
        }

        ParkingTicket ticket = parking.ticket();
        Instant exitTime = Instant.now();
        Duration duration = Duration.between(ticket.getEntryTime(), exitTime);
        long hours = duration.toHours();
        if (!duration.minusHours(hours).isZero()) {
            hours++;
        }
        long hourlyRate = switch (ticket.getType()) {
            case TWO_WHEELER -> Config.TWO_WHEELER_PER_HOUR_PRICE;
            case FOUR_WHEELER -> Config.FOUR_WHEELER_PER_HOUR_PRICE;
        };

        ticket.setExitTime(exitTime);
        parking.spot().setOccupied(false);
        activeParkingByVehicle.remove(vehicleNumber);
        return hours * hourlyRate;
    }

    private record ActiveParking(ParkingTicket ticket, ParkingSpot spot) {}
}
