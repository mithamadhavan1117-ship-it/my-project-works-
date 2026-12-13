package com.beautyzone.controller;

import com.beautyzone.dto.BookingDto;
import com.beautyzone.dto.ProfileDto;
import com.beautyzone.entity.Booking;
import com.beautyzone.entity.User;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.service.BookingService;
import com.beautyzone.service.PaymentService;
import com.beautyzone.service.ServiceCatalogService;
import com.beautyzone.service.UserService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final BookingService bookings;
    private final ServiceCatalogService catalog;
    private final UserService users;
    private final PaymentService payments;

    public CustomerController(BookingService bookings, ServiceCatalogService catalog,
                              UserService users, PaymentService payments) {
        this.bookings = bookings;
        this.catalog = catalog;
        this.users = users;
        this.payments = payments;
    }

    // ---------- booking history ----------

    @GetMapping("/bookings")
    public String history(Principal principal, Model model) {
        User me = users.getByEmail(principal.getName());
        List<Booking> list = bookings.forCustomer(me);
        Map<Long, String> paymentStatus = new HashMap<>();
        for (Booking b : list) {
            paymentStatus.put(b.getId(), payments.statusFor(b));
        }
        model.addAttribute("bookings", list);
        model.addAttribute("paymentStatus", paymentStatus);
        return "customer/bookings";
    }

    // ---------- new booking ----------

    @GetMapping("/bookings/new")
    public String newBooking(@RequestParam(required = false) Long serviceId, Model model) {
        BookingDto dto = new BookingDto();
        dto.setServiceId(serviceId);
        model.addAttribute("bookingDto", dto);
        prepareForm(model);
        return "customer/booking-form";
    }

    @PostMapping("/bookings")
    public String create(@Valid @ModelAttribute("bookingDto") BookingDto dto, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model);
            return "customer/booking-form";
        }
        try {
            Booking b = bookings.create(users.getByEmail(principal.getName()),
                    dto.getServiceId(), dto.getSlotId(), dto.getNotes());
            redirect.addFlashAttribute("success", "Request received! We will confirm your appointment shortly.");
            return "redirect:/customer/bookings/" + b.getId() + "/confirmation";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            dto.setSlotId(null);
            prepareForm(model);
            return "customer/booking-form";
        }
    }

    private void prepareForm(Model model) {
        model.addAttribute("services", catalog.findAvailable());
        model.addAttribute("minDate", LocalDate.now());
        model.addAttribute("maxDate", LocalDate.now().plusDays(90));
    }

    @GetMapping("/bookings/{id}/confirmation")
    public String confirmation(@PathVariable Long id, Principal principal, Model model) {
        Booking b = bookings.getOwned(id, principal.getName());
        model.addAttribute("booking", b);
        model.addAttribute("paymentStatus", payments.statusFor(b));
        return "customer/confirmation";
    }

    // ---------- update / cancel ----------

    @GetMapping("/bookings/{id}/edit")
    public String edit(@PathVariable Long id, Principal principal, Model model) {
        Booking b = bookings.getOwned(id, principal.getName());
        if (!b.getStatus().isActive()) {
            throw new BusinessException("Only pending or confirmed bookings can be updated.");
        }
        model.addAttribute("booking", b);
        model.addAttribute("minDate", LocalDate.now());
        model.addAttribute("maxDate", LocalDate.now().plusDays(90));
        return "customer/booking-edit";
    }

    @PostMapping("/bookings/{id}/update")
    public String update(@PathVariable Long id,
                         @RequestParam(required = false) Long slotId,
                         @RequestParam(required = false) String notes,
                         Principal principal, RedirectAttributes redirect) {
        if (notes != null && notes.length() > 500) {
            throw new BusinessException("Notes can be at most 500 characters.");
        }
        Booking b = bookings.customerUpdate(id, principal.getName(), slotId, notes);
        redirect.addFlashAttribute("success", b.getStatus().name().equals("PENDING")
                ? "Booking updated. It is pending confirmation."
                : "Booking updated.");
        return "redirect:/customer/bookings/" + id + "/confirmation";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        bookings.customerCancel(id, principal.getName());
        redirect.addFlashAttribute("success", "Your booking has been cancelled and the slot released.");
        return "redirect:/customer/bookings";
    }

    // ---------- profile ----------

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        User me = users.getByEmail(principal.getName());
        model.addAttribute("profileDto", users.toProfile(me));
        model.addAttribute("me", me);
        return "customer/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@Valid @ModelAttribute("profileDto") ProfileDto dto, BindingResult result,
                              Principal principal, Model model, RedirectAttributes redirect) {
        User me = users.getByEmail(principal.getName());
        model.addAttribute("me", me);
        if (dto.getNewPassword() != null && !dto.getNewPassword().isBlank()
                && !dto.getNewPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        if (result.hasErrors()) {
            return "customer/profile";
        }
        try {
            users.updateProfile(principal.getName(), dto);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "customer/profile";
        }
        redirect.addFlashAttribute("success", "Your profile has been updated.");
        return "redirect:/customer/profile";
    }
}
