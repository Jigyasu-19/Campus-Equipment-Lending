# Lab 02 API request checklist

Base URL: `http://localhost:8080`

Use JSON request bodies with `Content-Type: application/json` for POST, PUT, and PATCH. IDs below come from the create responses.

## Lending desk profiles

1. `POST /api/profiles` — create a profile. Expected: 201 and a response DTO with `id`, `name`, `email`, `description`, and `tag`.

   ```json
   {
     "name": "Media Lab Lending Desk",
     "email": "media-desk@example.test",
     "description": "Camera and audio equipment",
     "tag": "media"
   }
   ```

2. `GET /api/profiles` — list profiles. Expected: 200 and an array of response DTOs.
3. `GET /api/profiles/{id}` — retrieve one profile. Expected: 200; a nonexistent ID returns 404.
4. `PUT /api/profiles/{id}` — replace the full editable profile state using all four create fields. Expected: 200.
5. `PATCH /api/profiles/{id}` — change only supplied fields. Try `{"description":"Updated description"}` and confirm the other fields remain unchanged. Try `{"tag":null}` and confirm the tag is cleared.
6. `GET /api/profiles/search?tag=MEDIA` — search using a mixed-case spelling of an existing tag. Expected: 200 with matching profiles.
7. `GET /api/profiles/search?tag=does-not-exist` — expected: 200 with `[]`.
8. POST a profile with a blank name — expected: 400.
9. POST a second profile with an existing contact email, changing only its letter case — expected: 409.

## Equipment listings

1. `POST /api/listings` — create a listing for an existing profile ID. Expected: 201 and a response DTO with `id`, `name`, `description`, `tag`, and `ownerId`.

   ```json
   {
     "name": "Camera CAM-014",
     "description": "Mirrorless camera kit with battery and bag",
     "tag": "camera",
     "ownerId": 1
   }
   ```

2. `GET /api/listings` — list listings. Expected: 200 and an array of response DTOs.
3. `GET /api/listings/{id}` — retrieve one listing. Expected: 200; a nonexistent ID returns 404.
4. `PUT /api/listings/{id}` — replace the full editable listing state, including `ownerId`. Expected: 200.
5. `PATCH /api/listings/{id}` — change only supplied fields. Try `{"name":"Updated Camera"}` and confirm description, tag, and owner ID remain unchanged. Try `{"description":null}` and confirm the description is cleared.
6. `GET /api/listings/search?tag=CAMERA` — search using a mixed-case spelling of an existing tag. Expected: 200 with matching listings.
7. `GET /api/listings/search?tag=does-not-exist` — expected: 200 with `[]`.
8. `GET /api/listings/by-owner/{ownerId}` — use an existing owner ID. Expected: 200 and that owner's listings; an unknown owner ID returns 404.
9. POST a listing with an unknown owner ID — expected: 404.
10. POST a listing with a blank name — expected: 400.

## Persistence check

Run the integration tests against the configured PostgreSQL database. They flush writes and clear the persistence context before reading saved records back. To complete the lab's restart check manually, create a profile and listing, stop the application, start it again, and retrieve both by ID.
