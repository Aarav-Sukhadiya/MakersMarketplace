# Makers Marketplace API — Stage 1: Core resources

Spring Boot REST API for an independent makers marketplace: sellers publish handmade products, shoppers search
and filter listings, manage a cart and check out, and both sides can see order history. Backed by PostgreSQL
through Spring Data JPA. Every endpoint accepts and returns DTOs; persistence entities never cross the controller boundary.

This stage covers the brief's first build step: **REST controllers, request and response DTOs, services and
Spring Data JPA repositories, with search and filter endpoints.** Exception handling, paging, JWT authentication,
the shipping workflow, notifications and file upload come in later stages (see the end of this file).

## Setup

Requirements: Java 17+, PostgreSQL. Maven is included through the wrapper (`./mvnw`).

1. Create the database and user (any names work; these match the defaults):

   ```sql
   CREATE USER makers WITH PASSWORD '<your-password>';
   CREATE DATABASE makersmarket OWNER makers;
   ```

2. Provide the connection through environment variables. No password is stored in the repository:

   | Variable      | Required | Default                                         |
   |---------------|----------|-------------------------------------------------|
   | `DB_PASSWORD` | yes      | none                                            |
   | `DB_URL`      | no       | `jdbc:postgresql://localhost:5432/makersmarket` |
   | `DB_USERNAME` | no       | `makers`                                        |
   | `SERVER_PORT` | no       | `8080`                                          |

3. Run:

   ```bash
   DB_PASSWORD=<your-password> ./mvnw spring-boot:run
   ```

   Hibernate creates or updates the tables on startup (`spring.jpa.hibernate.ddl-auto=update`).
   `GET /health` confirms that the app is up.

## Data model

```
Seller 1 ── * Product                      Shopper 1 ── 1 Cart 1 ── * CartItem * ── 1 Product
Order * ── 1 Shopper,  Order * ── 1 Seller,  Order 1 ── * OrderItem * ── 1 Product
```

| Entity      | Table         | Notes |
|-------------|---------------|-------|
| `Seller`    | `sellers`     | `shopName` and `email` unique |
| `Shopper`   | `shoppers`    | `email` unique; the cart is created with the shopper |
| `Product`   | `products`    | `category` (enum), `price` (`DECIMAL(10,2)`), `stockQuantity`, `photoUrl`, `status`: `DRAFT` / `PUBLISHED` / `ARCHIVED` |
| `Cart`      | `carts`       | One per shopper (`shopper_id` unique) |
| `CartItem`  | `cart_items`  | Quantity only, no price; unique `(cart_id, product_id)` |
| `Order`     | `orders`      | One shopper and one seller; `status`: `PLACED` / `SHIPPED`; `totalAmount` |
| `OrderItem` | `order_items` | Copies `productName`, `unitPrice` and `quantity` at checkout |

Categories: `CERAMICS`, `JEWELLERY`, `TEXTILES`, `WOODWORK`, `LEATHER`, `CANDLES`, `PAPER_GOODS`, `ART`, `OTHER`.

## Endpoints

Base path: `/api/v1`

### Sellers

| Method | Path            | Request body          | Success response                   |
|--------|-----------------|-----------------------|------------------------------------|
| POST   | `/sellers`      | `CreateSellerRequest` | 201 `SellerResponse` + `Location`  |
| GET    | `/sellers`      | none                  | 200 `SellerSummaryResponse[]`      |
| GET    | `/sellers/{id}` | none                  | 200 `SellerResponse`               |
| PUT    | `/sellers/{id}` | `UpdateSellerRequest` | 200 `SellerResponse`               |
| PATCH  | `/sellers/{id}` | `PatchSellerRequest`  | 200 `SellerResponse`               |

### Shoppers

| Method | Path             | Request body           | Success response                    |
|--------|------------------|------------------------|-------------------------------------|
| POST   | `/shoppers`      | `CreateShopperRequest` | 201 `ShopperResponse` + `Location`  |
| GET    | `/shoppers`      | none                   | 200 `ShopperSummaryResponse[]`      |
| GET    | `/shoppers/{id}` | none                   | 200 `ShopperResponse`               |
| PUT    | `/shoppers/{id}` | `UpdateShopperRequest` | 200 `ShopperResponse`               |
| PATCH  | `/shoppers/{id}` | `PatchShopperRequest`  | 200 `ShopperResponse`               |

### Products

| Method | Path                                                       | Request body           | Success response                    |
|--------|------------------------------------------------------------|------------------------|-------------------------------------|
| POST   | `/products`                                                | `CreateProductRequest` | 201 `ProductResponse` + `Location`  |
| GET    | `/products`                                                | none                   | 200 `ProductSummaryResponse[]` (published only) |
| GET    | `/products/{id}`                                           | none                   | 200 `ProductResponse`               |
| PUT    | `/products/{id}`                                           | `UpdateProductRequest` | 200 `ProductResponse`               |
| PATCH  | `/products/{id}`                                           | `PatchProductRequest`  | 200 `ProductResponse`               |
| GET    | `/products/search?q=&category=&minPrice=&maxPrice=`        | none                   | 200 `ProductSummaryResponse[]` (published only) |
| GET    | `/products/seller/{sellerId}`                              | none                   | 200 `ProductSummaryResponse[]` (every status) |

