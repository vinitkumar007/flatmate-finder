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
        public ListingView getPublic(Long id, Long viewerId) {
        Listing l = listings.findById(id)
                .filter(x -> "ACTIVE".equals(x.getStatus()))
                .orElseThrow(() -> new ApiException(404, "Listing nahi mili"));
        return view(l, viewerId);
    }

    public List<ListingView> mine(Long me) {
        List<ListingView> out = new ArrayList<>();
        for (Listing l : listings.findByOwnerIdAndStatusOrderByIdDesc(me, "ACTIVE")) {
            out.add(view(l, me));
        }
        return out;
    }

    @Transactional
    public ListingView create(Long me, ListingRequest r) {
        if (profiles.findById(me).isEmpty()) {
            throw new ApiException(400, "Pehle apna profile complete karo");
        }
        if (listings.countByOwnerIdAndStatus(me, "ACTIVE") >= MAX_ACTIVE) {
            throw new ApiException(429, "Aap zyada se zyada " + MAX_ACTIVE + " listings rakh sakte hain");
        }

        Listing l = new Listing();
        l.setOwnerId(me);
        apply(l, r);
        return view(listings.save(l), me);
    }
        @Transactional
    public ListingView update(Long me, Long id, ListingRequest r) {
        Listing l = ownedActive(me, id);
        apply(l, r);
        return view(l, me);
    }

    @Transactional
    public void remove(Long me, Long id) {
        Listing l = ownedActive(me, id);
        l.setStatus("REMOVED");
    }

    private Listing ownedActive(Long me, Long id) {
        Listing l = listings.findById(id)
                .orElseThrow(() -> new ApiException(404, "Listing nahi mili"));
        if (!l.getOwnerId().equals(me) || !"ACTIVE".equals(l.getStatus())) {
            throw new ApiException(404, "Listing nahi mili");
        }
        return l;
    }

    private void apply(Listing l, ListingRequest r) {
        l.setTitle(r.title().trim());
        l.setDescription(r.description().trim());
        l.setHomeType(r.homeType());
        l.setCity(r.city().trim().toLowerCase());
        l.setArea(r.area().trim().toLowerCase());
        l.setRent(r.rent());
        l.setDeposit(r.deposit());
        l.setFurnishing(r.furnishing());
        l.setAvailableFrom(r.availableFrom());
        l.setGenderPref(r.genderPref());
        l.setOwnerDeclared(true);
    }

    private ListingView view(Listing l, Long viewerId) {
        boolean mine = viewerId != null && viewerId.equals(l.getOwnerId());
        return new ListingView(l.getId(), l.getTitle(), l.getDescription(), l.getHomeType(),
                l.getCity(), l.getArea(), l.getRent(), l.getDeposit(), l.getFurnishing(),
                l.getAvailableFrom(), l.getGenderPref(), l.getCreatedAt(), mine);
    }
}