package com.flatmate.controller;

import com.flatmate.dto.InterestView;
import com.flatmate.dto.ReportRequest;
import com.flatmate.dto.SentInterestView;
import com.flatmate.security.AuthUser;
import com.flatmate.service.ListingActionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/listings")
public class ListingActionController {

    private final ListingActionService service;

    public ListingActionController(ListingActionService service) {
        this.service = service;
    }

    @PostMapping("/{id}/interest")
    public Map<String, String> interest(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        service.send(me.id(), id);
        return Map.of("message", "Interest bhej diya gaya. Owner accept karega to aap chat kar paoge.");
    }

    @PostMapping("/{id}/report")
    public Map<String, String> report(@AuthenticationPrincipal AuthUser me, @PathVariable Long id,
                                      @Valid @RequestBody ReportRequest r) {
        service.reportListing(me.id(), id, r.reason());
        return Map.of("message", "Report bhej di gayi. Admin check karega.");
    }

    @GetMapping("/interests/incoming")
    public List<InterestView> incoming(@AuthenticationPrincipal AuthUser me) {
        return service.incoming(me.id());
    }

    @GetMapping("/interests/sent")
    public List<SentInterestView> sent(@AuthenticationPrincipal AuthUser me) {
        return service.sent(me.id());
    }

    @PostMapping("/interests/{id}/accept")
    public Map<String, String> accept(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        service.respond(me.id(), id, true);
        return Map.of("message", "Interest accept ho gaya. Ab dono chat kar sakte hain.");
    }

    @PostMapping("/interests/{id}/reject")
    public Map<String, String> reject(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        service.respond(me.id(), id, false);
        return Map.of("message", "Interest reject ho gaya.");
    }
}