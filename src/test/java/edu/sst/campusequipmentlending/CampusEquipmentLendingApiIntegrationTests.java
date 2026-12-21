package edu.sst.campusequipmentlending;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CampusEquipmentLendingApiIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EntityManager entityManager;

	@Test
	void profilesSupportCrudTagSearchAndSpecifiedErrors() throws Exception {
		String suffix = UUID.randomUUID().toString().replace("-", "");
		String email = "desk-" + suffix + "@example.test";
		String tag = "media-" + suffix;

		String created = mockMvc.perform(post("/api/profiles")
				.contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("Media Lab " + suffix, email, "Camera and audio equipment", tag)))
			.andExpect(status().isCreated())
			.andReturn().getResponse().getContentAsString();
		long profileId = idFrom(created);
		entityManager.flush();
		entityManager.clear();

		mockMvc.perform(get("/api/profiles"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == " + profileId + ")]" ).isNotEmpty());
		mockMvc.perform(get("/api/profiles/{id}", profileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email", is(email)));
		mockMvc.perform(get("/api/profiles/search").param("tag", tag.toUpperCase(Locale.ROOT)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id", is((int) profileId)));
		mockMvc.perform(get("/api/profiles/search").param("tag", "missing-" + suffix))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());

		mockMvc.perform(put("/api/profiles/{id}", profileId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("Updated Media Lab " + suffix, email, "Updated equipment", tag)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is((int) profileId)))
			.andExpect(jsonPath("$.description", is("Updated equipment")));
		mockMvc.perform(patch("/api/profiles/{id}", profileId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"tag\":null}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name", is("Updated Media Lab " + suffix)))
			.andExpect(jsonPath("$.description", is("Updated equipment")))
			.andExpect(jsonPath("$.tag").value(nullValue()));

		mockMvc.perform(post("/api/profiles")
				.contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("Duplicate " + suffix, email.toUpperCase(Locale.ROOT), "desc", tag)))
			.andExpect(status().isConflict());
		mockMvc.perform(post("/api/profiles")
				.contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("   ", "invalid-" + suffix + "@example.test", "desc", tag)))
			.andExpect(status().isBadRequest());
		mockMvc.perform(get("/api/profiles/{id}", Long.MAX_VALUE))
				.andExpect(status().isNotFound());
	}

	@Test
	void listingsSupportCrudTagAndOwnerLookupsAndSpecifiedErrors() throws Exception {
		String suffix = UUID.randomUUID().toString().replace("-", "");
		String tag = "camera-" + suffix;
		String ownerJson = profileJson("Media Lab " + suffix,
				"listing-owner-" + suffix + "@example.test", "Camera equipment", "media-" + suffix);
		String ownerBody = mockMvc.perform(post("/api/profiles")
				.contentType(MediaType.APPLICATION_JSON).content(ownerJson))
			.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		long ownerId = idFrom(ownerBody);

		String listingJson = listingJson("Camera CAM-014 " + suffix,
				"Mirrorless camera kit with battery and bag", tag, ownerId);
		String created = mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON).content(listingJson))
			.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		long listingId = idFrom(created);
		entityManager.flush();
		entityManager.clear();

		mockMvc.perform(get("/api/listings"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == " + listingId + ")]" ).isNotEmpty());
		mockMvc.perform(get("/api/listings/{id}", listingId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ownerId", is((int) ownerId)));
		mockMvc.perform(get("/api/listings/search").param("tag", tag.toUpperCase(Locale.ROOT)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id", is((int) listingId)));
		mockMvc.perform(get("/api/listings/search").param("tag", "missing-" + suffix))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id", is((int) listingId)));
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", Long.MAX_VALUE))
				.andExpect(status().isNotFound());

		mockMvc.perform(put("/api/listings/{id}", listingId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson("Updated Camera " + suffix, "Updated kit", tag, ownerId)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is((int) listingId)))
			.andExpect(jsonPath("$.description", is("Updated kit")));
		mockMvc.perform(patch("/api/listings/{id}", listingId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"description\":null}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name", is("Updated Camera " + suffix)))
			.andExpect(jsonPath("$.tag", is(tag)))
			.andExpect(jsonPath("$.description").value(nullValue()));

		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson("Invalid owner", "desc", tag, Long.MAX_VALUE)))
			.andExpect(status().isNotFound());
		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson("   ", "desc", tag, ownerId)))
			.andExpect(status().isBadRequest());
		mockMvc.perform(get("/api/listings/{id}", Long.MAX_VALUE))
				.andExpect(status().isNotFound());
	}

	private String profileJson(String name, String email, String description, String tag) throws Exception {
		return "{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"description\":\""
				+ description + "\",\"tag\":\"" + tag + "\"}";
	}

	private String listingJson(String name, String description, String tag, long ownerId) throws Exception {
		return "{\"name\":\"" + name + "\",\"description\":\"" + description + "\",\"tag\":\""
				+ tag + "\",\"ownerId\":" + ownerId + "}";
	}

	private long idFrom(String response) {
		Matcher matcher = Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)").matcher(response);
		if (!matcher.find()) {
			throw new AssertionError("Response did not contain a generated id: " + response);
		}
		return Long.parseLong(matcher.group(1));
	}
}
