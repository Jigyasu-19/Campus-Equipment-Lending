package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {

	Optional<LendingDeskProfile> findByEmailIgnoreCase(String email);

	@Query(value = "select distinct profile from LendingDeskProfile profile join profile.tag tag where lower(tag) = lower(:tag)",
			countQuery = "select count(distinct profile.id) from LendingDeskProfile profile join profile.tag tag where lower(tag) = lower(:tag)")
	Page<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

	@Query("select count(distinct profile.id) from LendingDeskProfile profile join profile.tag tag where lower(tag) = lower(:tag)")
	long countDistinctByTag(@Param("tag") String tag);
}
