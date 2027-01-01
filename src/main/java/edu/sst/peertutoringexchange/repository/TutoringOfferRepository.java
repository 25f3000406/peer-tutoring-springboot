package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {
    Page<TutoringOffer> findByOwner_Id(Long ownerId, Pageable pageable);

    @Query(value = "select distinct e from TutoringOffer e join e.tags t where lower(t) = lower(:tag)",
           countQuery = "select count(distinct e.id) from TutoringOffer e join e.tags t where lower(t) = lower(:tag)")
    Page<TutoringOffer> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
