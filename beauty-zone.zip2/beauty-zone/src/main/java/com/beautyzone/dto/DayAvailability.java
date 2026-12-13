package com.beautyzone.dto;

import java.time.LocalDate;

/** How many free slots a given day has - shown on the service detail page. */
public class DayAvailability {
    private final LocalDate date;
    private final String label;
    private final int freeSlots;

    public DayAvailability(LocalDate date, String label, int freeSlots) {
        this.date = date;
        this.label = label;
        this.freeSlots = freeSlots;
    }

    public LocalDate getDate() { return date; }
    public String getLabel() { return label; }
    public int getFreeSlots() { return freeSlots; }
}
