package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPageResponse;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.EquipmentItemNotFoundException;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.data.domain.Page;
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
	public EquipmentItemPageResponse findAll(int page, int size) {
		return toPageResponse(DatabasePages.fetch(page, size, itemRepository::count, itemRepository::findAll));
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
	public EquipmentItemPageResponse searchByTag(String tag, int page, int size) {
		return toPageResponse(DatabasePages.fetch(page, size, () -> itemRepository.countDistinctByTag(tag),
				pageable -> itemRepository.findDistinctByTag(tag, pageable)));
	}

	@Transactional(readOnly = true)
	public EquipmentItemPageResponse findByOwnerId(Long ownerId, int page, int size) {
		getProfile(ownerId);
		return toPageResponse(DatabasePages.fetch(page, size, () -> itemRepository.countByOwner_Id(ownerId),
				pageable -> itemRepository.findByOwner_Id(ownerId, pageable)));
	}

	private EquipmentItemPageResponse toPageResponse(Page<EquipmentItem> page) {
		return new EquipmentItemPageResponse(page.getContent().stream().map(this::toResponse).toList(),
				page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
				page.isFirst(), (long) page.getNumber() + 1 >= page.getTotalPages());
	}

	private EquipmentItem getItem(Long id) {
		if (id == null || id <= 0) {
			throw new InvalidRequestException("listing id must be positive");
		}
		return itemRepository.findById(id)
				.orElseThrow(() -> new EquipmentItemNotFoundException(id));
	}

	private LendingDeskProfile getProfile(Long id) {
		if (id == null || id <= 0) {
			throw new InvalidRequestException("ownerId must be positive");
		}
		return profileRepository.findById(id)
				.orElseThrow(() -> new LendingDeskProfileNotFoundException(id));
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
