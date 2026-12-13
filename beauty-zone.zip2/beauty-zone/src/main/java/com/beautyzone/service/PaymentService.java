package com.beautyzone.service;

import com.beautyzone.dto.PaymentDto;
import com.beautyzone.entity.Booking;
import com.beautyzone.entity.Payment;
import com.beautyzone.entity.PaymentStatus;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.repository.BookingRepository;
import com.beautyzone.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final PaymentRepository payments;
    private final BookingRepository bookings;

    public PaymentService(PaymentRepository payments, BookingRepository bookings) {
        this.payments = payments;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public List<Payment> list() { return payments.findAllByOrderByCreatedAtDesc(); }

    @Transactional(readOnly = true)
    public List<Payment> forBooking(Booking booking) { return payments.findByBookingOrderByCreatedAtDesc(booking); }

    @Transactional(readOnly = true)
    public Payment get(Long id) {
        return payments.findById(id).orElseThrow(() -> new BusinessException("That payment could not be found."));
    }

    @Transactional(readOnly = true)
    public BigDecimal totalCollected() {
        return payments.findByStatus(PaymentStatus.PAID).stream()
                .map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Short payment label for a booking: Paid / Pending / Unpaid. */
    @Transactional(readOnly = true)
    public String statusFor(Booking booking) {
        List<Payment> list = payments.findByBookingOrderByCreatedAtDesc(booking);
        if (list.stream().anyMatch(p -> p.getStatus() == PaymentStatus.PAID)) return "Paid";
        if (list.stream().anyMatch(p -> p.getStatus() == PaymentStatus.PENDING)) return "Pending";
        return "Unpaid";
    }

    @Transactional(readOnly = true)
    public PaymentDto toDto(Payment p) {
        PaymentDto d = new PaymentDto();
        d.setId(p.getId());
        d.setBookingId(p.getBooking().getId());
        d.setAmount(p.getAmount());
        d.setMethod(p.getMethod());
        d.setStatus(p.getStatus());
        d.setTransactionRef(p.getTransactionRef());
        return d;
    }

    @Transactional
    public Payment save(PaymentDto d) {
        Booking booking = bookings.findById(d.getBookingId())
                .orElseThrow(() -> new BusinessException("The selected booking could not be found."));
        Payment p = d.getId() == null ? new Payment() : get(d.getId());
        p.setBooking(booking);
        p.setAmount(d.getAmount());
        p.setMethod(d.getMethod());
        p.setStatus(d.getStatus());
        p.setTransactionRef(d.getTransactionRef() == null || d.getTransactionRef().isBlank()
                ? null : d.getTransactionRef().trim());
        if (d.getStatus() == PaymentStatus.PAID) {
            if (p.getPaidAt() == null) p.setPaidAt(LocalDateTime.now());
        } else if (d.getStatus() == PaymentStatus.PENDING || d.getStatus() == PaymentStatus.FAILED) {
            p.setPaidAt(null);
        }
        return payments.save(p);
    }

    @Transactional
    public void delete(Long id) {
        payments.delete(get(id));
    }
}
