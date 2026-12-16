package com.exam;

import java.util.List;
import java.util.Optional;

public interface EventRepository {
    Event save(Event event);
    Optional<Event> findById(int id);
    List<Event> findAll();
    Event update(Event event);
    void deleteById(int id);
}