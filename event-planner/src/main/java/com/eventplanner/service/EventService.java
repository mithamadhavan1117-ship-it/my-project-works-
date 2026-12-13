package com.eventplanner.service;

import com.eventplanner.model.Event;
import com.eventplanner.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    // READ - all events, sorted by date
    public List<Event> getAllEvents() {
        return eventRepository.findAllByOrderByEventDateAscEventTimeAsc();
    }

    // READ - search
    public List<Event> searchEvents(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllEvents();
        }
        String k = keyword.trim();
        return eventRepository
                .findByNameContainingIgnoreCaseOrVenueContainingIgnoreCaseOrOrganizerContainingIgnoreCase(k, k, k);
    }

    // READ - one event
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Event not found with id " + id));
    }

    // CREATE and UPDATE (JPA save does both)
    public Event saveEvent(Event event) {
        return eventRepository.save(event);
    }

    // DELETE
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new NoSuchElementException("Event not found with id " + id);
        }
        eventRepository.deleteById(id);
    }

    public long countAll() {
        return eventRepository.count();
    }

    public long countByStatus(String status) {
        return eventRepository.countByStatus(status);
    }
}
