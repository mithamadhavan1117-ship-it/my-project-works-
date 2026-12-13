package com.beautyzone.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "appointment_slots",
        uniqueConstraints = @UniqueConstraint(name = "uk_slot_date_start", columnNames = {"slot_date", "start_time"}))
public class AppointmentSlot {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "slot_date", nullable = false)
    private LocalDate slotDate;

    @NotNull(message = "Start time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    /** Admin switch: when false the slot is hidden from customers. */
    @Column(nullable = false)
    private boolean available = true;

    /** True while an active (pending/confirmed) booking holds this slot. */
    @Column(nullable = false)
    private boolean booked = false;

    @Version
    private Long version;

    public String getDateLabel() { return slotDate == null ? "" : slotDate.format(DATE); }
    public String getTimeLabel() {
        if (startTime == null || endTime == null) return "";
        return startTime.format(TIME) + " - " + endTime.format(TIME);
    }
    public String getStartLabel() { return startTime == null ? "" : startTime.format(TIME); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getSlotDate() { return slotDate; }
    public void setSlotDate(LocalDate slotDate) { this.slotDate = slotDate; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public boolean isBooked() { return booked; }
    public void setBooked(boolean booked) { this.booked = booked; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
