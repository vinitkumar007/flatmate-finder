package com.flatmate.controller;

import com.flatmate.exception.ApiException;
import com.flatmate.model.Listing;
import com.flatmate.model.Report;
import com.flatmate.model.User;
import com.flatmate.repository.ListingRepository;
import com.flatmate.repository.ReportRepository;
import com.flatmate.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ReportRepository reports;
    private final UserRepository users;
    private final ListingRepository listings;

    public AdminController(ReportRepository reports, UserRepository users, ListingRepository listings) {
        this.reports = reports;
        this.users = users;
        this.listings = listings;
    }

    @GetMapping("/reports")
    public List<Report> openReports() {
        return reports.findByResolvedFalseOrderByCreatedAtDesc();
    }

    @PostMapping("/reports/{id}/resolve")
    @Transactional
    public Map<String, String> resolve(@PathVariable Long id) {
        Report r = reports.findById(id).orElseThrow(() -> new ApiException(404, "Report nahi mili"));
        r.setResolved(true);
        return Map.of("message", "Report resolved");
    }

    @PostMapping("/ban/{userId}")
    @Transactional
    public Map<String, String> ban(@PathVariable Long userId) {
        User u = users.findById(userId).orElseThrow(() -> new ApiException(404, "User nahi mila"));
        if ("ADMIN".equals(u.getRole())) {
            throw new ApiException(400, "Admin ko ban nahi kar sakte");
        }
        u.setBanned(true);
        return Map.of("message", "User ban ho gaya");
    }

    @GetMapping("/listings/{id}")
    public Listing listing(@PathVariable Long id) {
        return listings.findById(id).orElseThrow(() -> new ApiException(404, "Listing nahi mili"));
    }

    @PostMapping("/listings/{id}/remove")
    @Transactional
    public Map<String, String> removeListing(@PathVariable Long id) {
        Listing l = listings.findById(id).orElseThrow(() -> new ApiException(404, "Listing nahi mili"));
        l.setStatus("REMOVED");
        return Map.of("message", "Listing hata di gayi");
    }
}
