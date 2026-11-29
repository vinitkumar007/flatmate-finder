package com.flatmate.service;

import com.flatmate.dto.Connection;
import com.flatmate.dto.RequestView;
import com.flatmate.exception.ApiException;
import com.flatmate.model.MatchRequest;
import com.flatmate.model.Profile;
import com.flatmate.repository.BlockRepository;
import com.flatmate.repository.MatchRequestRepository;
import com.flatmate.repository.ProfileRepository;
import com.flatmate.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RequestService {

    private static final int MAX_PENDING = 20;

    private final MatchRequestRepository requests;
    private final ProfileRepository profiles;
    private final UserRepository users;
    private final BlockRepository blocks;

    public RequestService(MatchRequestRepository requests, ProfileRepository profiles,
                          UserRepository users, BlockRepository blocks) {
        this.requests = requests;
        this.profiles = profiles;
        this.users = users;
        this.blocks = blocks;
    }

    @Transactional
    public void send(Long me, Long receiverId) {
        if (me.equals(receiverId)) {
            throw new ApiException(400, "Khud ko request nahi bhej sakte");
        }
        if (profiles.findById(me).isEmpty()) {
            throw new ApiException(400, "Pehle apna profile complete karo");
        }

        users.findById(receiverId)
                .filter(u -> u.isVerified() && !u.isBanned())
                .orElseThrow(() -> new ApiException(404, "User nahi mila"));

        if (blocks.existsBetween(me, receiverId)) {
            throw new ApiException(403, "Ye action allowed nahi hai");
        }
        if (!requests.between(me, receiverId).isEmpty()) {
            throw new ApiException(409, "Request pehle se maujood hai");
        }
        if (requests.countBySenderIdAndStatus(me, "PENDING") >= MAX_PENDING) {
            throw new ApiException(429, "Bahut saari pending requests hain. Pehle unke jawab ka wait karo.");
        }

        MatchRequest r = new MatchRequest();
        r.setSenderId(me);
        r.setReceiverId(receiverId);
        requests.save(r);
    }

    public List<RequestView> incoming(Long me) {
        Optional<Profile> mine = profiles.findById(me);
        List<RequestView> out = new ArrayList<>();

        for (MatchRequest r : requests.findByReceiverIdAndStatus(me, "PENDING")) {
            if (blocks.existsBetween(me, r.getSenderId())) {
                continue;
            }
            profiles.findById(r.getSenderId()).ifPresent(p -> out.add(new RequestView(
                    r.getId(), p.getUserId(), p.getName(), p.getAge(), p.getArea(), p.getBudget(),
                    mine.map(m -> MatchService.score(m, p)).orElse(0))));
        }
        return out;
    }

    @Transactional
    public void respond(Long me, Long requestId, boolean accept) {
        MatchRequest r = requests.findById(requestId)
                .orElseThrow(() -> new ApiException(404, "Request nahi mili"));

        if (!r.getReceiverId().equals(me)) {
            throw new ApiException(404, "Request nahi mili");
        }
        if (!"PENDING".equals(r.getStatus())) {
            throw new ApiException(409, "Is request pe pehle hi jawab ho chuka hai");
        }
        r.setStatus(accept ? "ACCEPTED" : "REJECTED");
    }

    public List<Connection> connections(Long me) {
        List<Connection> out = new ArrayList<>();

        for (MatchRequest r : requests.findAccepted(me)) {
            Long other = r.getSenderId().equals(me) ? r.getReceiverId() : r.getSenderId();
            if (blocks.existsBetween(me, other)) {
                continue;
            }
            profiles.findById(other).ifPresent(p ->
                    out.add(new Connection(other, p.getName(), p.getPhone(), p.getArea())));
        }
        return out;
    }

    public boolean areConnected(Long a, Long b) {
        boolean accepted = requests.between(a, b).stream()
                .anyMatch(r -> "ACCEPTED".equals(r.getStatus()));
        return accepted && !blocks.existsBetween(a, b);
    }
}