Every search parameter is optional and they combine with AND:
`q` matches the name or description (case-insensitive), `category` is exact, `minPrice` / `maxPrice` are inclusive.
Example: `/products/search?category=CERAMICS&maxPrice=50`.

### Cart

| Method | Path                                         | Request body            | Success response    |
|--------|----------------------------------------------|-------------------------|---------------------|
| GET    | `/shoppers/{shopperId}/cart`                 | none                    | 200 `CartResponse`  |
| POST   | `/shoppers/{shopperId}/cart/items`           | `AddCartItemRequest`    | 200 `CartResponse`  |
| PUT    | `/shoppers/{shopperId}/cart/items/{productId}` | `UpdateCartItemRequest` | 200 `CartResponse`  |
| DELETE | `/shoppers/{shopperId}/cart/items/{productId}` | none                  | 200 `CartResponse`  |

Adding a product that is already in the cart adds to that line's quantity. Every cart endpoint returns the whole cart.

### Orders

| Method | Path                           | Request body      | Success response                  |
|--------|--------------------------------|-------------------|-----------------------------------|
| POST   | `/orders/checkout`             | `CheckoutRequest` | 201 `OrderResponse` + `Location`  |
| GET    | `/orders/{orderId}`            | none              | 200 `OrderResponse`               |
| GET    | `/orders/shopper/{shopperId}`  | none              | 200 `OrderSummaryResponse[]` (newest first) |
| GET    | `/orders/seller/{sellerId}`    | none              | 200 `OrderSummaryResponse[]` (newest first) |

### Status codes

| Code | When |
|------|------|
| 200 / 201 | Success. List and search endpoints return `[]` (200) when nothing matches. |
| 400 | Missing or invalid field (bean validation); a PATCH blanks a required field; unknown `category` value; `minPrice` > `maxPrice`; empty cart at checkout; checkout without `sellerId` when the cart has items from more than one seller. |
| 404 | Unknown ID in the path, or an unknown `sellerId` / `productId` / `shopperId` in a body; a cart line that isn't in the cart. |
| 409 | Duplicate email or shop name (case-insensitive); adding a product that isn't `PUBLISHED` to a cart; checkout with a line that is no longer published or has too little stock. |

Error responses use Spring Boot's standard error JSON and include a `message` field, for example
`"Only 0 of 'Last Vase' left in stock, but 1 requested"`. A consistent error format is the next stage.

## Request and response fields

IDs, timestamps, prices on cart and order lines, and totals are always set by the server.
Related records appear as IDs or small summaries, never as nested entities.

### Seller requests

| Field         | Type   | POST / PUT | Notes |
|---------------|--------|------------|-------|
| `shopName`    | string | required   | 2–100 chars; unique (case-insensitive) |
| `name`        | string | required   | 2–100 chars |
| `email`       | string | required   | Unique; stored lower-cased |
| `phoneNumber` | string | optional   | Max 20 chars |
| `bio`         | string | optional   | Max 1000 chars |
| `city`        | string | optional   | Max 100 chars |

### Shopper requests

| Field             | Type   | POST / PUT | Notes |
|-------------------|--------|------------|-------|
| `name`            | string | required   | 2–100 chars |
| `email`           | string | required   | Unique; stored lower-cased |
| `phoneNumber`     | string | optional   | Max 20 chars |
| `shippingAddress` | string | optional   | Max 500 chars |

### Product requests

| Field           | Type    | POST     | PUT      | Notes |
|-----------------|---------|----------|----------|-------|
| `name`          | string  | required | required | Max 150 chars |
| `description`   | string  | required | required | Max 2000 chars |
| `category`      | enum    | required | required | See categories above |
| `price`         | number  | required | required | ≥ 0.01, at most 2 decimals; stored and returned with 2 decimals |
| `stockQuantity` | integer | required | required | ≥ 0 |
| `photoUrl`      | string  | optional | optional | Max 500 chars |
| `status`        | enum    | optional | required | `DRAFT` (default), `PUBLISHED`, `ARCHIVED` |
| `sellerId`      | number  | required | —        | Must be an existing seller. A listing never changes seller. |

### Cart and checkout requests

- `AddCartItemRequest`: `productId` (required), `quantity` (required, ≥ 1)
- `UpdateCartItemRequest`: `quantity` (required, ≥ 1). To remove a line, use DELETE.
- `CheckoutRequest`: `shopperId` (required), `sellerId` (optional when every cart line is from one seller)

### Responses

