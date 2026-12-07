package com.flatmate.repository;

import com.flatmate.model.Listing;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    long countByOwnerIdAndStatus(Long ownerId, String status);

    List<Listing> findByOwnerIdAndStatusOrderByIdDesc(Long ownerId, String status);

    @Query("select l from Listing l where l.status = 'ACTIVE' "
            + "and (:city = '' or l.city = :city) "
            + "and (:area = '' or l.area = :area) "
            + "and l.rent <= :maxRent "
            + "and (:homeType = '' or l.homeType = :homeType) "
            + "order by l.id desc")
    List<Listing> search(@Param("city") String city, @Param("area") String area,
                         @Param("maxRent") int maxRent, @Param("homeType") String homeType,
                         Pageable page);
}