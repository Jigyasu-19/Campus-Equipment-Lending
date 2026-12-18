package edu.sst.campusequipmentlending.dto;

public record LendingDeskProfileReplaceRequest(
		String name,
		String email,
		String description,
		String tag) {
}
