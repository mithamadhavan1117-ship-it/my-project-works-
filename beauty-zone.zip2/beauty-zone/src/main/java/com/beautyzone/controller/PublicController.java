package com.beautyzone.controller;

import com.beautyzone.dto.DashboardStats;
import com.beautyzone.service.ReportService;
import com.beautyzone.service.ServiceCatalogService;
import com.beautyzone.service.SlotService;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublicController {

    private final ServiceCatalogService catalog;
    private final SlotService slots;
    private final ReportService reports;

    public PublicController(ServiceCatalogService catalog, SlotService slots, ReportService reports) {
        this.catalog = catalog;
        this.slots = slots;
        this.reports = reports;
    }

    @GetMapping("/")
    public String home(Model model) {
        DashboardStats stats = reports.stats();
        model.addAttribute("featured", catalog.featured());
        model.addAttribute("serviceCount", stats.getTotalServices());
        model.addAttribute("completedCount", stats.getCompleted());
        model.addAttribute("openSlots", stats.getOpenSlots());
        return "index";
    }

    @GetMapping("/services")
    public String services(@RequestParam(defaultValue = "") String q,
                           @RequestParam(defaultValue = "") String category,
                           @RequestParam(required = false) BigDecimal maxPrice,
                           @RequestParam(defaultValue = "false") boolean availableOnly,
                           Model model) {
        model.addAttribute("services", catalog.search(q, category, maxPrice, availableOnly));
        model.addAttribute("categories", catalog.categories());
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("availableOnly", availableOnly);
        return "services";
    }

    @GetMapping("/services/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("service", catalog.get(id));
        model.addAttribute("days", slots.upcoming(7));
        return "service-detail";
    }
}
