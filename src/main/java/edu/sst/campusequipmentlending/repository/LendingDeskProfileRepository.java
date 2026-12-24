package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {

	Optional<LendingDeskProfile> findByEmailIgnoreCase(String email);

	@Query("select distinct profile from LendingDeskProfile profile join profile.tag tag where lower(tag) = lower(:tag)")
	List<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag);
}
