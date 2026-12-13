package com.eventplanner.repository;

import com.eventplanner.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // Search by event name, venue or organizer (case-insensitive)
    List<Event> findByNameContainingIgnoreCaseOrVenueContainingIgnoreCaseOrOrganizerContainingIgnoreCase(
            String name, String venue, String organizer);

    List<Event> findAllByOrderByEventDateAscEventTimeAsc();

    long countByStatus(String status);
}
