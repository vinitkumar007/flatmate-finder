package com.flatmate.repository;

import com.flatmate.model.ListingInterest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingInterestRepository extends JpaRepository<ListingInterest, Long> {

    boolean existsByListingIdAndSeekerId(Long listingId, Long seekerId);

    long countBySeekerIdAndStatus(Long seekerId, String status);

    List<ListingInterest> findByOwnerIdAndStatusOrderByIdDesc(Long ownerId, String status);

    List<ListingInterest> findBySeekerIdOrderByIdDesc(Long seekerId);
}