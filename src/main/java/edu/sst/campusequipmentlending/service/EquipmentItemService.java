package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import edu.sst.campusequipmentlending.exception.ResourceNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EquipmentItemService {

	private final EquipmentItemRepository itemRepository;
	private final LendingDeskProfileRepository profileRepository;

	public EquipmentItemService(EquipmentItemRepository itemRepository,
			LendingDeskProfileRepository profileRepository) {
		this.itemRepository = itemRepository;
		this.profileRepository = profileRepository;
	}

	public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
		requireItemName(request.name());
		EquipmentItem item = new EquipmentItem();
		item.setName(request.name());
		item.setDescription(request.description());
		item.setTag(request.tag());
		item.setOwner(getProfile(request.ownerId()));
		return toResponse(itemRepository.save(item));
	}

	@Transactional(readOnly = true)
	public List<EquipmentItemResponse> findAll() {
		return itemRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public EquipmentItemResponse findById(Long id) {
		return toResponse(getItem(id));
	}

	public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
		EquipmentItem item = getItem(id);
		requireItemName(request.name());

		item.setName(request.name());
		item.setDescription(request.description());
		item.setTag(request.tag());
		item.setOwner(getProfile(request.ownerId()));
		return toResponse(itemRepository.save(item));
	}

	public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
		EquipmentItem item = getItem(id);

		if (request.isNameSupplied()) {
			requireItemName(request.getName());
			item.setName(request.getName());
		}
		if (request.isDescriptionSupplied()) {
			item.setDescription(request.getDescription());
		}
		if (request.isTagSupplied()) {
			item.setTag(request.getTag());
		}
		if (request.isOwnerIdSupplied()) {
			item.setOwner(getProfile(request.getOwnerId()));
		}

		return toResponse(itemRepository.save(item));
	}

	@Transactional(readOnly = true)
	public List<EquipmentItemResponse> searchByTag(String tag) {
		return itemRepository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
		getProfile(ownerId);
		return itemRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
	}

	private EquipmentItem getItem(Long id) {
		if (id == null) {
			throw new InvalidRequestException("listing id cannot be null");
		}
		return itemRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Equipment item not found: " + id));
	}

	private LendingDeskProfile getProfile(Long id) {
		if (id == null) {
			throw new InvalidRequestException("ownerId cannot be null");
		}
		return profileRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Lending desk profile not found: " + id));
	}

	private void requireItemName(String name) {
		if (name == null || name.isBlank()) {
			throw new InvalidRequestException("name cannot be null or blank");
		}
	}

	private EquipmentItemResponse toResponse(EquipmentItem item) {
		return new EquipmentItemResponse(
				item.getId(), item.getName(), item.getDescription(), List.copyOf(item.getTag()), item.getOwner().getId());
	}
}
