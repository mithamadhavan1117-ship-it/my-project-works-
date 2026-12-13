package com.beautyzone.controller;

import com.beautyzone.dto.PaymentDto;
import com.beautyzone.entity.Booking;
import com.beautyzone.entity.PaymentMethod;
import com.beautyzone.entity.PaymentStatus;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.service.BookingService;
import com.beautyzone.service.PaymentService;
import jakarta.validation.Valid;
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
@RequestMapping("/admin/payments")
public class AdminPaymentController {

    private final PaymentService payments;
    private final BookingService bookings;

    public AdminPaymentController(PaymentService payments, BookingService bookings) {
        this.payments = payments;
        this.bookings = bookings;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("payments", payments.list());
        model.addAttribute("collected", payments.totalCollected());
        return "admin/payments";
    }

    @GetMapping("/new")
    public String create(@RequestParam(required = false) Long bookingId, Model model) {
        PaymentDto dto = new PaymentDto();
        if (bookingId != null) {
            Booking b = bookings.get(bookingId);
            dto.setBookingId(b.getId());
            dto.setAmount(b.getTotalAmount());
        }
        model.addAttribute("payment", dto);
        prepare(model);
        return "admin/payment-form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("payment", payments.toDto(payments.get(id)));
        prepare(model);
        return "admin/payment-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("payment") PaymentDto dto, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepare(model);
            return "admin/payment-form";
        }
        try {
            payments.save(dto);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            prepare(model);
            return "admin/payment-form";
        }
        redirect.addFlashAttribute("success", "Payment " + (dto.getId() == null ? "recorded." : "updated."));
        return "redirect:/admin/payments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        payments.delete(id);
        redirect.addFlashAttribute("success", "Payment deleted.");
        return "redirect:/admin/payments";
    }

    private void prepare(Model model) {
        model.addAttribute("bookings", bookings.list(null));
        model.addAttribute("methods", PaymentMethod.values());
        model.addAttribute("statuses", PaymentStatus.values());
    }
}
