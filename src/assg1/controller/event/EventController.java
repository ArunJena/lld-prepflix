package assg1.controller.event;

import assg1.entities.common.ParkingLot;
import assg1.entities.common.User;
import assg1.entities.common.Venue;
import assg1.entities.event.Event;
import assg1.entities.event.Hall;
import assg1.entities.event.Seat;
import assg1.entities.event.Show;
import assg1.entities.event.ShowTicket;
import assg1.enums.common.USER_TYPE;
import assg1.repositories.common.InMemoryParkingLotRepository;
import assg1.repositories.event.InMemoryShowRepositories;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class EventController {
    private final Map<String, Venue> venueIdToVenueHM = new HashMap<>();
    private final InMemoryParkingLotRepository parkingLots = InMemoryParkingLotRepository.getInstance();
    private final Map<String, Hall> hallIdToHallHM = new HashMap<>();
    private final Map<String, Seat> seatIdToSeatHM = new HashMap<>();
    private final Map<String, Event> eventIdToEventHM = new HashMap<>();
    private final InMemoryShowRepositories shows = new InMemoryShowRepositories(); // same repository pattern can be followed for all other hashmaps

    public String createHall(User user) {
        return createHall(user, 10, 26);
    }

    public String createHall(User user, int rows, int seatsPerRow) {
        requireRole(user, USER_TYPE.OPERATOR);
        if (rows < 1 || seatsPerRow < 1 || seatsPerRow > 26) {
            throw new IllegalArgumentException("Specify at least one row and 1 to 26 seats per row");
        }
        String hallId = UUID.randomUUID().toString();
        List<Seat> seats = new ArrayList<>();
        for (int row = 1; row <= rows; row++) {
            for (char column = 'A'; column < 'A' + seatsPerRow; column++) {
                String seatNumber = row + String.valueOf(column);
                String seatId = seatId(hallId, seatNumber);
                Seat seat = new Seat(seatId, seatNumber, hallId, null, false);
                seats.add(seat);
                seatIdToSeatHM.put(seatId, seat);
            }
        }
        hallIdToHallHM.put(hallId, new Hall(hallId, null, seats));
        return hallId;
    }

    public String createVenue(User user, String... hallIds) {
        requireRole(user, USER_TYPE.OPERATOR);
        if (hallIds == null) {
            throw new IllegalArgumentException("Hall IDs are required");
        }

        Set<String> seenHallIds = new HashSet<>();
        List<Hall> halls = new ArrayList<>(hallIds.length);
        for (String hallId : hallIds) {
            Hall hall = hallIdToHallHM.get(hallId);
            if (hall == null || hall.getVenueId() != null || !seenHallIds.add(hallId)) {
                throw new IllegalArgumentException("Hall is unknown, duplicated, or already assigned: " + hallId);
            }
            halls.add(hall);
        }

        String venueId = UUID.randomUUID().toString();
        for (Hall hall : halls) {
            hall.setVenueId(venueId);
            for (Seat seat : hall.getSeats()) {
                seat.setVenueId(venueId);
            }
        }
        venueIdToVenueHM.put(venueId, new Venue(venueId, halls));
        return venueId;
    }

    public void setParkingLot(User user, String venueId, ParkingLot parkingLot) {
        requireRole(user, USER_TYPE.OPERATOR);
        Venue venue = venueIdToVenueHM.get(venueId);
        if (venue == null || parkingLot == null) {
            throw new IllegalArgumentException("An existing venue and a parking lot are required");
        }
        parkingLots.save(venueId, parkingLot);
        venue.setParkingLot(parkingLot);
    }

    public String createEvent(User user, String eventName) {
        requireRole(user, USER_TYPE.ORGANIZER);
        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException("Event name is required");
        }
        String eventId = UUID.randomUUID().toString();
        eventIdToEventHM.put(eventId, new Event(eventId, eventName));
        return eventId;
    }

    public String createShow(User user, String showName, String eventId, String hallId,
                             Instant startTime, Instant endTime) {
        requireRole(user, USER_TYPE.ORGANIZER);
        Event event = eventIdToEventHM.get(eventId);
        Hall hall = hallIdToHallHM.get(hallId);
        if (event == null || hall == null || hall.getVenueId() == null) {
            throw new IllegalArgumentException("An existing event and a hall assigned to a venue are required");
        }
        if (showName == null || showName.isBlank()) {
            throw new IllegalArgumentException("Show name is required");
        }
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Show must start before it ends");
        }
        for (Show show : shows.findByHallId(hallId)) {
            if (startTime.isBefore(show.getEndTime()) && show.getStartTime().isBefore(endTime)) {
                throw new IllegalStateException("Show overlaps with " + show.getId());
            }
        }

        String showId = UUID.randomUUID().toString();
        Show show = new Show(showId, showName, hall.getVenueId(), hallId, eventId, startTime, endTime,
                new HashSet<>());
        event.addShow(show);
        shows.save(show);
        return showId;
    }

    public List<Show> listShows(User user, String eventId, String venueId, Instant startTime) {
        requireUser(user);
        return shows.findAll().stream()
                .filter(show -> eventId == null || eventId.equals(show.getEventId()))
                .filter(show -> venueId == null || venueId.equals(show.getVenueId()))
                .filter(show -> startTime == null || startTime.equals(show.getStartTime()))
                .toList();
    }

    public ShowTicket reserveSeats(User user, String showId, String... seatNumbers) {
        requireRole(user, USER_TYPE.ATTENDEE);
        Show show = shows.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown show: " + showId));
        if (seatNumbers == null || seatNumbers.length == 0) {
            throw new IllegalArgumentException("Select at least one seat");
        }

        Set<String> selectedSeats = new HashSet<>();
        Set<String> bookedSeats = show.getBookedSeatNumbers();
        for (String seatNumber : seatNumbers) {
            if (!seatIdToSeatHM.containsKey(seatId(show.getHallId(), seatNumber))
                    || !selectedSeats.add(seatNumber)) {
                throw new IllegalArgumentException("Unknown or duplicate seat: " + seatNumber);
            }
            if (bookedSeats.contains(seatNumber)) {
                throw new IllegalStateException("Seat is already booked: " + seatNumber);
            }
        }

        ShowTicket ticket = new ShowTicket(UUID.randomUUID().toString(), showId, user.getId(),
                List.of(seatNumbers));
        bookedSeats.addAll(selectedSeats);
        return ticket;
    }

    private static String seatId(String hallId, String seatNumber) {
        return hallId + ":" + seatNumber;
    }

    private static void requireUser(User user) {
        if (user == null || user.getId() == null || user.getId().isBlank() || user.getUserType() == null) {
            throw new IllegalArgumentException("A valid user is required");
        }
    }

    private static void requireRole(User user, USER_TYPE role) {
        requireUser(user);
        if (user.getUserType() != role) {
            throw new IllegalArgumentException("Operation requires role " + role);
        }
    }
}
