# Meal Logging & Inventory Deduction - Frontend Specification

---

## 1. Eat a Single Product: `POST /daily-logs/`

Creates a `DailyLog` entry and optionally deducts from inventory.

### Request Body

```json
{
  "product": 75,
  "amount_consumed": 200.0,
  "meal_type": "lunch",
  "inventory_item_id": 33
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `product` | int | yes | Product ID |
| `amount_consumed` | decimal | yes | Amount in **grams** |
| `meal_type` | string | yes | One of: `breakfast`, `lunch`, `dinner`, `snack` |
| `inventory_item_id` | int | no | If provided, deduct amount from this InventoryItem first (FEFO cascade for remainder) |

### Response

```json
{
  "id": 64,
  "consumed_calories": 130.5,
  "consumed_protein": 6.2,
  "consumed_carbohydrates": 15.8,
  "consumed_fat": 4.1,
  "product_details": {
    "id": 75,
    "name": "Jogurt Naturalny",
    "quantity": "500g",
    "image": "...",
    "image_url": "..."
  },
  "amount_consumed": "200.00000",
  "meal_type": "lunch",
  "user": 2,
  "product": 75,
  "full_day_log": 16
}
```

### Inventory Deduction Logic

- `amount_consumed` is always in **grams**
- Inventory items store quantity in their own unit (kg, szt, opakowanie, etc.)
- Backend converts between units automatically:
  - **Known units**: g, kg (×1000), ml, l (×1000)
  - **Custom units** (szt, opakowanie, etc.): uses `ProductUnitConversion` table
  - **Fallback**: if no conversion found, treated as grams (1:1)
- If `inventory_item_id` provided: deducts from that item first, cascades via FEFO
- If not provided: no inventory deduction (macros-only logging)

---

## 2. Eat a Recipe: `POST /daily-logs/log-recipe/`

Logs an entire recipe as a meal. Creates one `DailyLog` per ingredient.

### Request Body

```json
{
  "recipe_id": 42,
  "servings_consumed": 1.5,
  "meal_type": "lunch",
  "deduct_from_inventory": true
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `recipe_id` | int | yes | ID of the recipe to log |
| `servings_consumed` | decimal | yes | How many servings the user consumed |
| `meal_type` | string | yes | One of: `breakfast`, `lunch`, `dinner`, `snack` |
| `deduct_from_inventory` | bool | no (default: `true`) | If true, deduct ingredient amounts from inventory |

### Logic

1. Fetch recipe with all ingredients, products, nutriments, and unit conversions.
2. Calculate `ratio = servings_consumed / recipe.servings`.
3. For each ingredient:
   - Convert amount to grams (via unit conversion or fallback).
   - `amount_consumed = amount_in_grams × ratio`
   - Create `DailyLog` entry with calculated amount.
   - If `deduct_from_inventory=true`: deduct from inventory using FEFO (no preferred item — pure FEFO across all matching inventory items).
4. Entire operation is **atomic** — if any step fails, everything rolls back.

### Response

```json
{
  "data": [
    {
      "id": 65,
      "consumed_calories": 310.5,
      "consumed_protein": 13.4,
      "consumed_carbohydrates": 39.8,
      "consumed_fat": 28.4,
      "product_details": { "id": 121, "name": "Jogurt Naturalny", "..." : "..." },
      "amount_consumed": "123.91500",
      "meal_type": "lunch",
      "user": 2,
      "product": 121,
      "full_day_log": 16
    },
    { "... one entry per ingredient ..." }
  ]
}
```

### Error Responses

| Error Code | HTTP | Description |
|------------|------|-------------|
| `RECIPE_NOT_FOUND` | 404 | Recipe with given ID does not exist |
| Validation error | 400 | Invalid meal_type, missing fields, etc. |

---

## 3. View Daily Logs

### By date: `GET /daily-logs/by-date/{YYYY-MM-DD}/`

Returns all `DailyLog` entries for a specific date.

### By meal type: `GET /daily-logs/by-meal/{YYYY-MM-DD}/{meal_type}/`

Filters by both date and meal type.

### Full day summary: `GET /full-daily-log/day-log/{YYYY-MM-DD}/`

Returns aggregated totals for the day.

```json
{
  "data": {
    "id": 16,
    "total_calories": 2413.38,
    "total_protein": 152.77,
    "total_carbohydrates": 360.39,
    "total_fats": 199.31,
    "daily_logs": [ "... individual entries ..." ]
  }
}
```

### Date range: `GET /full-daily-log/from/{date}/to/{date}/`

Returns full day logs for a date range.

---

## 4. Inventory Log Entries

Each deduction creates an `InventoryLog` entry visible at `GET /inventory-log/`.

| Field | Description |
|-------|-------------|
| `change_type` | `DECREASED` (single product eat) or `RECIPE_USED` (recipe eat) |
| `quantity_change` | Amount deducted **in the item's original unit** (e.g., 0.20 kg) |
| `quantity_after` | Remaining quantity, or `null` if item was fully consumed |
| `unit_of_measure` | The item's original unit (kg, szt, etc.) |
| `recipe` | Recipe ID if `change_type=RECIPE_USED`, else null |

---

## 5. Frontend Display Notes

### "Add Meal" Flow
1. User picks a product or recipe.
2. For **product**: user enters amount in grams + optionally selects inventory item.
3. For **recipe**: user enters servings consumed + toggles inventory deduction.
4. Show computed macros (from response `consumed_*` fields).

### Macro Summary
- Use `GET /full-daily-log/day-log/{today}/` for daily totals.
- Compare against `GET /user-goals/` for progress bars.

### Recipe Nutrition Preview
- Recipe list shows cached `total_calories`, `total_protein`, `total_carbs`, `total_fat`.
- Recipe detail includes full `nutrition` breakdown (see `FRONTEND_NUTRITION_SPEC.md`).
- Per-serving values are pre-calculated in `nutrition.per_serving`.
