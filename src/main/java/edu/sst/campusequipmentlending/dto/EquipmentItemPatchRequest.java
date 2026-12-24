package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class EquipmentItemPatchRequest {

	@Size(min = 2, max = 100)
	private String name;
	@Size(min = 5, max = 1000)
	private String description;
	@Size(max = 10)
	private List<@NotBlank @Size(max = 40) String> tag;
	@Positive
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

	@JsonSetter(nulls = Nulls.FAIL)
	public void setName(String name) {
		this.name = RequestValues.trim(name);
		this.nameSupplied = true;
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

	public Long getOwnerId() {
		return ownerId;
	}

	@JsonSetter(nulls = Nulls.FAIL)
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
