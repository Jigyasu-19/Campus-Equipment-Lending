package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {

	@Query(value = "select distinct item from EquipmentItem item join item.tag tag where lower(tag) = lower(:tag)",
			countQuery = "select count(distinct item.id) from EquipmentItem item join item.tag tag where lower(tag) = lower(:tag)")
	Page<EquipmentItem> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

	@Query("select count(distinct item.id) from EquipmentItem item join item.tag tag where lower(tag) = lower(:tag)")
	long countDistinctByTag(@Param("tag") String tag);

	Page<EquipmentItem> findByOwner_Id(Long ownerId, Pageable pageable);

	long countByOwner_Id(Long ownerId);
}
