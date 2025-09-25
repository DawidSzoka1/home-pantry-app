package org.dawid.backend.recpie.repository;

import org.dawid.backend.recpie.entity.Recipe;
import org.springframework.data.repository.CrudRepository;

public interface RecipeRepository extends CrudRepository<Recipe, Long> {
}
