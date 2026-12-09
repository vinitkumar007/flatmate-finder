package com.flatmate.service;

import com.flatmate.dto.InterestView;
import com.flatmate.dto.SentInterestView;
import com.flatmate.exception.ApiException;
import com.flatmate.model.Listing;
import com.flatmate.model.ListingInterest;
import com.flatmate.model.MatchRequest;
import com.flatmate.model.Report;
import com.flatmate.repository.BlockRepository;
import com.flatmate.repository.ListingInterestRepository;
import com.flatmate.repository.ListingRepository;
import com.flatmate.repository.MatchRequestRepository;
import com.flatmate.repository.ProfileRepository;
import com.flatmate.repository.ReportRepository;
import com.flatmate.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ListingActionService {

    private static final int MAX_PENDING = 20;

    private final ListingRepository listings;
    private final ListingInterestRepository interests;
    private final ProfileRepository profiles;
    private final UserRepository users;
    private final MatchRequestRepository requests;
    private final BlockRepository blocks;
    private final ReportRepository reports;

    public ListingActionService(ListingRepository listings, ListingInterestRepository interests,
                                ProfileRepository profiles, UserRepository users,
                                MatchRequestRepository requests, BlockRepository blocks,
                                ReportRepository reports) {
        this.listings = listings;
        this.interests = interests;
        this.profiles = profiles;
        this.users = users;
        this.requests = requests;
        this.blocks = blocks;
        this.reports = reports;
    }

    @Transactional
    public void send(Long me, Long listingId) {
        Listing l = activeListing(listingId);
        Long owner = l.getOwnerId();

        if (owner.equals(me)) {
            throw new ApiException(400, "Apni hi listing me interest nahi bhej sakte");
        }
        if (profiles.findById(me).isEmpty()) {
            throw new ApiException(400, "Pehle apna profile complete karo");
        }
        users.findById(owner)
                .filter(u -> u.isVerified() && !u.isBanned())
                .orElseThrow(() -> new ApiException(404, "Listing nahi mili"));

        if (blocks.existsBetween(me, owner)) {
            throw new ApiException(404, "Listing nahi mili");
        }
        if (interests.existsByListingIdAndSeekerId(listingId, me)) {
            throw new ApiException(409, "Aap pehle hi interest bhej chuke hain");
        }
        if (interests.countBySeekerIdAndStatus(me, "PENDING") >= MAX_PENDING) {
            throw new ApiException(429, "Bahut saare pending interests hain. Pehle unke jawab ka wait karo.");
        }

        ListingInterest i = new ListingInterest();
        i.setListingId(listingId);
        i.setSeekerId(me);
        i.setOwnerId(owner);
        interests.save(i);
    }
        public List<InterestView> incoming(Long me) {
        List<InterestView> out = new ArrayList<>();

        for (ListingInterest i : interests.findByOwnerIdAndStatusOrderByIdDesc(me, "PENDING")) {
            if (blocks.existsBetween(me, i.getSeekerId())) {
                continue;
            }
            String title = listings.findById(i.getListingId()).map(Listing::getTitle).orElse("Listing");
            profiles.findById(i.getSeekerId()).ifPresent(p -> out.add(new InterestView(
                    i.getId(), i.getListingId(), title, p.getUserId(),
                    p.getName(), p.getAge(), p.getOccupation())));
        }
        return out;
    }

    public List<SentInterestView> sent(Long me) {
        List<SentInterestView> out = new ArrayList<>();

        for (ListingInterest i : interests.findBySeekerIdOrderByIdDesc(me)) {
            String title = listings.findById(i.getListingId())
                    .filter(l -> "ACTIVE".equals(l.getStatus()))
                    .map(Listing::getTitle)
                    .orElse("Listing hata di gayi");
            out.add(new SentInterestView(i.getId(), i.getListingId(), title, i.getStatus()));
        }
        return out;
    }
        @Transactional
    public void respond(Long me, Long interestId, boolean accept) {
        ListingInterest i = interests.findById(interestId)
                .orElseThrow(() -> new ApiException(404, "Interest nahi mila"));

        if (!i.getOwnerId().equals(me)) {
            throw new ApiException(404, "Interest nahi mila");
        }
        if (!"PENDING".equals(i.getStatus())) {
            throw new ApiException(409, "Is interest pe pehle hi jawab ho chuka hai");
        }

        if (!accept) {
            i.setStatus("REJECTED");
            return;
        }
        if (blocks.existsBetween(me, i.getSeekerId())) {
            throw new ApiException(404, "Interest nahi mila");
        }
        i.setStatus("ACCEPTED");
        connect(i.getSeekerId(), me);
    }

    private void connect(Long seeker, Long owner) {
        List<MatchRequest> existing = requests.between(seeker, owner);
        if (existing.isEmpty()) {
            MatchRequest r = new MatchRequest();
            r.setSenderId(seeker);
            r.setReceiverId(owner);
            r.setStatus("ACCEPTED");
            requests.save(r);
            return;
        }
        for (MatchRequest r : existing) {
            r.setStatus("ACCEPTED");
        }
    }
        @Transactional
    public void reportListing(Long me, Long listingId, String reason) {
        Listing l = activeListing(listingId);

        if (l.getOwnerId().equals(me)) {
            throw new ApiException(400, "Apni hi listing ko report nahi kar sakte");
        }
        if (reports.existsByReporterIdAndListingId(me, listingId)) {
            return;
        }

        Report r = new Report();
        r.setReporterId(me);
        r.setReportedId(l.getOwnerId());
        r.setListingId(listingId);
        r.setReason(reason.trim());
        reports.save(r);
    }

    private Listing activeListing(Long id) {
        return listings.findById(id)
                .filter(x -> "ACTIVE".equals(x.getStatus()))
                .orElseThrow(() -> new ApiException(404, "Listing nahi mili"));
    }
}