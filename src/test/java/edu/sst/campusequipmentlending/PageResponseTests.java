package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.dto.EquipmentItemPageResponse;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePageResponse;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageResponseTests {

	@Test
	void emptyResultsHaveNoPagesAndBothBoundaryFlags() {
		var profiles = new LendingDeskProfilePageResponse(List.of(), 4, 10, 0, 0, false, false);
		var items = new EquipmentItemPageResponse(List.of(), 4, 10, 0, 0, false, false);

		assertEquals(4, profiles.page());
		assertEquals(0, profiles.totalPages());
		assertTrue(profiles.first());
		assertTrue(profiles.last());
		assertEquals(4, items.page());
		assertEquals(0, items.totalPages());
		assertTrue(items.first());
		assertTrue(items.last());
	}

	@Test
	void nonemptyResultsKeepMetadataAndCopyContent() {
		var content = new ArrayList<>(List.of(new EquipmentItemResponse(
				1L, "Camera", "Camera kit", List.of("camera"), 2L)));
		var page = new EquipmentItemPageResponse(content, 1, 1, 3, 3, false, false);
		content.clear();

		assertEquals(1, page.content().size());
		assertEquals(3, page.totalElements());
		assertEquals(3, page.totalPages());
		assertFalse(page.first());
		assertFalse(page.last());
	}
}
