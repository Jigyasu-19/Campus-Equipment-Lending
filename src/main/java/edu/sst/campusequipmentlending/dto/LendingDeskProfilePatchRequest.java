package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class LendingDeskProfilePatchRequest {

	@Size(min = 2, max = 100)
	private String name;
	@Email @Pattern(regexp = "[^\\s@]+@[^\\s@]+") @Size(min = 1, max = 254)
	private String email;
	@Size(min = 5, max = 1000)
	private String description;
	@Size(max = 10)
	private List<@NotBlank @Size(max = 40) String> tag;
	private boolean nameSupplied;
	private boolean emailSupplied;
	private boolean descriptionSupplied;
	private boolean tagSupplied;

	public LendingDeskProfilePatchRequest() {
	}

	public String getName() {
		return name;
	}

	@JsonSetter(nulls = Nulls.FAIL)
	public void setName(String name) {
		this.name = RequestValues.trim(name);
		this.nameSupplied = true;
	}

	public String getEmail() {
		return email;
	}

	@JsonSetter(nulls = Nulls.FAIL)
	public void setEmail(String email) {
		this.email = RequestValues.trim(email);
		this.emailSupplied = true;
	}

	public String getDescription() {
		return description;
	}

	@JsonSetter(nulls = Nulls.FAIL)
	public void setDescription(String description) {
		this.description = RequestValues.trim(description);
		this.descriptionSupplied = true;
	}

	public List<String> getTag() {
		return tag;
	}

	@JsonSetter(nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
	public void setTag(List<String> tag) {
		this.tag = RequestValues.trimTags(tag);
		this.tagSupplied = true;
	}

	@JsonIgnore
	public boolean isNameSupplied() {
		return nameSupplied;
	}

	@JsonIgnore
	public boolean isEmailSupplied() {
		return emailSupplied;
	}

	@JsonIgnore
	public boolean isDescriptionSupplied() {
		return descriptionSupplied;
	}

	@JsonIgnore
	public boolean isTagSupplied() {
		return tagSupplied;
	}
}
