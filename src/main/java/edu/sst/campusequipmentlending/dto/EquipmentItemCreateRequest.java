package edu.sst.campusequipmentlending.dto;

public record EquipmentItemCreateRequest(
		String name,
		String description,
		String tag,
		Long ownerId) {
}
