package com.beautyzone.controller;

import com.beautyzone.dto.DashboardStats;
import com.beautyzone.entity.Booking;
import com.beautyzone.entity.BookingStatus;
import com.beautyzone.service.ReportService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final ReportService reports;

    public AdminDashboardController(ReportService reports) {
        this.reports = reports;
    }

    @GetMapping({"", "/"})
    public String root() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        DashboardStats stats = reports.stats();
        model.addAttribute("stats", stats);
        model.addAttribute("recent", reports.recentBookings());
        return "admin/dashboard";
    }

    @GetMapping("/reports")
    public String report(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                         @RequestParam(required = false) BookingStatus status,
                         Model model) {
        LocalDate start = from != null ? from : LocalDate.now().withDayOfMonth(1);
        LocalDate end = to != null ? to : start.plusMonths(1).minusDays(1);
        List<Booking> rows = reports.report(start, end, status);
        model.addAttribute("rows", rows);
        model.addAttribute("summary", reports.summarize(rows));
        model.addAttribute("from", start);
        model.addAttribute("to", end);
        model.addAttribute("status", status);
        model.addAttribute("statuses", BookingStatus.values());
        return "admin/reports";
    }

    @GetMapping("/reports/export")
    public ResponseEntity<byte[]> export(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) BookingStatus status) {
        String csv = "\uFEFF" + reports.toCsv(reports.report(from, to, status));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bookings-" + from + "-to-" + to + ".csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
