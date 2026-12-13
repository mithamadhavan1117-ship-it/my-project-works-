package com.beautyzone.controller;

import com.beautyzone.entity.ServiceItem;
import com.beautyzone.exception.BusinessException;
import com.beautyzone.service.ServiceCatalogService;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/services")
public class AdminServiceController {

    private final ServiceCatalogService catalog;

    public AdminServiceController(ServiceCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("services", catalog.findAll());
        return "admin/services";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("service", new ServiceItem());
        return "admin/service-form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("service", catalog.get(id));
        return "admin/service-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("service") ServiceItem service, BindingResult result,
                       @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/service-form";
        }
        boolean isNew = service.getId() == null;
        try {
            catalog.save(service, imageFile);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "admin/service-form";
        }
        redirect.addFlashAttribute("success", "\"" + service.getName() + "\" was " + (isNew ? "added." : "updated."));
        return "redirect:/admin/services";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirect) {
        ServiceItem s = catalog.toggleAvailability(id);
        redirect.addFlashAttribute("success", "\"" + s.getName() + "\" is now "
                + (s.isAvailable() ? "available." : "unavailable."));
        return "redirect:/admin/services";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        catalog.delete(id);
        redirect.addFlashAttribute("success", "Service deleted.");
        return "redirect:/admin/services";
    }
}
