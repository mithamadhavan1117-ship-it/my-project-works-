package com.beautyzone.controller;

import com.beautyzone.dto.CustomerAdminDto;
import com.beautyzone.entity.User;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.repository.BookingRepository;
import com.beautyzone.service.UserService;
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
@RequestMapping("/admin/customers")
public class AdminCustomerController {

    private final UserService users;
    private final BookingRepository bookings;

    public AdminCustomerController(UserService users, BookingRepository bookings) {
        this.users = users;
        this.bookings = bookings;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("customers", users.searchCustomers(q));
        model.addAttribute("q", q);
        return "admin/customers";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("customer", new CustomerAdminDto());
        return "admin/customer-form";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        User u = users.getCustomer(id);
        model.addAttribute("customer", u);
        model.addAttribute("bookings", bookings.findByCustomerOrderByCreatedAtDesc(u));
        return "admin/customer-view";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("customer", users.toDto(users.getCustomer(id)));
        return "admin/customer-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("customer") CustomerAdminDto dto, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/customer-form";
        }
        try {
            users.saveCustomer(dto);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "admin/customer-form";
        }
        redirect.addFlashAttribute("success", "Customer " + (dto.getId() == null ? "added." : "updated."));
        return "redirect:/admin/customers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        users.deleteCustomer(id);
        redirect.addFlashAttribute("success", "Customer deleted.");
        return "redirect:/admin/customers";
    }
}
