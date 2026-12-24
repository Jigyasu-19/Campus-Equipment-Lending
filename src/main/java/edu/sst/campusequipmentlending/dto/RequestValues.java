package edu.sst.campusequipmentlending.dto;

import java.util.List;

final class RequestValues {

	private RequestValues() {
	}

	static String trim(String value) {
		return value == null ? null : value.strip();
	}

	static List<String> trimTags(List<String> tags) {
		return tags == null ? null : tags.stream().map(RequestValues::trim).toList();
	}
}
