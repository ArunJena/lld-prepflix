package assg1.repositories.event;

import assg1.entities.event.Show;

import java.util.List;
import java.util.Optional;

public interface IShowRepositories {
    Optional<Show> findById(String showId);
    List<Show> findByHallId(String hallId);
    List<Show> findAll();
    void save(Show show);
}
