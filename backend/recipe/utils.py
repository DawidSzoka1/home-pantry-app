from recipe.models import Recipe


# TODO
def recommend(user):
    return Recipe.objects.all()[:5]


# TODO
def similar_to(user, recipe):
    return Recipe.objects.all()[:5]
