# Independent Makers Marketplace — Lab 03

Spring Boot REST API with two modules, **SellerProfile** and **Product** (listings owned by a profile), stored in
PostgreSQL through Spring Data JPA. Lab 03 adds request validation, paginated collections and centralized error handling.

Base package: `edu.sst.independentmakersmarketplace` · Entry point: `IndependentMakersMarketplaceApplication`

## Setup

Requirements: Java 17+ and PostgreSQL. Maven is included through the wrapper (`./mvnw`, or `mvnw.cmd` on Windows).

```sql
CREATE USER makers WITH PASSWORD '<your-password>';
CREATE DATABASE makersmarket OWNER makers;
```

| Variable      | Required | Default                                         |
|---------------|----------|-------------------------------------------------|
| `DB_PASSWORD` | yes      | none                                            |
| `DB_URL`      | no       | `jdbc:postgresql://localhost:5432/makersmarket` |
| `DB_USERNAME` | no       | `makers`                                        |
| `SERVER_PORT` | no       | `8080`                                          |

Run on macOS/Linux:

```bash
DB_PASSWORD=<your-password> ./mvnw spring-boot:run
```

Run in PowerShell:

```powershell
$env:DB_PASSWORD = '<your-password>'; .\mvnw.cmd spring-boot:run
```

Hibernate creates or updates the tables on startup. `GET /health` confirms that the app is up.

## Endpoints

| HTTP  | Path                               | Java method     | Success |
|-------|------------------------------------|-----------------|---------|
| POST  | `/api/profiles`                    | `create`        | 201 `SellerProfileResponse` |
| GET   | `/api/profiles`                    | `findAll`       | 200 `SellerProfilePageResponse` |
| GET   | `/api/profiles/{id}`               | `findById`      | 200 `SellerProfileResponse` |
| PUT   | `/api/profiles/{id}`               | `replace`       | 200 `SellerProfileResponse` |
| PATCH | `/api/profiles/{id}`               | `patch`         | 200 `SellerProfileResponse` |
| GET   | `/api/profiles/search?tag=`        | `searchByTag`   | 200 `SellerProfilePageResponse` |
| POST  | `/api/listings`                    | `create`        | 201 `ProductResponse` |
| GET   | `/api/listings`                    | `findAll`       | 200 `ProductPageResponse` |
| GET   | `/api/listings/{id}`               | `findById`      | 200 `ProductResponse` |
| PUT   | `/api/listings/{id}`               | `replace`       | 200 `ProductResponse` |
| PATCH | `/api/listings/{id}`               | `patch`         | 200 `ProductResponse` |
| GET   | `/api/listings/search?tag=`        | `searchByTag`   | 200 `ProductPageResponse` |
| GET   | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | 200 `ProductPageResponse` |

## Validation

Text is trimmed before it is checked.

| Field              | Rule |
|--------------------|------|
| `shopName`, `name` | required, 2 to 100 characters |
| `email`            | required, valid format, at most 254 characters, unique ignoring case |
| `description`      | required, 5 to 1000 characters |
| `tags`             | array required, 0 to 10 tags, each 1 to 40 characters |
| `ownerId`          | required positive integer; an unknown owner is a 404 |

POST and PUT need every field. In PATCH, omitted fields stay unchanged, explicit `null` is a 400, `[]` clears tags and
`{}` is a no-op.

## Pagination

Every collection route accepts `page` (default 0) and `size` (default 10, 1 to 100), sorted by ID. An out-of-range page is
a 200 with empty `content` and correct totals.

```json
{"content": [], "page": 0, "size": 10, "totalElements": 0, "totalPages": 0, "first": true, "last": true}
```

## Errors

```json
{"status": 400, "message": "Validation failed", "path": "/api/profiles", "errors": {"email": "Email must be a valid email address"}}
```

400 invalid input, 404 missing resource, 409 duplicate email, 405/406/415 framework errors, and 500 with the message
`Internal server error` for anything unexpected.

## Checks

`./mvnw test` runs against in-memory H2 in PostgreSQL mode, so it needs no database or password.

The [Postman collection](postman/IndependentMakersMarketplace.postman_collection.json) runs top to bottom against a fresh,
empty database. Each request name ends with its expected status, which the collection checks automatically.
