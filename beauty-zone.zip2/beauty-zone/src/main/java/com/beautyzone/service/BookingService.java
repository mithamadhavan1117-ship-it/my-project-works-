package com.beautyzone.service;

import com.beautyzone.entity.AppointmentSlot;
import com.beautyzone.entity.Booking;
import com.beautyzone.entity.BookingStatus;
import com.beautyzone.entity.Payment;
import com.beautyzone.entity.ServiceItem;
import com.beautyzone.entity.User;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.repository.AppointmentSlotRepository;
import com.beautyzone.repository.BookingRepository;
import com.beautyzone.repository.PaymentRepository;
import com.beautyzone.repository.ServiceRepository;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * All booking rules live here. Double booking is prevented by taking a pessimistic
 * row lock on the slot before checking and flipping its "booked" flag, all in one transaction.
 */
@Service
public class BookingService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final BookingRepository bookings;
    private final ServiceRepository services;
    private final AppointmentSlotRepository slots;
    private final PaymentRepository payments;

    public BookingService(BookingRepository bookings, ServiceRepository services,
                          AppointmentSlotRepository slots, PaymentRepository payments) {
        this.bookings = bookings;
        this.services = services;
        this.slots = slots;
        this.payments = payments;
    }

    // ---------- reads ----------

    @Transactional(readOnly = true)
    public List<Booking> list(BookingStatus status) {
        return status == null ? bookings.findAllByOrderByCreatedAtDesc()
                : bookings.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional(readOnly = true)
    public List<Booking> forCustomer(User customer) {
        return bookings.findByCustomerOrderByCreatedAtDesc(customer);
    }

    @Transactional(readOnly = true)
    public Booking get(Long id) {
        return bookings.findById(id).orElseThrow(() -> new BusinessException("That booking could not be found."));
    }

    @Transactional(readOnly = true)
    public Booking getOwned(Long id, String email) {
        Booking b = get(id);
        if (!b.getCustomer().getEmail().equalsIgnoreCase(email)) {
            throw new BusinessException("That booking could not be found.");
        }
        return b;
    }

    // ---------- create ----------

    @Transactional
    public Booking create(User customer, Long serviceId, Long slotId, String notes) {
        return createInternal(customer, serviceId, slotId, notes, BookingStatus.PENDING);
    }

    /** Admin-created bookings (phone / walk-in) are confirmed straight away. */
    @Transactional
    public Booking adminCreate(User customer, Long serviceId, Long slotId, String notes) {
        return createInternal(customer, serviceId, slotId, notes, BookingStatus.CONFIRMED);
    }

    private Booking createInternal(User customer, Long serviceId, Long slotId, String notes, BookingStatus status) {
        if (serviceId == null) {
            throw new BusinessException("Please choose a service.");
        }
        ServiceItem service = services.findById(serviceId)
                .orElseThrow(() -> new BusinessException("The selected service could not be found."));
        if (!service.isAvailable()) {
            throw new BusinessException("Sorry, \"" + service.getName() + "\" is not available right now.");
        }
        AppointmentSlot slot = lockOpenSlot(slotId);
        slot.setBooked(true);
        slots.save(slot);

        Booking b = new Booking();
        b.setBookingRef(newReference());
        b.setCustomer(customer);
        b.setService(service);
        b.setSlot(slot);
        b.setStatus(status);
        b.setNotes(clean(notes));
        b.setTotalAmount(service.getPrice());
        return bookings.save(b);
    }

    // ---------- customer changes ----------

    @Transactional
    public Booking customerUpdate(Long id, String email, Long newSlotId, String notes) {
        Booking b = getOwned(id, email);
        if (!b.getStatus().isActive()) {
            throw new BusinessException("Only pending or confirmed bookings can be updated.");
        }
        b.setNotes(clean(notes));
        boolean moved = changeSlot(b, newSlotId);
        if (moved && b.getStatus() == BookingStatus.CONFIRMED) {
            b.setStatus(BookingStatus.PENDING); // a new time needs fresh approval
        }
        b.setUpdatedAt(LocalDateTime.now());
        return b;
    }

    @Transactional
    public Booking customerCancel(Long id, String email) {
        Booking b = getOwned(id, email);
        if (!b.getStatus().isActive()) {
            throw new BusinessException("This booking is already " + b.getStatus().getLabel().toLowerCase() + ".");
        }
        release(b);
        b.setStatus(BookingStatus.CANCELLED);
        b.setUpdatedAt(LocalDateTime.now());
        return b;
    }

    // ---------- admin changes ----------

    @Transactional
    public Booking updateStatus(Long id, BookingStatus newStatus, String remark) {
        Booking b = get(id);
        BookingStatus current = b.getStatus();
        if (current == newStatus) {
            return b;
        }
        if (!current.isActive()) {
            throw new BusinessException("This booking is already " + current.getLabel().toLowerCase()
                    + " and its status can't be changed.");
        }
        if (newStatus == BookingStatus.REJECTED || newStatus == BookingStatus.CANCELLED) {
            release(b);
        }
        if (newStatus == BookingStatus.PENDING && current == BookingStatus.CONFIRMED) {
            throw new BusinessException("A confirmed booking can't go back to pending.");
        }
        b.setStatus(newStatus);
        if (remark != null && !remark.isBlank()) {
            b.setAdminRemark(clean(remark));
        }
        b.setUpdatedAt(LocalDateTime.now());
        return b;
    }

    @Transactional
    public Booking adminReschedule(Long id, Long newSlotId) {
        Booking b = get(id);
        if (!b.getStatus().isActive()) {
            throw new BusinessException("Only pending or confirmed bookings can be rescheduled.");
        }
        changeSlot(b, newSlotId);
        b.setUpdatedAt(LocalDateTime.now());
        return b;
    }

    @Transactional
    public void delete(Long id) {
        Booking b = get(id);
        if (b.getStatus().isActive()) {
            release(b);
        }
        List<Payment> related = payments.findByBookingOrderByCreatedAtDesc(b);
        payments.deleteAll(related);
        bookings.delete(b);
    }

    // ---------- helpers ----------

    private AppointmentSlot lockOpenSlot(Long slotId) {
        if (slotId == null) {
            throw new BusinessException("Please pick a date and an available time slot.");
        }
        AppointmentSlot slot = slots.findByIdForUpdate(slotId)
                .orElseThrow(() -> new BusinessException("That time slot no longer exists."));
        if (!slot.isAvailable() || slot.isBooked()) {
            throw new BusinessException("Sorry, that slot has just been taken. Please choose another time.");
        }
        if (LocalDateTime.of(slot.getSlotDate(), slot.getStartTime()).isBefore(LocalDateTime.now())) {
            throw new BusinessException("That time slot is in the past. Please choose a later one.");
        }
        return slot;
    }

    /** Moves the booking to another slot. Returns false when nothing needs to change. */
    private boolean changeSlot(Booking b, Long newSlotId) {
        if (newSlotId == null || newSlotId.equals(b.getSlot().getId())) {
            return false;
        }
        AppointmentSlot next = lockOpenSlot(newSlotId);
        release(b);
        next.setBooked(true);
        slots.save(next);
        b.setSlot(next);
        return true;
    }

    private void release(Booking b) {
        slots.findByIdForUpdate(b.getSlot().getId()).ifPresent(s -> {
            s.setBooked(false);
            slots.save(s);
        });
    }

    private String newReference() {
        StringBuilder sb = new StringBuilder("BZ")
                .append(LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd")))
                .append('-');
        for (int i = 0; i < 5; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    private String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
