package org.dawid.backend.recpie.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.checkerframework.checker.units.qual.C;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Entity
@Data
@Table(name = "Recipe")
public class Recipe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "recipe")
    private Set<RecipeIngredient> recipeIngredients;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "prep_time_minutes")
    private int prepTimeMinutes;

    @Column(name = "usage")
    private int usage;

    @Column(name = "last_usage")
    private Date lastUsage;

    @Column(name = "is_favorite")
    private Boolean isFavorite;
}
