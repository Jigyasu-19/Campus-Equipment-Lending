package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.DuplicateContactEmailException;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import edu.sst.campusequipmentlending.exception.ResourceNotFoundException;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LendingDeskProfileService {

	private final LendingDeskProfileRepository profileRepository;

	public LendingDeskProfileService(LendingDeskProfileRepository profileRepository) {
		this.profileRepository = profileRepository;
	}

	public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
		requireProfileIdentity(request.name(), request.email());
		ensureEmailAvailable(request.email(), null);

		LendingDeskProfile profile = new LendingDeskProfile();
		profile.setName(request.name());
		profile.setEmail(request.email());
		profile.setDescription(request.description());
		profile.setTag(request.tag());
		return toResponse(profileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<LendingDeskProfileResponse> findAll() {
		return profileRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public LendingDeskProfileResponse findById(Long id) {
		return toResponse(getProfile(id));
	}

	public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
		LendingDeskProfile profile = getProfile(id);
		requireProfileIdentity(request.name(), request.email());
		ensureEmailAvailable(request.email(), id);

		profile.setName(request.name());
		profile.setEmail(request.email());
		profile.setDescription(request.description());
		profile.setTag(request.tag());
		return toResponse(profileRepository.save(profile));
	}

	public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
		LendingDeskProfile profile = getProfile(id);

		if (request.isNameSupplied()) {
			if (isBlank(request.getName())) {
				throw new InvalidRequestException("name cannot be null or blank");
			}
			profile.setName(request.getName());
		}
		if (request.isEmailSupplied()) {
			requireNonBlank(request.getEmail(), "email");
			ensureEmailAvailable(request.getEmail(), id);
			profile.setEmail(request.getEmail());
		}
		if (request.isDescriptionSupplied()) {
			profile.setDescription(request.getDescription());
		}
		if (request.isTagSupplied()) {
			profile.setTag(request.getTag());
		}

		return toResponse(profileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<LendingDeskProfileResponse> searchByTag(String tag) {
		return profileRepository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
	}

	private LendingDeskProfile getProfile(Long id) {
		if (id == null) {
			throw new InvalidRequestException("profile id cannot be null");
		}
		return profileRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Lending desk profile not found: " + id));
	}

	private void ensureEmailAvailable(String email, Long currentProfileId) {
		profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
			if (!existing.getId().equals(currentProfileId)) {
				throw new DuplicateContactEmailException(email);
			}
		});
	}

	private void requireProfileIdentity(String name, String email) {
		requireNonBlank(name, "name");
		requireNonBlank(email, "email");
	}

	private void requireNonBlank(String value, String field) {
		if (isBlank(value)) {
			throw new InvalidRequestException(field + " cannot be null or blank");
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
		return new LendingDeskProfileResponse(
				profile.getId(), profile.getName(), profile.getEmail(), profile.getDescription(), List.copyOf(profile.getTag()));
	}
}
