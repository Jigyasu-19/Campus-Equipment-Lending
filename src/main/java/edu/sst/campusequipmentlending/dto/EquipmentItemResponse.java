package edu.sst.campusequipmentlending.dto;

public record EquipmentItemResponse(
		Long id,
		String name,
		String description,
		String tag,
		Long ownerId) {
}
