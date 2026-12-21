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

The full endpoint list and a request checklist are in [docs/lab-02-api-checklist.md](docs/lab-02-api-checklist.md).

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

## Verification

Run `.\mvnw.cmd test` (Windows) or `./mvnw test` (macOS/Linux). The Lab 02 integration suite passed with 2 tests, 0 failures, and 0 errors against PostgreSQL. It covers both modules' create, list, retrieve, replace, patch, and search routes; case-insensitive and empty searches; owner lookup; invalid input; missing records and owners; duplicate email; DTO responses; and read-back after flushing and clearing the persistence context. A full stop-and-restart persistence check is not automated by the current test suite.

## Lab 02 submission checklist

- Push the final code and README to the GitHub repository.
- Include a Postman collection or use the request checklist in `docs/lab-02-api-checklist.md`.
- Confirm the instructor can access the repository.
- Submit your full name, SST email, and SST roll number as recorded by SST, the repository URL, and the full hash of the commit to grade. Confirm that exact commit was pushed.
