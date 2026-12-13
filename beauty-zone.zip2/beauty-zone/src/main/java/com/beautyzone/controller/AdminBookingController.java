package com.beautyzone.controller;

import com.beautyzone.entity.Booking;
import com.beautyzone.entity.BookingStatus;
import com.beautyzone.service.BookingService;
import com.beautyzone.service.PaymentService;
import com.beautyzone.service.ServiceCatalogService;
import com.beautyzone.service.SlotService;
import com.beautyzone.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/bookings")
public class AdminBookingController {

    private final BookingService bookings;
    private final UserService users;
    private final ServiceCatalogService catalog;
    private final SlotService slots;
    private final PaymentService payments;

    public AdminBookingController(BookingService bookings, UserService users, ServiceCatalogService catalog,
                                  SlotService slots, PaymentService payments) {
        this.bookings = bookings;
        this.users = users;
        this.catalog = catalog;
        this.slots = slots;
        this.payments = payments;
    }

    @GetMapping
    public String list(@RequestParam(required = false) BookingStatus status, Model model) {
        model.addAttribute("bookings", bookings.list(status));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("selected", status);
        return "admin/bookings";
    }

    @GetMapping("/{id:[0-9]+}")
    public String view(@PathVariable Long id, Model model) {
        Booking b = bookings.get(id);
        model.addAttribute("booking", b);
        model.addAttribute("payments", payments.forBooking(b));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("openSlots", slots.openUpcoming());
        return "admin/booking-view";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("customers", users.allCustomers());
        model.addAttribute("services", catalog.findAvailable());
        model.addAttribute("openSlots", slots.openUpcoming());
        return "admin/booking-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam Long customerId, @RequestParam Long serviceId,
                       @RequestParam Long slotId, @RequestParam(required = false) String notes,
                       RedirectAttributes redirect) {
        Booking b = bookings.adminCreate(users.getCustomer(customerId), serviceId, slotId, notes);
        redirect.addFlashAttribute("success", "Booking " + b.getBookingRef() + " created and confirmed.");
        return "redirect:/admin/bookings/" + b.getId();
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, @RequestParam(required = false) String remark,
                          @RequestParam(defaultValue = "list") String from, RedirectAttributes redirect) {
        Booking b = bookings.updateStatus(id, BookingStatus.CONFIRMED, remark);
        redirect.addFlashAttribute("success", "Booking " + b.getBookingRef() + " approved.");
        return back(id, from);
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String remark,
                         @RequestParam(defaultValue = "list") String from, RedirectAttributes redirect) {
        Booking b = bookings.updateStatus(id, BookingStatus.REJECTED, remark);
        redirect.addFlashAttribute("success", "Booking " + b.getBookingRef() + " rejected and its slot released.");
        return back(id, from);
    }

    @PostMapping("/{id}/status")
    public String status(@PathVariable Long id, @RequestParam BookingStatus status,
                         @RequestParam(required = false) String remark,
                         @RequestParam(defaultValue = "list") String from, RedirectAttributes redirect) {
        Booking b = bookings.updateStatus(id, status, remark);
        redirect.addFlashAttribute("success", "Booking " + b.getBookingRef() + " is now " + b.getStatus().getLabel() + ".");
        return back(id, from);
    }

    @PostMapping("/{id}/reschedule")
    public String reschedule(@PathVariable Long id, @RequestParam Long slotId, RedirectAttributes redirect) {
        Booking b = bookings.adminReschedule(id, slotId);
        redirect.addFlashAttribute("success", "Booking moved to " + b.getSlot().getDateLabel()
                + ", " + b.getSlot().getTimeLabel() + ".");
        return "redirect:/admin/bookings/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        bookings.delete(id);
        redirect.addFlashAttribute("success", "Booking deleted.");
        return "redirect:/admin/bookings";
    }

    private String back(Long id, String from) {
        if ("view".equals(from)) return "redirect:/admin/bookings/" + id;
        if ("dashboard".equals(from)) return "redirect:/admin/dashboard";
        return "redirect:/admin/bookings";
    }
}
