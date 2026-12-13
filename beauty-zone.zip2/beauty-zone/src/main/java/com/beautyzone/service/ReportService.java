package com.beautyzone.service;

import com.beautyzone.dto.DashboardStats;
import com.beautyzone.dto.ReportSummary;
import com.beautyzone.entity.Booking;
import com.beautyzone.entity.BookingStatus;
import com.beautyzone.entity.Payment;
import com.beautyzone.entity.PaymentStatus;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.repository.BookingRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final BookingRepository bookings;
    private final UserService users;
    private final ServiceCatalogService catalog;
    private final SlotService slots;
    private final PaymentService payments;
    private final com.beautyzone.repository.PaymentRepository paymentRepo;

    public ReportService(BookingRepository bookings, UserService users, ServiceCatalogService catalog,
                         SlotService slots, PaymentService payments,
                         com.beautyzone.repository.PaymentRepository paymentRepo) {
        this.bookings = bookings;
        this.users = users;
        this.catalog = catalog;
        this.slots = slots;
        this.payments = payments;
        this.paymentRepo = paymentRepo;
    }

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        DashboardStats s = new DashboardStats();
        s.setTotalCustomers(users.countCustomers());
        s.setTotalServices(catalog.count());
        s.setTotalBookings(bookings.count());
        s.setPendingRequests(bookings.countByStatus(BookingStatus.PENDING));
        s.setConfirmed(bookings.countByStatus(BookingStatus.CONFIRMED));
        s.setCompleted(bookings.countByStatus(BookingStatus.COMPLETED));
        s.setCancelledOrRejected(bookings.countByStatus(BookingStatus.CANCELLED)
                + bookings.countByStatus(BookingStatus.REJECTED));
        s.setOpenSlots(slots.countOpen());
        s.setRevenue(payments.totalCollected());
        return s;
    }

    @Transactional(readOnly = true)
    public List<Booking> recentBookings() {
        return bookings.findTop6ByOrderByCreatedAtDesc();
    }

    /** Bookings whose appointment date falls inside the range, optionally filtered by status. */
    @Transactional(readOnly = true)
    public List<Booking> report(LocalDate from, LocalDate to, BookingStatus status) {
        if (from == null || to == null || to.isBefore(from)) {
            throw new BusinessException("Choose a valid date range for the report.");
        }
        return bookings.findBySlotDateBetween(from, to).stream()
                .filter(b -> status == null || b.getStatus() == status)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReportSummary summarize(List<Booking> list) {
        ReportSummary r = new ReportSummary();
        r.setTotalBookings(list.size());
        BigDecimal value = BigDecimal.ZERO;
        for (Booking b : list) {
            switch (b.getStatus()) {
                case PENDING -> r.setPending(r.getPending() + 1);
                case CONFIRMED -> r.setConfirmed(r.getConfirmed() + 1);
                case COMPLETED -> r.setCompleted(r.getCompleted() + 1);
                default -> r.setCancelledOrRejected(r.getCancelledOrRejected() + 1);
            }
            if (b.getStatus() != BookingStatus.CANCELLED && b.getStatus() != BookingStatus.REJECTED) {
                value = value.add(b.getTotalAmount());
            }
        }
        r.setBookedValue(value);
        if (!list.isEmpty()) {
            r.setCollected(paymentRepo.findByBookingIn(list).stream()
                    .filter(p -> p.getStatus() == PaymentStatus.PAID)
                    .map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        return r;
    }

    public String toCsv(List<Booking> list) {
        StringBuilder sb = new StringBuilder("Reference,Customer,Email,Phone,Service,Date,Time,Status,Amount\n");
        for (Booking b : list) {
            sb.append(csv(b.getBookingRef())).append(',')
              .append(csv(b.getCustomer().getFullName())).append(',')
              .append(csv(b.getCustomer().getEmail())).append(',')
              .append(csv(b.getCustomer().getPhone())).append(',')
              .append(csv(b.getService().getName())).append(',')
              .append(csv(b.getSlot().getSlotDate().toString())).append(',')
              .append(csv(b.getSlot().getTimeLabel())).append(',')
              .append(csv(b.getStatus().getLabel())).append(',')
              .append(csv(b.getTotalAmount().toPlainString())).append('\n');
        }
        return sb.toString();
    }

    private String csv(String v) {
        if (v == null) return "";
        String s = v;
        // neutralise spreadsheet formula injection
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) s = "'" + s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
