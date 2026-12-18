package edu.sst.campusequipmentlending.dto;

public record LendingDeskProfileCreateRequest(
		String name,
		String email,
		String description,
		String tag) {
}
