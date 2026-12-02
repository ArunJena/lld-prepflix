package assg1;

import assg1.controller.event.EventController;
import assg1.controller.parking.ParkingController;
import assg1.entities.common.ParkingLot;
import assg1.entities.common.User;
import assg1.entities.event.Show;
import assg1.entities.parking.ParkingSpot;
import assg1.enums.common.USER_TYPE;
import assg1.enums.parking.VEHICLE_TYPE;
import assg1.strategy.parking.FirstAvailableSpotSelectionStrategy;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Assignment1Demo {
    private static final List<String> SEAT_NUMBERS = List.of("1A", "1B", "1C", "1D", "1E");

    private final EventController events = new EventController();
    private final ParkingController parking = new ParkingController(new FirstAvailableSpotSelectionStrategy());
    private final User operator = new User("operator", "Venue operator", USER_TYPE.OPERATOR);
    private final User organizer = new User("organizer", "Event organiser", USER_TYPE.ORGANIZER);
    private final List<User> attendees = List.of(
            new User("attendee-1", "Attendee 1", USER_TYPE.ATTENDEE),
            new User("attendee-2", "Attendee 2", USER_TYPE.ATTENDEE));
    private final Map<String, String> eventNames = new LinkedHashMap<>();
    private List<String> hallIds;
    private String venueId;

    public void run() {
        seed();
        System.out.println("Loaded one venue, two halls with five seats each, two shows, and four parking spaces "
                + "(labelled standard-1, standard-2, accessible, and large).");
        System.out.println("Users: one operator, one organiser, and two attendees.");
        Scanner input = new Scanner(System.in);
        try {
            while (true) {
                System.out.println("""

                        EventHub
                        1. List shows
                        2. Create an event
                        3. Schedule a show
                        4. Reserve seats
                        5. Park a vehicle
                        6. Exit parking and view fee
                        0. Quit""");
                try {
                    switch (read(input, "Choice: ")) {
                        case "1" -> printShows();
                        case "2" -> createEvent(read(input, "Event name: "));
                        case "3" -> createShow(input);
                        case "4" -> reserveSeats(input);
                        case "5" -> {
                            var ticket = parking.entry(venueId, read(input, "Vehicle number: "));
                            System.out.println("Parking ticket " + ticket.getId() + ", spot " + ticket.getSpotId());
                        }
                        case "6" -> System.out.println("Parking fee: " + parking.exit(read(input, "Vehicle number: ")));
                        case "0" -> { return; }
                        default -> System.out.println("Choose a listed option.");
                    }
                } catch (DateTimeParseException e) {
                    System.out.println("Enter a UTC timestamp such as 2027-01-15T14:00:00Z.");
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println(e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            // End of input closes the menu.
        }
    }

    private void seed() {
        hallIds = List.of(events.createHall(operator, 1, SEAT_NUMBERS.size()),
                events.createHall(operator, 1, SEAT_NUMBERS.size()));
        venueId = events.createVenue(operator, hallIds.toArray(String[]::new));
        events.setParkingLot(operator, venueId, new ParkingLot(
                new ParkingSpot(VEHICLE_TYPE.FOUR_WHEELER, "standard-1", false),
                new ParkingSpot(VEHICLE_TYPE.FOUR_WHEELER, "standard-2", false),
                new ParkingSpot(VEHICLE_TYPE.FOUR_WHEELER, "accessible", false),
                new ParkingSpot(VEHICLE_TYPE.FOUR_WHEELER, "large", false)));

        String eventId = events.createEvent(organizer, "EventHub Concert");
        eventNames.put(eventId, "EventHub Concert");
        Instant start = Instant.parse("2027-01-15T14:00:00Z");
        events.createShow(organizer, "Matinee", eventId, hallIds.getFirst(), start, start.plusSeconds(3600));
        Instant evening = start.plusSeconds(10800);
        events.createShow(organizer, "Evening", eventId, hallIds.getFirst(), evening, evening.plusSeconds(3600));
    }

    private void createEvent(String name) {
        eventNames.put(events.createEvent(organizer, name), name);
        System.out.println("Created event: " + name);
    }

    private void createShow(Scanner input) {
        List<String> eventIds = List.copyOf(eventNames.keySet());
        for (int i = 0; i < eventIds.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, eventNames.get(eventIds.get(i)));
        }
        String eventId = select(input, "Event number: ", eventIds);
        String hallId = select(input, "Hall number (1 or 2): ", hallIds);
        String name = read(input, "Show name: ");
        Instant start = Instant.parse(read(input, "Start time (UTC, e.g. 2027-01-15T14:00:00Z): "));
        Instant end = Instant.parse(read(input, "End time (UTC): "));
        events.createShow(organizer, name, eventId, hallId, start, end);
        System.out.println("Scheduled show: " + name);
    }

    private List<Show> printShows() {
        List<Show> shows = events.listShows(attendees.getFirst(), null, venueId, null).stream()
                .sorted(Comparator.comparing(Show::getStartTime).thenComparing(Show::getName))
                .toList();
        for (int i = 0; i < shows.size(); i++) {
            Show show = shows.get(i);
            System.out.printf("%d. %s | %s | Hall %d | %s%n", i + 1, eventNames.get(show.getEventId()),
                    show.getName(), hallIds.indexOf(show.getHallId()) + 1, show.getStartTime());
        }
        return shows;
    }

    private void reserveSeats(Scanner input) {
        Show show = select(input, "Show number: ", printShows());
        User attendee = select(input, "Attendee number (1 or 2): ", attendees);
        List<String> available = SEAT_NUMBERS.stream()
                .filter(seat -> !show.getBookedSeatNumbers().contains(seat))
                .toList();
        if (available.isEmpty()) {
            System.out.println("This show is sold out.");
            return;
        }
        System.out.println("Available seats: " + String.join(", ", available));
        String[] seats = read(input, "Seat numbers separated by spaces: ").toUpperCase(Locale.ROOT).split("\\s+");
        var ticket = events.reserveSeats(attendee, show.getId(), seats);
        System.out.println("Booked " + ticket.getSelectedSeatNumbers() + ". Ticket: " + ticket.getId());
    }

    private static <T> T select(Scanner input, String prompt, List<T> options) {
        int number = Integer.parseInt(read(input, prompt));
        if (number < 1 || number > options.size()) {
            throw new IllegalArgumentException("Choose a number from 1 to " + options.size() + ".");
        }
        return options.get(number - 1);
    }

    private static String read(Scanner input, String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }
}
