package org.dawid.backend.recpie.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.dawid.backend.products.entity.Product;

import java.util.Set;

@Entity
@Data
@Table(name ="Ingredient")
public class Ingredient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "ingredient")
    private Set<RecipeIngredient> recipeIngredients;

    @Column(name = "amount")
    private Long amount;

    @Column(name = "unit_of_measure")
    private String unitOfMeasure;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
}
