package com.beautyzone.controller;

import com.beautyzone.dto.DashboardStats;
import com.beautyzone.entity.AppointmentSlot;
import com.beautyzone.entity.Booking;
import com.beautyzone.entity.ServiceItem;
import com.beautyzone.service.BookingService;
import com.beautyzone.service.ReportService;
import com.beautyzone.service.ServiceCatalogService;
import com.beautyzone.service.SlotService;
import com.beautyzone.service.UserService;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** JSON endpoints used by the page scripts (live slots, live dashboard numbers) and available to API clients. */
@RestController
@RequestMapping("/api")
public class ApiController {

    private final ServiceCatalogService catalog;
    private final SlotService slots;
    private final ReportService reports;
    private final BookingService bookings;
    private final UserService users;

    public ApiController(ServiceCatalogService catalog, SlotService slots, ReportService reports,
                         BookingService bookings, UserService users) {
        this.catalog = catalog;
        this.slots = slots;
        this.reports = reports;
        this.bookings = bookings;
        this.users = users;
    }

    @GetMapping("/services")
    public List<ServiceItem> services(@RequestParam(defaultValue = "") String q,
                                      @RequestParam(defaultValue = "") String category,
                                      @RequestParam(required = false) BigDecimal maxPrice) {
        return catalog.search(q, category, maxPrice, true);
    }

    @GetMapping("/services/{id}")
    public ServiceItem service(@PathVariable Long id) {
        return catalog.get(id);
    }

    @GetMapping("/slots/available")
    public List<Map<String, Object>> availableSlots(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return slots.availableOn(date).stream().map(this::slotJson).toList();
    }

    @GetMapping("/admin/stats")
    public DashboardStats stats() {
        return reports.stats();
    }

    @GetMapping("/my/bookings")
    public List<Map<String, Object>> myBookings(Principal principal) {
        return bookings.forCustomer(users.getByEmail(principal.getName())).stream().map(this::bookingJson).toList();
    }

    private Map<String, Object> slotJson(AppointmentSlot s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("date", s.getSlotDate().toString());
        m.put("start", s.getStartTime().toString());
        m.put("end", s.getEndTime().toString());
        m.put("label", s.getTimeLabel());
        return m;
    }

    private Map<String, Object> bookingJson(Booking b) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", b.getId());
        m.put("reference", b.getBookingRef());
        m.put("service", b.getService().getName());
        m.put("date", b.getSlot().getSlotDate().toString());
        m.put("time", b.getSlot().getTimeLabel());
        m.put("status", b.getStatus().name());
        m.put("amount", b.getTotalAmount());
        return m;
    }
}
