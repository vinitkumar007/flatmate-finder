package com.flatmate.controller;

import com.flatmate.dto.ListingRequest;
import com.flatmate.dto.ListingView;
import com.flatmate.security.AuthUser;
import com.flatmate.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ListingController {

    private final ListingService service;

    public ListingController(ListingService service) {
        this.service = service;
    }

    // ---------- Bina login ke sab dekh sakte hain ----------
    @GetMapping("/public/listings")
    public List<ListingView> search(@RequestParam(required = false) String city,
                                    @RequestParam(required = false) String area,
                                    @RequestParam(required = false) Integer maxRent,
                                    @RequestParam(required = false) String homeType,
                                    @RequestParam(defaultValue = "0") int page,
                                    @AuthenticationPrincipal AuthUser me) {
        return service.search(city, area, maxRent, homeType, page, viewer(me));
    }

    @GetMapping("/public/listings/{id}")
    public ListingView one(@PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
        return service.getPublic(id, viewer(me));
    }

    // ---------- Login zaroori ----------
    @GetMapping("/listings/mine")
    public List<ListingView> mine(@AuthenticationPrincipal AuthUser me) {
        return service.mine(me.id());
    }

    @PostMapping("/listings")
    public ListingView create(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody ListingRequest r) {
        return service.create(me.id(), r);
    }

    @PutMapping("/listings/{id}")
    public ListingView update(@AuthenticationPrincipal AuthUser me, @PathVariable Long id,
                              @Valid @RequestBody ListingRequest r) {
        return service.update(me.id(), id, r);
    }

    @DeleteMapping("/listings/{id}")
    public Map<String, String> remove(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        service.remove(me.id(), id);
        return Map.of("message", "Listing hata di gayi");
    }

    private static Long viewer(AuthUser me) {
        return me == null ? null : me.id();
    }
}