package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {

	@Query("select distinct item from EquipmentItem item where lower(item.tag) = lower(:tag)")
	List<EquipmentItem> findDistinctByTag(@Param("tag") String tag);

	List<EquipmentItem> findByOwner_Id(Long ownerId);
}
