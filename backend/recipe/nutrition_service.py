from decimal import Decimal, ROUND_HALF_UP

from products.models import ProductUnitConversion

ZERO = Decimal('0')
HUNDRED = Decimal('100')

# Nutriscore letter -> numeric value (lower is better for scoring)
NUTRISCORE_MAP = {'a': 5, 'b': 4, 'c': 3, 'd': 2, 'e': 1}


def _get_weight_in_grams(ingredient):
    """Convert ingredient amount to grams using unit conversion."""
    if ingredient.unit is None or ingredient.unit.is_base_unit:
        return ingredient.amount

    try:
        conversion = ProductUnitConversion.objects.get(
            product=ingredient.product,
            unit=ingredient.unit,
        )
        return ingredient.amount * conversion.weight
    except ProductUnitConversion.DoesNotExist:
        return ingredient.amount


def _round2(value):
    return value.quantize(Decimal('0.01'), rounding=ROUND_HALF_UP)


def calculate_ingredient_nutrition(ingredient):
    """
    Calculate nutritional values for a single ingredient.

    Returns dict with:
      - weight_grams: actual weight in grams
      - calories, protein, fat, saturated_fat, carbohydrates, sugar, fiber, salt
    """
    weight_g = _get_weight_in_grams(ingredient)
    product = ingredient.product

    try:
        n = product.nutriments
    except Exception:
        # Product has no nutriments record
        return {
            'weight_grams': _round2(weight_g),
            'calories': ZERO,
            'protein': ZERO,
            'fat': ZERO,
            'saturated_fat': ZERO,
            'carbohydrates': ZERO,
            'sugar': ZERO,
            'fiber': ZERO,
            'salt': ZERO,
        }

    factor = weight_g / HUNDRED
    return {
        'weight_grams': _round2(weight_g),
        'calories': _round2(n.calories * factor),
        'protein': _round2(n.protein * factor),
        'fat': _round2(n.fat * factor),
        'saturated_fat': _round2(n.saturated_fat * factor),
        'carbohydrates': _round2(n.carbohydrates * factor),
        'sugar': _round2(n.sugar * factor),
        'fiber': _round2(n.fiber * factor),
        'salt': _round2(n.salt * factor),
    }


def calculate_recipe_nutrition(recipe):
    """
    Calculate full nutritional breakdown for a recipe.

    Returns dict with:
      - total: aggregate macros for the whole recipe
      - per_serving: macros per single serving
      - ingredients: list of per-ingredient macros (with product info)
      - health_score: 0-100 score
      - health_grade: A/B/C/D/E letter grade
    """
    ingredients = recipe.ingredients.select_related('product__nutriments', 'unit').all()
    servings = Decimal(str(recipe.servings or 1))

    totals = {
        'calories': ZERO,
        'protein': ZERO,
        'fat': ZERO,
        'saturated_fat': ZERO,
        'carbohydrates': ZERO,
        'sugar': ZERO,
        'fiber': ZERO,
        'salt': ZERO,
        'weight_grams': ZERO,
    }
    ingredient_details = []
    nutriscore_values = []

    for ing in ingredients:
        nutrition = calculate_ingredient_nutrition(ing)

        for key in totals:
            totals[key] += nutrition[key]

        # Collect nutriscore for weighted average
        try:
            grade = ing.product.nutriments.nutriscore_grade
            if grade and grade.lower() in NUTRISCORE_MAP:
                nutriscore_values.append(
                    (NUTRISCORE_MAP[grade.lower()], nutrition['calories'])
                )
        except Exception:
            pass

        ingredient_details.append({
            'ingredient_id': ing.id,
            'product_id': ing.product_id,
            'product_name': ing.product.name,
            'amount': ing.amount,
            'unit': ing.unit.abbreviation if ing.unit else 'g',
            **nutrition,
        })

    # Round totals
    for key in totals:
        totals[key] = _round2(totals[key])

    # Per serving
    per_serving = {
        key: _round2(val / servings) for key, val in totals.items()
    }

    # Health score calculation
    score = _calculate_health_score(totals, nutriscore_values, servings)
    grade = _score_to_grade(score)

    return {
        'total': totals,
        'per_serving': per_serving,
        'servings': int(servings),
        'ingredients': ingredient_details,
        'health_score': score,
        'health_grade': grade,
    }


