package edu.sst.campusequipmentlending;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void returnsStructuredErrorsForInvalidRequestsAndFrameworkStatuses() throws Exception {
		mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"x\",\"email\":\"invalid\",\"description\":\"tiny\",\"tag\":[]}"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.status", is(400)))
				.andExpect(jsonPath("$.path", is("/api/profiles")))
				.andExpect(jsonPath("$.errors.name").exists()).andExpect(jsonPath("$.errors.email").exists())
				.andExpect(jsonPath("$.errors.description").exists());
		mockMvc.perform(put("/api/profiles/1").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"x\",\"email\":\"invalid\",\"description\":\"tiny\",\"tag\":[]}"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").exists());
		mockMvc.perform(get("/api/profiles").param("page", "-1"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.page").exists());
		mockMvc.perform(get("/api/listings/0"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.id").exists());
		mockMvc.perform(get("/api/listings/search"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.tag").exists());
		mockMvc.perform(get("/api/listings").param("size", "wrong"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.size").exists());
		mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("{"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors").isEmpty());
		mockMvc.perform(get("/api/profiles/" + Long.MAX_VALUE))
				.andExpect(status().isNotFound()).andExpect(jsonPath("$.status", is(404)))
				.andExpect(jsonPath("$.path", is("/api/profiles/" + Long.MAX_VALUE)));
		mockMvc.perform(get("/api/listings/" + Long.MAX_VALUE))
				.andExpect(status().isNotFound()).andExpect(jsonPath("$.status", is(404)));
		mockMvc.perform(delete("/api/profiles"))
				.andExpect(status().isMethodNotAllowed()).andExpect(jsonPath("$.status", is(405)));
		mockMvc.perform(post("/api/profiles").contentType(MediaType.TEXT_PLAIN).content("text"))
				.andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.status", is(415)));
		String email = "conflict-" + UUID.randomUUID() + "@example.test";
		String profile = profileJson("Media Lab", email, "Camera equipment", "media");
		mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(profile))
				.andExpect(status().isCreated());
		mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(profile))
				.andExpect(status().isConflict()).andExpect(jsonPath("$.status", is(409)))
				.andExpect(jsonPath("$.errors").isEmpty());
	}

	@Test
	void databaseRejectsContactEmailsThatDifferOnlyByCase() throws Exception {
		String suffix = UUID.randomUUID().toString().replace("-", "");
		String email = "unique-" + suffix + "@example.test";
		mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("Media Lab", email, "Camera equipment", "media")))
				.andExpect(status().isCreated());
		entityManager.flush();

		assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
				"insert into lending_desk_profiles (name, email, description) values (?, ?, ?)",
				"Other desk", email.toUpperCase(Locale.ROOT), "Camera equipment"));
	}

	@Test
	void validatesRequestFieldsBeforeChangingStoredData() throws Exception {
		String suffix = UUID.randomUUID().toString().replace("-", "");
		String email = "validation-" + suffix + "@example.test";
		String body = profileJson("  Media Lab  ", email, "  Camera equipment  ", "  media  ");
		String created = mockMvc.perform(post("/api/profiles")
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name", is("Media Lab")))
				.andExpect(jsonPath("$.tag[0]", is("media")))
				.andReturn().getResponse().getContentAsString();
		long id = idFrom(created);

		String[] invalidPatches = {
				"{\"name\":\" x \"}",
				"{\"description\":\" 1234 \"}",
				"{\"email\":\"not-an-email\"}",
				"{\"tag\":null}",
				"{\"tag\":[\"  \"]}",
				"{\"tag\":[\"" + "x".repeat(41) + "\"]}",
				"{\"tag\":[" + "\"tag\",".repeat(10) + "\"tag\"]}",
				"{\"name\":\"Changed name\",\"email\":null}"
		};
		for (String patchBody : invalidPatches) {
			mockMvc.perform(patch("/api/profiles/{id}", id)
					.contentType(MediaType.APPLICATION_JSON).content(patchBody))
					.andExpect(status().isBadRequest());
		}
		mockMvc.perform(put("/api/profiles/{id}", id)
				.contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("Replacement", "invalid", "Valid description", "media")))
				.andExpect(status().isBadRequest());
		mockMvc.perform(get("/api/profiles/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name", is("Media Lab")))
				.andExpect(jsonPath("$.email", is(email)));
		mockMvc.perform(patch("/api/profiles/{id}", id)
				.contentType(MediaType.APPLICATION_JSON).content("{\"tag\":[\" media \",\" Camera \"]}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tag[1]", is("Camera")));
		mockMvc.perform(get("/api/profiles/search").param("tag", "CAMERA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[?(@.id == " + id + ")]" ).isNotEmpty());
		mockMvc.perform(get("/api/profiles/search").param("tag", "  Camera  "))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[?(@.id == " + id + ")]" ).isNotEmpty());
		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson("Camera", "Valid description", "camera", 0)))
				.andExpect(status().isBadRequest());
		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Camera\",\"description\":\"Valid description\",\"tag\":[],\"ownerId\":" + id + ".5}"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(post("/api/profiles")
				.contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("Boundary Desk", "boundary-" + suffix + "@example.test", "x".repeat(1000), "media")))
				.andExpect(status().isCreated());
		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson("Camera", "x".repeat(1000), "camera", id)))
				.andExpect(status().isCreated());
	}

	@Test
	void validatesPathAndCollectionParameters() throws Exception {
		String[] collectionPaths = {
				"/api/profiles", "/api/profiles/search", "/api/listings", "/api/listings/search",
				"/api/listings/by-owner/1"
		};
		for (String path : collectionPaths) {
			for (String[] parameter : new String[][] {
					{"page", "-1"}, {"page", "invalid"}, {"size", "0"}, {"size", "101"}
			}) {
				mockMvc.perform(get(path).param("tag", "camera").param(parameter[0], parameter[1]))
						.andExpect(status().isBadRequest());
			}
		}
		for (String path : new String[] {"/api/profiles/search", "/api/listings/search"}) {
			mockMvc.perform(get(path)).andExpect(status().isBadRequest());
			mockMvc.perform(get(path).param("tag", "   ")).andExpect(status().isBadRequest());
			mockMvc.perform(get(path).param("tag", "x".repeat(41))).andExpect(status().isBadRequest());
		}
		for (String path : new String[] {"/api/profiles/0", "/api/listings/-1", "/api/listings/by-owner/0"}) {
			mockMvc.perform(get(path)).andExpect(status().isBadRequest());
		}
	}

	@Test
	void pagesAllCollectionRoutesWithDistinctCountsAndStableOrdering() throws Exception {
		String suffix = UUID.randomUUID().toString().replace("-", "");
		String tag = "p-" + suffix;
		long[] profiles = new long[3];
		long[] items = new long[3];
		for (int i = 0; i < 3; i++) {
			String body = mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
					.content(profileJson("Desk " + i, "desk-" + i + "-" + suffix + "@example.test", "Equipment desk", tag)))
					.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
			profiles[i] = idFrom(body);
		}
		for (int i = 0; i < 3; i++) {
			String body = mockMvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
					.content(listingJson("Camera " + i, "Camera equipment", tag, profiles[i == 2 ? 1 : 0])))
					.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
			items[i] = idFrom(body);
		}
		String duplicateTags = "{\"tag\":[\"" + tag + "\",\"" + tag.toUpperCase(Locale.ROOT) + "\"]}";
		mockMvc.perform(patch("/api/profiles/{id}", profiles[0]).contentType(MediaType.APPLICATION_JSON)
				.content(duplicateTags)).andExpect(status().isOk());
		mockMvc.perform(patch("/api/listings/{id}", items[0]).contentType(MediaType.APPLICATION_JSON)
				.content(duplicateTags)).andExpect(status().isOk());

		for (String path : new String[] {"/api/profiles", "/api/listings"}) {
			String first = mockMvc.perform(get(path).param("page", "0").param("size", "1"))
					.andExpect(status().isOk()).andExpect(jsonPath("$.page", is(0)))
					.andExpect(jsonPath("$.size", is(1))).andExpect(jsonPath("$.first", is(true)))
					.andExpect(jsonPath("$.content[0].id").exists()).andReturn().getResponse().getContentAsString();
			String second = mockMvc.perform(get(path).param("page", "1").param("size", "1"))
					.andExpect(status().isOk()).andExpect(jsonPath("$.page", is(1)))
					.andExpect(jsonPath("$.first", is(false))).andExpect(jsonPath("$.content[0].id").exists())
					.andReturn().getResponse().getContentAsString();
			assertTrue(idFrom(first) < idFrom(second));
		}
		for (String path : new String[] {"/api/profiles/search", "/api/listings/search"}) {
			mockMvc.perform(get(path).param("tag", tag.toUpperCase(Locale.ROOT)).param("page", "1").param("size", "1"))
					.andExpect(status().isOk()).andExpect(jsonPath("$.totalElements", is(3)))
					.andExpect(jsonPath("$.totalPages", is(3))).andExpect(jsonPath("$.first", is(false)))
					.andExpect(jsonPath("$.last", is(false))).andExpect(jsonPath("$.content.length()", is(1)));
			mockMvc.perform(get(path).param("tag", tag).param("page", "2147483647").param("size", "100"))
					.andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty())
					.andExpect(jsonPath("$.totalElements", is(3))).andExpect(jsonPath("$.last", is(true)));
			mockMvc.perform(get(path).param("tag", "missing-" + suffix).param("page", "2"))
					.andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty())
					.andExpect(jsonPath("$.totalPages", is(0))).andExpect(jsonPath("$.first", is(true)))
					.andExpect(jsonPath("$.last", is(true)));
		}
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profiles[0]).param("page", "1").param("size", "1"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.totalElements", is(2)))
				.andExpect(jsonPath("$.content[0].id", is((int) items[1])))
				.andExpect(jsonPath("$.last", is(true)));
	}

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
				.andExpect(jsonPath("$.content").isArray());
		mockMvc.perform(get("/api/profiles/{id}", profileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email", is(email)));
		mockMvc.perform(get("/api/profiles/search").param("tag", tag.toUpperCase(Locale.ROOT)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].id", is((int) profileId)));
		mockMvc.perform(get("/api/profiles/search").param("tag", "missing-" + suffix))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isEmpty());

		mockMvc.perform(put("/api/profiles/{id}", profileId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("Updated Media Lab " + suffix, email, "Updated equipment", tag)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is((int) profileId)))
			.andExpect(jsonPath("$.description", is("Updated equipment")));
		mockMvc.perform(patch("/api/profiles/{id}", profileId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"tag\":[]}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name", is("Updated Media Lab " + suffix)))
			.andExpect(jsonPath("$.description", is("Updated equipment")))
			.andExpect(jsonPath("$.tag").isEmpty());
		mockMvc.perform(patch("/api/profiles/{id}", profileId)
				.contentType(MediaType.APPLICATION_JSON).content("{\"description\":null}"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(patch("/api/profiles/{id}", profileId)
				.contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/profiles")
				.contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("Duplicate " + suffix, email.toUpperCase(Locale.ROOT), "Description", tag)))
			.andExpect(status().isConflict());
		mockMvc.perform(post("/api/profiles")
				.contentType(MediaType.APPLICATION_JSON)
				.content(profileJson("   ", "invalid-" + suffix + "@example.test", "Description", tag)))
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
				.andExpect(jsonPath("$.content").isArray());
		mockMvc.perform(get("/api/listings/{id}", listingId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ownerId", is((int) ownerId)));
		mockMvc.perform(get("/api/listings/search").param("tag", tag.toUpperCase(Locale.ROOT)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].id", is((int) listingId)));
		mockMvc.perform(get("/api/listings/search").param("tag", "missing-" + suffix))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isEmpty());
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].id", is((int) listingId)));
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", Long.MAX_VALUE))
				.andExpect(status().isNotFound());

		mockMvc.perform(put("/api/listings/{id}", listingId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson("Updated Camera " + suffix, "Updated kit", tag, ownerId)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is((int) listingId)))
			.andExpect(jsonPath("$.description", is("Updated kit")));
		mockMvc.perform(patch("/api/listings/{id}", listingId)
				.contentType(MediaType.APPLICATION_JSON).content("{\"tag\":[\"camera\",\"audio\"]}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tag[1]", is("audio")));
		mockMvc.perform(get("/api/listings/search").param("tag", "AUDIO"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[?(@.id == " + listingId + ")]" ).isNotEmpty());
		mockMvc.perform(patch("/api/listings/{id}", listingId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"tag\":[]}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name", is("Updated Camera " + suffix)))
			.andExpect(jsonPath("$.tag").isEmpty())
			.andExpect(jsonPath("$.description", is("Updated kit")));
		mockMvc.perform(patch("/api/listings/{id}", listingId)
				.contentType(MediaType.APPLICATION_JSON).content("{\"ownerId\":null}"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson("Invalid owner", "Description", tag, Long.MAX_VALUE)))
			.andExpect(status().isNotFound());
		mockMvc.perform(post("/api/listings")
				.contentType(MediaType.APPLICATION_JSON)
				.content(listingJson("   ", "Description", tag, ownerId)))
			.andExpect(status().isBadRequest());
		mockMvc.perform(get("/api/listings/{id}", Long.MAX_VALUE))
				.andExpect(status().isNotFound());
	}

	private String profileJson(String name, String email, String description, String tag) throws Exception {
		return "{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"description\":\""
				+ description + "\",\"tag\":[\"" + tag + "\"]}";
	}

	private String listingJson(String name, String description, String tag, long ownerId) throws Exception {
		return "{\"name\":\"" + name + "\",\"description\":\"" + description + "\",\"tag\":[\""
				+ tag + "\"],\"ownerId\":" + ownerId + "}";
	}

	private long idFrom(String response) {
		Matcher matcher = Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)").matcher(response);
		if (!matcher.find()) {
			throw new AssertionError("Response did not contain a generated id: " + response);
		}
		return Long.parseLong(matcher.group(1));
	}
}
