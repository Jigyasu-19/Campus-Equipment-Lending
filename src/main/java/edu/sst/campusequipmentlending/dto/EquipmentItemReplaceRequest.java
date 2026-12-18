package edu.sst.campusequipmentlending.dto;

public record EquipmentItemReplaceRequest(
		String name,
		String description,
		String tag,
		Long ownerId) {
}