- **`SellerResponse`**: `id, shopName, name, email, phoneNumber, bio, city, createdAt, updatedAt`
- **`SellerSummaryResponse`**: `id, shopName, name, city`
- **`ShopperResponse`**: `id, name, email, phoneNumber, shippingAddress, createdAt, updatedAt`
- **`ShopperSummaryResponse`**: `id, name, email`
- **`ProductResponse`**: `id, name, description, category, price, stockQuantity, photoUrl, status, seller {id, shopName}, createdAt, updatedAt`
- **`ProductSummaryResponse`**: `id, name, category, price, stockQuantity, photoUrl, status, sellerId, shopName`
- **`CartResponse`**: `id, shopperId, items [CartItemResponse], itemCount, subtotal, updatedAt`
- **`CartItemResponse`**: `productId, productName, sellerId, shopName, unitPrice, quantity, lineTotal, productStatus, stockQuantity`
  (`unitPrice` is the product's current price)
- **`OrderResponse`**: `id, status, shopper {id, name}, seller {id, shopName}, items [OrderItemResponse], totalAmount, placedAt, shippedAt`
- **`OrderItemResponse`**: `productId, productName, unitPrice, quantity, lineTotal` (as charged at checkout)
- **`OrderSummaryResponse`**: `id, status, shopperId, sellerId, shopName, itemCount, totalAmount, placedAt`

### PUT vs PATCH

- **PUT** replaces the whole editable state. Optional fields that are omitted or `null` are **cleared**.
- **PATCH** changes only the fields that are present:
  - An omitted field, or one sent as explicit `null`, is **left unchanged**.
  - To clear an optional text field (`phoneNumber`, `bio`, `city`, `shippingAddress`, `photoUrl`), send `""`.
  - A required text field (`shopName`, `name`, `email`, `description`) cannot be blanked: `""` returns 400.
  - Field limits still apply: a negative `stockQuantity` or a `price` of 0 returns 400.
  - Archive a listing with `PATCH /products/{id}` and `{"status": "ARCHIVED"}`.

## Checkout rules

`POST /orders/checkout` runs in one transaction:

1. **One seller per checkout.** The cart lines from `sellerId` become the order; lines from other sellers stay in the cart.
2. **Every line is checked before anything changes.** Each product must still be `PUBLISHED` and have at least
   the requested quantity in stock. If any line fails, the response is 409 and the cart and all stock are unchanged.
3. **Totals come from server-side prices.** Each `OrderItem` copies the product's current name and price, and the
   order total is their sum. Later price changes or archiving never change an existing order.
4. **On success,** stock is reduced and the purchased lines are removed from the cart.
5. **Payment is simulated:** a successful checkout places the order (`PLACED`).

Adding to a cart never reserves stock, so two shoppers can hold the last unit in their carts; only the first checkout succeeds.

## Implementation notes

- **Layers:** controller → service (DTO ↔ entity mapping through `mapper/` classes, business rules, `@Transactional`) → repository (entities only).
- **Queries:**
  - Duplicate checks and ordering use derived methods (`existsByEmailAndIdNot`, `existsByShopNameIgnoreCase`,
    `findByStatusOrderByIdAsc`, `findByShopper_IdOrderByPlacedAtDescIdDesc`, ...).
  - Product search is one JPQL query with optional filters and bound parameters (`ProductRepository.search`).
- **Money** is `BigDecimal` everywhere (`DECIMAL(10,2)` columns), never `double`.
- **Cascades:** `Shopper → Cart`, `Cart → CartItem` and `Order → OrderItem` cascade, with `orphanRemoval` on the item lists.
  Products are never deleted, so order history always resolves.
- `spring.jpa.open-in-view=false`: responses are fully mapped inside service transactions.

## Checks performed

All checks ran with the app against PostgreSQL 18. The Postman collection in
[`postman/MakersMarketplace.postman_collection.json`](postman/MakersMarketplace.postman_collection.json)
(68 requests; the expected status is in each request's name) passed in full against a fresh, empty database.
It follows the brief's demo flow:

- A shopper filters for `CERAMICS`, adds a mug, and checks out from that seller (201); the cart keeps the other seller's item.
- The seller then raises the mug's price; the order still shows the original price and total.
- **Last unit:** two shoppers both have the last vase in their cart. The first checkout succeeds and stock reaches 0;
  the second returns 409 and their cart is unchanged.
- **Multi-item failure:** a checkout of vase (sold out) + mug returns 409, the mug's stock is unchanged, and the cart still has both lines.
- Archiving the vase removes it from the catalogue and from search; order history still shows it; adding it to a cart returns 409.
- Duplicate email and shop name (case-insensitive), validation failures, unknown IDs and invalid search parameters return 409 / 400 / 404.
- Restarted the application; all records were still there.
- `./mvnw test` (context-load test) passes when a database is available.

## Not in this stage

- **Exception handling:** no global `@RestControllerAdvice` yet; errors use Spring's default JSON and validation
  errors don't list the failing fields.
- **Paging:** list and search endpoints return full lists.
- **Authentication and ownership:** no JWT yet. Shopper and seller IDs come from the path or body, so
  nothing yet stops one seller editing another's listing.
- **Workflow:** no `PLACED → SHIPPED` endpoint or in-app notifications yet, and no rules on listing status changes.
- **Concurrency:** checkout checks stock inside a transaction, but simultaneous checkouts are not yet protected by locking.
  The last-unit case above is verified sequentially.
- **File upload:** `photoUrl` is a plain URL field; upload comes later.
- No DELETE endpoints except removing a cart line, no Docker packaging or CI, no integration tests beyond the context-load test.
