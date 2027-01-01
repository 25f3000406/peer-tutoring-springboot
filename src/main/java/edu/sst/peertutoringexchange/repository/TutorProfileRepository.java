package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {
    Optional<TutorProfile> findByEmailIgnoreCase(String email);

    @Query(value = "select distinct e from TutorProfile e join e.tags t where lower(t) = lower(:tag)",
           countQuery = "select count(distinct e.id) from TutorProfile e join e.tags t where lower(t) = lower(:tag)")
    Page<TutorProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
