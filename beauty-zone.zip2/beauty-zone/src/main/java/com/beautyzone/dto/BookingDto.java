package com.beautyzone.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BookingDto {

    @NotNull(message = "Please choose a service")
    private Long serviceId;

    @NotNull(message = "Please pick a date and an available time slot")
    private Long slotId;

    @Size(max = 500, message = "Notes can be at most 500 characters")
    private String notes;

    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
    public Long getSlotId() { return slotId; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
