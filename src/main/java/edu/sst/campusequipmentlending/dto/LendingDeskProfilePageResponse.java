package edu.sst.campusequipmentlending.dto;

import java.util.List;

public record LendingDeskProfilePageResponse(
		List<LendingDeskProfileResponse> content,
		int page,
		int size,
		long totalElements,
		int totalPages,
		boolean first,
		boolean last) {

	public LendingDeskProfilePageResponse {
		content = List.copyOf(content);
		if (totalElements == 0) {
			totalPages = 0;
			first = true;
			last = true;
		}
	}
}
