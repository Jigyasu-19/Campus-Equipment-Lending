package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class EquipmentItemPatchRequest {

	private String name;
	private String description;
	private String tag;
	private Long ownerId;
	private boolean nameSupplied;
	private boolean descriptionSupplied;
	private boolean tagSupplied;
	private boolean ownerIdSupplied;

	public EquipmentItemPatchRequest() {
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
		this.nameSupplied = true;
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

	public Long getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Long ownerId) {
		this.ownerId = ownerId;
		this.ownerIdSupplied = true;
	}

	@JsonIgnore
	public boolean isNameSupplied() {
		return nameSupplied;
	}

	@JsonIgnore
	public boolean isDescriptionSupplied() {
		return descriptionSupplied;
	}

	@JsonIgnore
	public boolean isTagSupplied() {
		return tagSupplied;
	}

	@JsonIgnore
	public boolean isOwnerIdSupplied() {
		return ownerIdSupplied;
	}
}
