package com.beautyzone.service;

import com.beautyzone.dto.DayAvailability;
import com.beautyzone.entity.AppointmentSlot;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.repository.AppointmentSlotRepository;
import com.beautyzone.repository.BookingRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SlotService {

    private final AppointmentSlotRepository slots;
    private final BookingRepository bookings;

    public SlotService(AppointmentSlotRepository slots, BookingRepository bookings) {
        this.slots = slots;
        this.bookings = bookings;
    }

    /** Free slots on a date. For today, slots that have already started are hidden. */
    @Transactional(readOnly = true)
    public List<AppointmentSlot> availableOn(LocalDate date) {
        List<AppointmentSlot> list = slots.findBySlotDateAndAvailableTrueAndBookedFalseOrderByStartTimeAsc(date);
        if (date.isBefore(LocalDate.now())) {
            return List.of();
        }
        if (date.equals(LocalDate.now())) {
            LocalTime now = LocalTime.now();
            list = list.stream().filter(s -> s.getStartTime().isAfter(now)).toList();
        }
        return list;
    }

    @Transactional(readOnly = true)
    public List<DayAvailability> upcoming(int days) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.ENGLISH);
        List<DayAvailability> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate d = LocalDate.now().plusDays(i);
            result.add(new DayAvailability(d, d.format(fmt), availableOn(d).size()));
        }
        return result;
    }

    /** Open slots from now on - used by admin dropdowns. */
    @Transactional(readOnly = true)
    public List<AppointmentSlot> openUpcoming() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        return slots.findOpenFrom(today).stream()
                .filter(s -> !s.getSlotDate().equals(today) || s.getStartTime().isAfter(now))
                .toList();
    }

    @Transactional(readOnly = true)
    public long countOpen() { return openUpcoming().size(); }

    @Transactional(readOnly = true)
    public List<AppointmentSlot> adminList(LocalDate date) {
        return date != null
                ? slots.findBySlotDateOrderByStartTimeAsc(date)
                : slots.findBySlotDateGreaterThanEqualOrderBySlotDateAscStartTimeAsc(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public AppointmentSlot get(Long id) {
        return slots.findById(id).orElseThrow(() -> new BusinessException("That slot could not be found."));
    }

    @Transactional
    public AppointmentSlot save(AppointmentSlot form) {
        if (!form.getEndTime().isAfter(form.getStartTime())) {
            throw new BusinessException("The end time must be after the start time.");
        }
        AppointmentSlot slot;
        if (form.getId() != null) {
            slot = get(form.getId());
            boolean moved = !slot.getSlotDate().equals(form.getSlotDate())
                    || !slot.getStartTime().equals(form.getStartTime());
            if (slot.isBooked() && moved) {
                throw new BusinessException("This slot is booked, so its date and start time can't be changed.");
            }
        } else {
            slot = new AppointmentSlot();
        }
        Optional<AppointmentSlot> dup = slots.findBySlotDateAndStartTime(form.getSlotDate(), form.getStartTime());
        if (dup.isPresent() && (slot.getId() == null || !dup.get().getId().equals(slot.getId()))) {
            throw new BusinessException("A slot already exists on that date at that start time.");
        }
        slot.setSlotDate(form.getSlotDate());
        slot.setStartTime(form.getStartTime());
        slot.setEndTime(form.getEndTime());
        slot.setAvailable(form.isAvailable());
        return slots.save(slot);
    }

    /** Creates slots for every day in the range at each given start time (comma separated, HH:mm). */
    @Transactional
    public int generate(LocalDate from, LocalDate to, String times, int minutes) {
        if (from == null || to == null || to.isBefore(from)) {
            throw new BusinessException("Choose a valid date range.");
        }
        if (from.plusDays(90).isBefore(to)) {
            throw new BusinessException("You can generate at most 90 days at a time.");
        }
        if (minutes < 15 || minutes > 480) {
            throw new BusinessException("Slot length must be between 15 and 480 minutes.");
        }
        List<LocalTime> starts = new ArrayList<>();
        try {
            for (String t : times.split(",")) {
                if (!t.isBlank()) {
                    starts.add(LocalTime.parse(t.trim()));
                }
            }
        } catch (DateTimeParseException e) {
            throw new BusinessException("Enter start times like 09:00, 11:00, 14:30.");
        }
        if (starts.isEmpty()) {
            throw new BusinessException("Enter at least one start time.");
        }
        int created = 0;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            for (LocalTime start : starts) {
                LocalTime end = start.plusMinutes(minutes);
                if (!end.isAfter(start) || slots.findBySlotDateAndStartTime(d, start).isPresent()) {
                    continue;
                }
                AppointmentSlot s = new AppointmentSlot();
                s.setSlotDate(d);
                s.setStartTime(start);
                s.setEndTime(end);
                slots.save(s);
                created++;
            }
        }
        return created;
    }

    @Transactional
    public AppointmentSlot toggle(Long id) {
        AppointmentSlot s = get(id);
        s.setAvailable(!s.isAvailable());
        return s;
    }

    @Transactional
    public void delete(Long id) {
        AppointmentSlot s = get(id);
        if (s.isBooked() || bookings.existsBySlot(s)) {
            throw new BusinessException("This slot has booking history, so it can't be deleted. "
                    + "Switch it to unavailable instead.");
        }
        slots.delete(s);
    }
}
