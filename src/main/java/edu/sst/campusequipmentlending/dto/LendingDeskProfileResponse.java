package edu.sst.campusequipmentlending.dto;

public record LendingDeskProfileResponse(
		Long id,
		String name,
		String email,
		String description,
		String tag) {
}
