package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record EquipmentItemReplaceRequest(
		@NotBlank @Size(min = 2, max = 100) String name,
		@NotBlank @Size(min = 5, max = 1000) String description,
		@NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tag,
		@NotNull @Positive Long ownerId) {

	public EquipmentItemReplaceRequest {
		name = RequestValues.trim(name);
		description = RequestValues.trim(description);
		tag = RequestValues.trimTags(tag);
	}
}
