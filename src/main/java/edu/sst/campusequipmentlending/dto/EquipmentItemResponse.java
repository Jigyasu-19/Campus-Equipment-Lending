package edu.sst.campusequipmentlending.dto;

import java.util.List;

public record EquipmentItemResponse(
		Long id,
		String name,
		String description,
		List<String> tag,
		Long ownerId) {
}
