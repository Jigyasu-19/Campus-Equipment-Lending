package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record LendingDeskProfileReplaceRequest(
		@NotBlank @Size(min = 2, max = 100) String name,
		@NotBlank @Email @Pattern(regexp = "[^\\s@]+@[^\\s@]+") @Size(max = 254) String email,
		@NotBlank @Size(min = 5, max = 1000) String description,
		@NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tag) {

	public LendingDeskProfileReplaceRequest {
		name = RequestValues.trim(name);
		email = RequestValues.trim(email);
		description = RequestValues.trim(description);
		tag = RequestValues.trimTags(tag);
	}
}