def _calculate_health_score(totals, nutriscore_values, servings):
    """
    Calculate a health score from 0 to 100.

    Components (each 0-20 points, total max 100):

    1. Protein ratio (20 pts)
       How much of total calories come from protein.
       Ideal: >=25% -> 20pts, 0% -> 0pts

    2. Fiber content (20 pts)
       Grams of fiber per serving.
       Ideal: >=8g/serving -> 20pts

    3. Sugar penalty (20 pts)
       Percentage of carbs that are sugar.
       Ideal: <=10% -> 20pts, >=80% -> 0pts

    4. Saturated fat penalty (20 pts)
       Percentage of fat that is saturated.
       Ideal: <=20% -> 20pts, >=80% -> 0pts

    5. Nutriscore average (20 pts)
       Weighted average of ingredient nutriscores (by calorie contribution).
       A=20, B=16, C=12, D=8, E=4. No data -> 10pts (neutral).
    """
    cal = float(totals['calories']) or 1.0
    protein = float(totals['protein'])
    fat = float(totals['fat']) or 1.0
    sat_fat = float(totals['saturated_fat'])
    carbs = float(totals['carbohydrates']) or 1.0
    sugar = float(totals['sugar'])
    fiber = float(totals['fiber'])
    servings_f = float(servings) or 1.0

    # 1. Protein ratio (protein kcal / total kcal)
    protein_cal_ratio = (protein * 4) / cal
    protein_score = min(protein_cal_ratio / 0.25, 1.0) * 20

    # 2. Fiber per serving
    fiber_per_serving = fiber / servings_f
    fiber_score = min(fiber_per_serving / 8.0, 1.0) * 20

    # 3. Sugar to carbs ratio (lower is better)
    sugar_ratio = sugar / carbs
    sugar_score = max(1.0 - (sugar_ratio - 0.10) / 0.70, 0.0) * 20
    sugar_score = min(sugar_score, 20.0)

    # 4. Saturated fat ratio (lower is better)
    sat_ratio = sat_fat / fat
    sat_score = max(1.0 - (sat_ratio - 0.20) / 0.60, 0.0) * 20
    sat_score = min(sat_score, 20.0)

    # 5. Nutriscore weighted average
    if nutriscore_values:
        total_weight = sum(float(w) for _, w in nutriscore_values) or 1.0
        weighted = sum(s * float(w) for s, w in nutriscore_values) / total_weight
        nutri_score = (weighted / 5.0) * 20
    else:
        nutri_score = 10.0  # neutral

    total = protein_score + fiber_score + sugar_score + sat_score + nutri_score
    return round(max(0, min(100, total)))


def _score_to_grade(score):
    """Convert numeric score to letter grade."""
    if score >= 80:
        return 'A'
    if score >= 60:
        return 'B'
    if score >= 40:
        return 'C'
    if score >= 20:
        return 'D'
    return 'E'


def update_recipe_cached_totals(recipe):
    """Recalculate and save cached total_* fields on the Recipe model."""
    ingredients = recipe.ingredients.select_related('product__nutriments', 'unit').all()

    totals = {'calories': ZERO, 'protein': ZERO, 'carbs': ZERO, 'fat': ZERO}

    for ing in ingredients:
        nutrition = calculate_ingredient_nutrition(ing)
        totals['calories'] += nutrition['calories']
        totals['protein'] += nutrition['protein']
        totals['carbs'] += nutrition['carbohydrates']
        totals['fat'] += nutrition['fat']

    recipe.total_calories = _round2(totals['calories'])
    recipe.total_protein = _round2(totals['protein'])
    recipe.total_carbs = _round2(totals['carbs'])
    recipe.total_fat = _round2(totals['fat'])
    recipe.save(update_fields=['total_calories', 'total_protein', 'total_carbs', 'total_fat'])
