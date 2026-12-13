package com.beautyzone.controller;

import com.beautyzone.entity.AppointmentSlot;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.service.SlotService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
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
@RequestMapping("/admin/slots")
public class AdminSlotController {

    private final SlotService slots;

    public AdminSlotController(SlotService slots) {
        this.slots = slots;
    }

    @GetMapping
    public String list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                       Model model) {
        model.addAttribute("slots", slots.adminList(date));
        model.addAttribute("date", date);
        model.addAttribute("today", LocalDate.now());
        return "admin/slots";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("slot", new AppointmentSlot());
        return "admin/slot-form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("slot", slots.get(id));
        return "admin/slot-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("slot") AppointmentSlot slot, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/slot-form";
        }
        boolean isNew = slot.getId() == null;
        try {
            slots.save(slot);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "admin/slot-form";
        }
        redirect.addFlashAttribute("success", "Slot " + (isNew ? "added." : "updated."));
        return "redirect:/admin/slots";
    }

    @PostMapping("/generate")
    public String generate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                           @RequestParam String times,
                           @RequestParam(defaultValue = "120") int minutes,
                           RedirectAttributes redirect) {
        int created = slots.generate(from, to, times, minutes);
        redirect.addFlashAttribute("success", created + " new slot(s) created.");
        return "redirect:/admin/slots";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirect) {
        AppointmentSlot s = slots.toggle(id);
        redirect.addFlashAttribute("success", "Slot is now " + (s.isAvailable() ? "open for booking." : "closed."));
        return "redirect:/admin/slots";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        slots.delete(id);
        redirect.addFlashAttribute("success", "Slot deleted.");
        return "redirect:/admin/slots";
    }
}
