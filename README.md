# Independent Makers Marketplace — Lab 02

Spring Boot REST API with two persisted modules: **SellerProfile** (a directory of maker shops) and
**Product** (a catalog of listings, each owned by a seller profile). Backed by PostgreSQL through Spring Data JPA.
Every endpoint accepts and returns DTOs; entities never leave the service and persistence layers.

Base package: `edu.sst.independentmakersmarketplace` · Entry point: `IndependentMakersMarketplaceApplication`

## Setup

Requirements: Java 17+, PostgreSQL. Maven is included through the wrapper (`./mvnw`).

### Database

1. Create the database and user (any names work; these match the defaults):

   ```sql
   CREATE USER makers WITH PASSWORD '<your-password>';
   CREATE DATABASE makersmarket OWNER makers;
   ```

   With Docker instead of a local install:

   ```bash
   docker run -d --name makers-db -p 127.0.0.1:5432:5432 \
     -e POSTGRES_USER=makers -e POSTGRES_PASSWORD=<your-password> -e POSTGRES_DB=makersmarket postgres:18
   ```

2. Provide the connection through environment variables. No password is stored in the repository:

   | Variable      | Required | Default                                         |
   |---------------|----------|-------------------------------------------------|
   | `DB_PASSWORD` | yes      | none                                            |
   | `DB_URL`      | no       | `jdbc:postgresql://localhost:5432/makersmarket` |
   | `DB_USERNAME` | no       | `makers`                                        |
   | `SERVER_PORT` | no       | `8080`                                          |

### Run

```bash
DB_PASSWORD=<your-password> ./mvnw spring-boot:run
```

Hibernate creates or updates the tables on startup (`spring.jpa.hibernate.ddl-auto=update`).
`GET /health` confirms that the app is up.

### Test

```bash
DB_PASSWORD=<your-password> ./mvnw test
```

### Tables

| Table                 | Columns |
|-----------------------|---------|
| `seller_profiles`     | `id` (generated), `shop_name`, `email` (unique), `description`, `created_at`, `updated_at` |
| `seller_profile_tags` | `profile_id` → `seller_profiles.id`, `tag` |
| `products`            | `id` (generated), `name`, `description`, `owner_id` → `seller_profiles.id` (not null), `created_at`, `updated_at` |
| `product_tags`        | `product_id` → `products.id`, `tag` |

The relationship is `Product.owner` (`@ManyToOne`, column `owner_id`) with `SellerProfile.products` (`@OneToMany(mappedBy = "owner")`)
as its inverse side: one profile owns many listings, and every listing must reference an existing profile.

## Endpoints

| HTTP  | Path                               | Java method     | Request body                  | Success |
|-------|------------------------------------|-----------------|-------------------------------|---------|
| POST  | `/api/profiles`                    | `create`        | `SellerProfileCreateRequest`  | 201 `SellerProfileResponse` + `Location` |
| GET   | `/api/profiles`                    | `findAll`       | none                          | 200 `SellerProfileResponse[]` |
| GET   | `/api/profiles/{id}`               | `findById`      | none                          | 200 `SellerProfileResponse` |
| PUT   | `/api/profiles/{id}`               | `replace`       | `SellerProfileReplaceRequest` | 200 `SellerProfileResponse` |
| PATCH | `/api/profiles/{id}`               | `patch`         | `SellerProfilePatchRequest`   | 200 `SellerProfileResponse` |
| GET   | `/api/profiles/search?tag={tag}`   | `searchByTag`   | none                          | 200 `SellerProfileResponse[]` |
| POST  | `/api/listings`                    | `create`        | `ProductCreateRequest`        | 201 `ProductResponse` + `Location` |
| GET   | `/api/listings`                    | `findAll`       | none                          | 200 `ProductResponse[]` |
| GET   | `/api/listings/{id}`               | `findById`      | none                          | 200 `ProductResponse` |
| PUT   | `/api/listings/{id}`               | `replace`       | `ProductReplaceRequest`       | 200 `ProductResponse` |
| PATCH | `/api/listings/{id}`               | `patch`         | `ProductPatchRequest`         | 200 `ProductResponse` |
| GET   | `/api/listings/search?tag={tag}`   | `searchByTag`   | none                          | 200 `ProductResponse[]` |
| GET   | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | none                          | 200 `ProductResponse[]` |

Lists are ordered by `id`. A search or list with no matches returns `[]`.

### Status codes

| Code | When |
|------|------|
| 201 | Created (with a `Location` header pointing at the new record) |
| 200 | Reads and updates |
| 400 | Missing or invalid field (bean validation), a blank tag in a list, a PATCH that blanks a required field, a missing or blank `tag` search parameter, a non-numeric ID |
| 404 | Unknown profile or listing ID; unknown `ownerId` in a listing body; `by-owner` for an unknown profile |
| 409 | Contact email already used by another profile (case-insensitive) on create, PUT or PATCH |

