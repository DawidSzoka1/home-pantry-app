# Home Pantry App - Backend API

Django REST Framework backend for the Home Pantry application.

## Tech Stack

- Django 5.2
- Django REST Framework
- PostgreSQL
- Keycloak (Authentication)
- JWT tokens

## API Endpoints

### Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/auth/register/` | Register new user | No |
| POST | `/auth/login/` | Login and get tokens | No |
| POST | `/auth/refresh-token/` | Refresh access token | No |
| POST | `/auth/logout/` | Logout user | Yes |

### Inventory

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/inventory/` | List user inventories | Yes |
| POST | `/inventory/` | Create inventory | Yes |
| GET | `/inventory/{id}/` | Get inventory details | Yes |
| PUT | `/inventory/{id}/` | Update inventory | Yes |
| DELETE | `/inventory/{id}/` | Delete inventory | Yes |

### Inventory Items

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/inventory-item/` | List inventory items | Yes |
| POST | `/inventory-item/` | Create inventory item | Yes |
| GET | `/inventory-item/{id}/` | Get item details | Yes |
| PUT | `/inventory-item/{id}/` | Update item | Yes |
| DELETE | `/inventory-item/{id}/` | Delete item | Yes |

### Products

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/products/` | List products | No |
| POST | `/products/` | Create product | No |
| GET | `/products/{id}/` | Get product details | No |
| PUT | `/products/{id}/` | Update product | No |
| DELETE | `/products/{id}/` | Delete product | No |
| GET | `/products/find-product/{barcode}/` | Find/create product by barcode | No |
| POST | `/products/{id}/upload-image/` | Upload product image | No |
| DELETE | `/products/{id}/delete-image/` | Delete product image | No |

### Recipes

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/recipes/` | List recipes | Yes |
| POST | `/recipes/` | Create recipe | Yes |
| GET | `/recipes/{id}/` | Get recipe details | Yes |
| PUT | `/recipes/{id}/` | Update recipe | Yes |
| DELETE | `/recipes/{id}/` | Delete recipe | Yes |
| POST | `/recipes/{id}/upload-image/` | Upload recipe image | Yes |
| DELETE | `/recipes/{id}/delete-image/` | Delete recipe image | Yes |

### Ingredients

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/ingredients/` | List ingredients | Yes |
| POST | `/ingredients/` | Create ingredient | Yes |
| GET | `/ingredients/{id}/` | Get ingredient details | Yes |
| PUT | `/ingredients/{id}/` | Update ingredient | Yes |
| DELETE | `/ingredients/{id}/` | Delete ingredient | Yes |

---

## Authentication

The API uses JWT tokens via Keycloak.

### Request Headers

```
token: Bearer <access_token>
```

### Token Flow

1. **Login:** `POST /auth/login/` returns `token` and `refreshToken`
2. **Authenticated requests:** Include `token: Bearer <access_token>` header
3. **Token refresh:** `POST /auth/refresh-token/` with `refresh_token` in body
4. **Logout:** `POST /auth/logout/` invalidates session

---

## Error Handling

All errors return a consistent JSON format:

```json
{
  "error_code": "UPPER_SNAKE_CASE",
  "message": "English description"
}
```

See [`docs/backend_errors.md`](../docs/backend_errors.md) for complete error reference.

### Common HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | Success |
| 201 | Created |
| 400 | Bad Request / Validation Error |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 500 | Internal Server Error |
| 503 | Service Unavailable |

---

## Pagination

List endpoints support pagination:

```
GET /products/?page=1&page_size=20
```

Response includes:
```json
{
  "count": 100,
  "next": "http://api/products/?page=2",
  "previous": null,
  "results": []
}
```

---

## Image Upload

Products and Recipes support image uploads. Images are automatically compressed to max 800x800 pixels and JPEG format for optimal mobile performance.

### Upload Image

```
POST /products/{id}/upload-image/
POST /recipes/{id}/upload-image/
Content-Type: multipart/form-data
```

**Request body:**
- `image`: Image file (JPEG, PNG, etc.)

**Response:**
```json
{
  "message": "Image uploaded successfully",
  "image_url": "http://server/media/products/abc123.jpg"
}
```

### Using with Android (Kotlin)

```kotlin
// Upload image using Retrofit with MultipartBody
val imagePart = MultipartBody.Part.createFormData(
    "image",
    file.name,
    file.asRequestBody("image/*".toMediaType())
)
api.uploadProductImage(productId, imagePart)
```

### Image Response Format

All responses include `image_url` field with full URL:
```json
{
  "id": 1,
  "name": "Product Name",
  "image": "products/abc123.jpg",
  "image_url": "http://server/media/products/abc123.jpg"
}
```

Use `image_url` directly with Coil/AsyncImage:
```kotlin
AsyncImage(
    model = product.imageUrl,
    contentDescription = null,
    modifier = Modifier.fillMaxSize()
)
```

---

## Filtering

Endpoints support filtering via query parameters:

### Inventory Items
- `inventory` - Filter by inventory ID
- `product__name` - Filter by product name

### Products
- `name` - Filter by name
- `brand` - Filter by brand
- `barcode` - Filter by barcode

### Recipes
- `name` - Filter by name
- `is_published` - Filter by publish status

---

## Development

### Setup

```bash
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

### Run Server

```bash
python manage.py runserver
```

### Run Tests

```bash
python manage.py test
```

### Seed Database

Seed the database with a test user and sample data:

```bash
python manage.py seed
```

**Default test user credentials:**

| Field | Value |
|-------|-------|
| Username | `testuser` |
| Password | `Test123!` |
| Email | `testuser@example.com` |

The seed command creates:
- User in Keycloak and local database
- 3 inventories with 5 items each
- 5 recipes with ingredients
- Base units and allergens

Custom options:
```bash
python manage.py seed --username=myuser --password=MyPass123! --inventories=5 --recipes=10
```

### Environment Variables

Configure via `dev-docker.env`:
- `KEYCLOAK_SERVER_URL`
- `KEYCLOAK_REALM`
- `KEYCLOAK_CLIENT_ID`
- `KEYCLOAK_CLIENT_SECRET_KEY`
- `KEYCLOAK_ADMIN_USERNAME`
- `KEYCLOAK_ADMIN_PASSWORD`
- `DB_NAME`
- `DB_PORT`
- `MYAPP_DB`
- `MYAPP_PASSWORD`
