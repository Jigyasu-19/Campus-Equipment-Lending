# Campus Equipment Lending

Lab 02 builds the persisted foundation for a campus lending desk: desk profiles and the equipment listings owned by each profile.

## Project and repository

- Base package: `edu.sst.campusequipmentlending`
- Spring Boot entry point: `CampusEquipmentLendingApplication`
- Repository: <https://github.com/Jigyasu-19/Campus-Equipment-Lending>

## Requirements

- Java 17 or later
- PostgreSQL
- The included Maven wrapper (`mvnw.cmd` on Windows or `./mvnw` on macOS/Linux)

## Database setup

Create a PostgreSQL role and database matching `src/main/resources/application.properties`:

```sql
CREATE ROLE campus_lending_app LOGIN PASSWORD 'CampusLending_Password';
CREATE DATABASE campus_lending OWNER campus_lending_app;
```

If those names already exist, keep them and make sure the role can connect to the database. Update the datasource URL, username, and password in `application.properties` if your local PostgreSQL settings differ. Hibernate creates or updates the Lab 02 tables on startup with the configured `ddl-auto=update` setting.

## Build and run

From the repository root on Windows:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080` by default. The integration tests use the configured PostgreSQL database and roll their test transaction back after each test.

## Data model and DTO decisions

- `LendingDeskProfile` stores `id`, `name`, `email`, `description`, and `tag`. The database generates the ID and requires contact email uniqueness.
- `EquipmentItem` stores `id`, `name`, `description`, `tag`, and an `owner` relationship to a lending desk profile. A listing must have an existing owner.
- Create and replace requests contain the full editable fields. Response DTOs return the generated ID and, for listings, `ownerId` instead of serializing the JPA relationship.
- Patch DTOs track whether a property was omitted or explicitly included. Omitted values remain unchanged. Explicit `null` clears `description` or `tag`; `null` for required `name`, `email`, or `ownerId` is invalid.
- Tag search matches the full tag without case sensitivity. A list or search with no matches returns `[]`.

## API overview

Create a desk:

```sh
curl -i -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{"name":"Media Lab Lending Desk","email":"media-desk@example.test","description":"Camera and audio equipment","tag":"media"}'
```

Create one listing under the returned profile ID (replace `1` if the response has a different ID):

```sh
curl -i -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{"name":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tag":"camera","ownerId":1}'
```

Search tags case-insensitively and list a desk's items:

```sh
curl -i "http://localhost:8080/api/profiles/search?tag=MEDIA"
curl -i "http://localhost:8080/api/listings/search?tag=Camera"
curl -i http://localhost:8080/api/listings/by-owner/1
```

Create returns 201. Successful reads and updates return 200. Invalid input returns 400, a missing record or owner returns 404, and a duplicate contact email returns 409.

## API request checklist

Use JSON request bodies with `Content-Type: application/json` for POST, PUT, and PATCH. Use IDs returned by the create requests below.

### Lending desk profiles

1. `POST /api/profiles` — create a profile. Expected: 201 and a DTO containing `id`, `name`, `email`, `description`, and `tag`.

   ```json
   {
     "name": "Media Lab Lending Desk",
     "email": "media-desk@example.test",
     "description": "Camera and audio equipment",
     "tag": "media"
   }
   ```

2. `GET /api/profiles` — list profiles; expect 200 and an array of response DTOs.
3. `GET /api/profiles/{id}` — retrieve one profile; expect 200, or 404 for an unknown ID.
4. `PUT /api/profiles/{id}` — replace the full editable profile state using all four create fields; expect 200.
5. `PATCH /api/profiles/{id}` — try `{"description":"Updated description"}` and confirm other fields remain unchanged. Try `{"tag":null}` and confirm the tag is cleared.
6. `GET /api/profiles/search?tag=MEDIA` — search using a mixed-case existing tag; expect 200 and matching profiles.
7. `GET /api/profiles/search?tag=does-not-exist` — expect 200 and `[]`.
8. POST a profile with a blank name — expect 400.
9. POST a second profile with an existing contact email, changing only its letter case — expect 409.

### Equipment listings

1. `POST /api/listings` — create a listing for an existing profile ID; expect 201 and a DTO containing `id`, `name`, `description`, `tag`, and `ownerId`.

   ```json
   {
     "name": "Camera CAM-014",
     "description": "Mirrorless camera kit with battery and bag",
     "tag": "camera",
     "ownerId": 1
   }
   ```

2. `GET /api/listings` — list listings; expect 200 and an array of response DTOs.
3. `GET /api/listings/{id}` — retrieve one listing; expect 200, or 404 for an unknown ID.
4. `PUT /api/listings/{id}` — replace the full editable listing state, including `ownerId`; expect 200.
5. `PATCH /api/listings/{id}` — try `{"name":"Updated Camera"}` and confirm description, tag, and owner ID remain unchanged. Try `{"description":null}` and confirm the description is cleared.
6. `GET /api/listings/search?tag=CAMERA` — search using a mixed-case existing tag; expect 200 and matching listings.
7. `GET /api/listings/search?tag=does-not-exist` — expect 200 and `[]`.
8. `GET /api/listings/by-owner/{ownerId}` — use an existing owner ID; expect 200 and that owner's listings. An unknown owner ID returns 404.
9. POST a listing with an unknown owner ID — expect 404.
10. POST a listing with a blank name — expect 400.

## Verification

Run `.\mvnw.cmd test` (Windows) or `./mvnw test` (macOS/Linux). The Lab 02 integration suite passed with 2 tests, 0 failures, and 0 errors against PostgreSQL. It covers both modules' create, list, retrieve, replace, patch, and search routes; case-insensitive and empty searches; owner lookup; invalid input; missing records and owners; duplicate email; DTO responses; and read-back after flushing and clearing the persistence context. A full stop-and-restart persistence check is not automated by the current test suite.

## Lab 02 submission checklist

- Push the final code and README to the GitHub repository.
- Use this README's request checklist or include a Postman collection.
- Confirm the instructor can access the repository.
- Submit your full name, SST email, and SST roll number as recorded by SST, the repository URL, and the full hash of the commit to grade. Confirm that exact commit was pushed.