Errors use Spring Boot's standard error JSON with a `message` field, for example
`"Seller profile with id 999 not found"` or `"A seller profile with email clay@example.test already exists"`.

## Endpoint examples

The lab's sample walkthrough:

```bash
curl -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' \
  -d '{"shopName":"Clay Studio","email":"clay@example.test","description":"Makes ceramic kitchenware","tags":["ceramics"]}'
```
```json
201 Created   Location: http://localhost:8080/api/profiles/1
{"id":1,"shopName":"Clay Studio","email":"clay@example.test","description":"Makes ceramic kitchenware",
 "tags":["ceramics"],"createdAt":"2026-12-16T15:40:12.1","updatedAt":null}
```

```bash
curl -X POST localhost:8080/api/listings -H 'Content-Type: application/json' \
  -d '{"name":"Glazed tea mug","description":"Handmade blue stoneware mug","tags":["drinkware"],"ownerId":1}'
```
```json
201 Created   Location: http://localhost:8080/api/listings/1
{"id":1,"name":"Glazed tea mug","description":"Handmade blue stoneware mug","tags":["drinkware"],
 "ownerId":1,"ownerShopName":"Clay Studio","createdAt":"2026-12-16T15:40:12.3","updatedAt":null}
```

```bash
curl 'localhost:8080/api/profiles/search?tag=ceramics'    # → [Clay Studio]
curl 'localhost:8080/api/listings/search?tag=drinkware'   # → [Glazed tea mug]
curl localhost:8080/api/listings/by-owner/1                # → [Glazed tea mug]
```

Partial update — only the description changes:

```bash
curl -X PATCH localhost:8080/api/profiles/1 -H 'Content-Type: application/json' \
  -d '{"description":"Makes ceramic kitchenware and tableware"}'
```
```json
200 OK
{"id":1,"shopName":"Clay Studio","email":"clay@example.test","description":"Makes ceramic kitchenware and tableware",
 "tags":["ceramics"],"createdAt":"2026-12-16T15:40:12.1","updatedAt":"2026-12-16T15:41:03.7"}
```

## DTO decisions

All DTOs are Java records in `edu.sst.independentmakersmarketplace.dto`.

| DTO | Fields | Rules |
|-----|--------|-------|
| `SellerProfileCreateRequest`  | `shopName`, `email`, `description`, `tags` | `shopName` required (2–100), `email` required and valid (≤ 255), `description` ≤ 1000, each tag non-blank and ≤ 50 |
| `SellerProfileReplaceRequest` | same as create | same as create |
| `SellerProfilePatchRequest`   | same, all optional | sizes and email format still checked when a value is sent |
| `SellerProfileResponse`       | `id`, `shopName`, `email`, `description`, `tags`, `createdAt`, `updatedAt` | |
| `ProductCreateRequest`        | `name`, `description`, `tags`, `ownerId` | `name` required (≤ 150), `description` required (≤ 2000), `ownerId` required and must exist |
| `ProductReplaceRequest`       | same as create | same as create |
| `ProductPatchRequest`         | same, all optional | sizes checked when a value is sent; `ownerId` must exist when sent |
| `ProductResponse`             | `id`, `name`, `description`, `tags`, `ownerId`, `ownerShopName`, `createdAt`, `updatedAt` | |

- **No IDs or timestamps in requests.** The ID comes from the path and is generated by the database; `createdAt` and
  `updatedAt` are set by the server. If a client sends them they are ignored.
- **The owner is an ID in requests and `ownerId` + `ownerShopName` in responses**, never a nested `SellerProfile`,
  so responses have no entity graph and no recursion. A profile's listings are fetched through `/by-owner/{id}`
  instead of being nested in the profile.
- **Tags are a list of strings.** They are trimmed and stored lower-case, and duplicates are dropped
  (`["Ceramics", " ceramics "]` is stored as `["ceramics"]`). Responses list tags alphabetically.
  Each entity stores its tags in its own table (`@ElementCollection`), so no third entity is needed.
- **Emails are trimmed and stored lower-case**, so the uniqueness check ignores case (`CLAY@example.test` conflicts with `clay@example.test`).
- **A listing can change owner** through PUT (`ownerId` required) or PATCH (`ownerId` optional); the new owner must exist.

### PUT vs PATCH and explicit null

- **PUT** supplies the full editable state. Required fields must be present.
  `description` (profiles) that is omitted or `null` is **cleared**, and an omitted or `null` `tags` list **removes every tag**.
- **PATCH** changes only the fields that are supplied:
  - An omitted field, or one sent as **explicit `null`, is left unchanged**. `null` never clears a value.
  - To clear a profile's `description`, send `""`.
  - A required field (`shopName`, `email`, `name`, `description` of a listing) cannot be blanked: `""` returns 400.
  - `tags`, when present, replaces the whole list; `[]` removes every tag.
