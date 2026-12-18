package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class LendingDeskProfilePatchRequest {

	private String name;
	private String email;
	private String description;
	private String tag;
	private boolean nameSupplied;
	private boolean emailSupplied;
	private boolean descriptionSupplied;
	private boolean tagSupplied;

	public LendingDeskProfilePatchRequest() {
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
		this.nameSupplied = true;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
		this.emailSupplied = true;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
		this.descriptionSupplied = true;
	}

	public String getTag() {
		return tag;
	}

	public void setTag(String tag) {
		this.tag = tag;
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
