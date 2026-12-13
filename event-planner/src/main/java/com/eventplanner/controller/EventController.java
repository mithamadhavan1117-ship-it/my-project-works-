package com.eventplanner.controller;

import com.eventplanner.model.Event;
import com.eventplanner.service.EventService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.NoSuchElementException;

@Controller
public class EventController {

    private static final List<String> EVENT_TYPES = List.of(
            "Wedding", "Birthday", "Corporate", "Conference", "Concert",
            "Engagement", "Baby Shower", "Festival", "Other");

    private static final List<String> STATUSES = List.of(
            "Planned", "Confirmed", "Completed", "Cancelled");

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Home -> redirect to list
    @GetMapping("/")
    public String home() {
        return "redirect:/events";
    }

    // READ (list + search)
    @GetMapping("/events")
    public String listEvents(@RequestParam(value = "keyword", required = false) String keyword,
                             Model model) {
        model.addAttribute("events", eventService.searchEvents(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalEvents", eventService.countAll());
        model.addAttribute("plannedCount", eventService.countByStatus("Planned"));
        model.addAttribute("confirmedCount", eventService.countByStatus("Confirmed"));
        model.addAttribute("completedCount", eventService.countByStatus("Completed"));
        return "events/list";
    }

    // CREATE - show empty form
    @GetMapping("/events/new")
    public String showCreateForm(Model model) {
        model.addAttribute("event", new Event());
        addFormLists(model);
        model.addAttribute("pageTitle", "Add New Event");
        return "events/form";
    }

    // CREATE / UPDATE - save
    @PostMapping("/events/save")
    public String saveEvent(@Valid @ModelAttribute("event") Event event,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        boolean isNew = (event.getId() == null);
        if (result.hasErrors()) {
            addFormLists(model);
            model.addAttribute("pageTitle", isNew ? "Add New Event" : "Edit Event");
            return "events/form";
        }
        eventService.saveEvent(event);
        redirectAttributes.addFlashAttribute("successMessage",
                isNew ? "Event created successfully!" : "Event updated successfully!");
        return "redirect:/events";
    }

    // READ - view one event
    @GetMapping("/events/view/{id}")
    public String viewEvent(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("event", eventService.getEventById(id));
            return "events/view";
        } catch (NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/events";
        }
    }

    // UPDATE - show form filled with existing data
    @GetMapping("/events/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("event", eventService.getEventById(id));
            addFormLists(model);
            model.addAttribute("pageTitle", "Edit Event");
            return "events/form";
        } catch (NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/events";
        }
    }

    // DELETE
    @PostMapping("/events/delete/{id}")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            eventService.deleteEvent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Event deleted successfully!");
        } catch (NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/events";
    }

    private void addFormLists(Model model) {
        model.addAttribute("eventTypes", EVENT_TYPES);
        model.addAttribute("statuses", STATUSES);
    }
}
