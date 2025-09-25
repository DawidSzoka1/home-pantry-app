package org.dawid.backend.recpie.repository;

import org.dawid.backend.recpie.entity.Ingredient;
import org.springframework.data.repository.CrudRepository;

public interface IngredientRepository extends CrudRepository<Ingredient, Long> {
}
