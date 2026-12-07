package com.flatmate.service;

import com.flatmate.dto.ListingRequest;
import com.flatmate.dto.ListingView;
import com.flatmate.exception.ApiException;
import com.flatmate.model.Listing;
import com.flatmate.repository.ListingRepository;
import com.flatmate.repository.ProfileRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class ListingService {

    private static final int MAX_ACTIVE = 5;
    private static final int PAGE_SIZE = 20;
    private static final Set<String> HOME_TYPES =
            Set.of("ROOM", "ONE_RK", "ONE_BHK", "TWO_BHK", "THREE_BHK_PLUS", "PG");

    private final ListingRepository listings;
    private final ProfileRepository profiles;

    public ListingService(ListingRepository listings, ProfileRepository profiles) {
        this.listings = listings;
        this.profiles = profiles;
    }

    public List<ListingView> search(String city, String area, Integer maxRent, String homeType,
                                    int page, Long viewerId) {
        String c = city == null ? "" : city.trim().toLowerCase();
        String a = area == null ? "" : area.trim().toLowerCase();
        int max = (maxRent == null || maxRent <= 0) ? Integer.MAX_VALUE : maxRent;
        String t = (homeType != null && HOME_TYPES.contains(homeType)) ? homeType : "";
        int p = Math.max(0, Math.min(page, 100));

        List<ListingView> out = new ArrayList<>();
        for (Listing l : listings.search(c, a, max, t, PageRequest.of(p, PAGE_SIZE))) {
            out.add(view(l, viewerId));
        }
        return out;
    }