- Both keep the generated ID and `createdAt`, and set `updatedAt`.

## Repository methods

| Repository | Method | How |
|------------|--------|-----|
| `SellerProfileRepository` | `findByEmailIgnoreCase` | Derived query; used for the 409 check on create, PUT and PATCH |
| `SellerProfileRepository` | `findDistinctByTag` | JPQL: `SELECT DISTINCT s FROM SellerProfile s JOIN s.tags t WHERE LOWER(t) = LOWER(:tag) ORDER BY s.id` |
| `ProductRepository` | `findDistinctByTag` | JPQL: `SELECT DISTINCT p FROM Product p JOIN p.tags t WHERE LOWER(t) = LOWER(:tag) ORDER BY p.id` |
| `ProductRepository` | `findByOwner_Id` | Derived query on `Product.owner.id` |

Both repositories reuse the inherited `save`, `findById` and `findAll` (with `Sort.by("id")`) methods.
`tags` is a collection, so there is no `tag` property to derive a query from. The `findDistinctByTag` method names
are therefore kept with an explicit `@Query`. The tag is a bound parameter (`:tag`) and must match a whole tag,
ignoring case: `ceram` does not match `ceramics`. `DISTINCT` returns each record once.
`findByOwnerId` in the service checks `existsById` on the profile first, so an unknown owner is 404 and a known owner without listings is `[]`.

## Layers

- `controller` — `SellerProfileController`, `ProductController`: bind path variables, the `tag` search parameter and
  `@Valid` request DTOs; delegate to the service method of the same name; return DTOs with 201 / 200.
- `service` — `SellerProfileService`, `ProductService` (`@Service`, `@Transactional`): map DTOs ↔ entities (through the
  `mapper` classes), check the owner exists, keep emails unique, apply the PUT / PATCH rules.
- `repository` — `SellerProfileRepository`, `ProductRepository` (`JpaRepository<Entity, Long>`).
- `entity` — `SellerProfile`, `Product`.
- `exception` — `ResourceNotFoundException` (404), `ConflictException` (409), `BadRequestException` (400), using
  `@ResponseStatus`. A global error handler is outside this lab.
- `spring.jpa.open-in-view=false`: responses are fully mapped inside service transactions.

## Verification results

All checks ran with the app against PostgreSQL 18. The Postman collection in
[`postman/IndependentMakersMarketplace.postman_collection.json`](postman/IndependentMakersMarketplace.postman_collection.json)
(43 requests; the expected status is at the end of each request's name) passed in full against a fresh, empty database.
Run it top to bottom with `baseUrl` set to your server.

- **Sample walkthrough:** created Clay Studio and Glazed tea mug (201 + `Location`); `?tag=ceramics` found the profile,
  `?tag=drinkware` found the listing, and `/by-owner/1` returned the listing.
- **Both modules:** create, list, retrieve, replace (PUT), patch and search all returned the expected DTO fields only
  (no entity graph; the owner appears as `ownerId` / `ownerShopName`).
- **PATCH preserves the rest:** patching only a profile's `description` left `shopName`, `email` and `tags` unchanged;
  patching only a listing's `tags` left `name`, `description` and the owner unchanged.
- **Explicit null:** a PATCH with every field `null` changed nothing (200); `""` on a required field returned 400.
- **PUT** replaced every editable field; an omitted `description` was cleared; `createdAt` was kept and `updatedAt` set.
  A PUT moved a listing to another owner.
- **Tag search:** mixed case (`CeRaMiCs`, `DRINKWARE`) matched; a partial tag (`ceram`) returned `[]`; an unused tag returned `[]`;
  a blank tag returned 400. A profile created with `["Ceramics", "ceramics", " CERAMICS ", "glass"]` stored
  `["ceramics", "glass"]` and appeared once in the search results.
- **Owners:** `/by-owner/{id}` returned the listings of an existing owner, `[]` for an owner with no listings, and 404 for an unknown owner.
  Creating or patching a listing with an unknown `ownerId` returned 404.
- **Errors:** invalid input (blank name, bad email, blank tag, missing `ownerId`) → 400; unknown IDs on GET and PUT → 404;
  duplicate email on create (different case) and on PATCH → 409.
- **Persistence:** restarted the application; both profiles' and listings' fields, tags and owners were unchanged,
  and matched the rows in `seller_profiles`, `products` and the tag tables (checked with `psql`).
- `./mvnw test` (context-load test) passes when a database is available.

## Out of scope for this lab

Prices and inventory, carts, checkout and order fulfilment come in later labs.
Authentication, pagination and a global error handler are outside this submission.
No DELETE endpoints are required.
