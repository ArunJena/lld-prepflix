package assg1.eventManagement.entities;

import java.util.ArrayList;
import java.util.List;

public class Event {
    String id;
    String name;
    List<Show> shows = new ArrayList<>();

    public List<Show> getShows() {
        return shows;
    }

    public void setShows(List<Show> shows) {
        this.shows = shows;
    }

    public Event(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addShow(Show show){
        this.shows.add(show);
    }
}
