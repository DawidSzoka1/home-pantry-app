package org.dawid.backend.products.entity;


import jakarta.persistence.*;
import lombok.Data;
import org.dawid.backend.inventory.entity.InventoryItem;

import java.util.Date;
import java.util.Set;


@Entity
@Data
@Table(name = "Product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name="name")
    private String name;

    @Column(name="brand")
    private String brand;

    @Column(name="country")
    private String country;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    @Column(name = "quantity")
    private float quantity;

    @Column(name = "unit_of_measure")
    private String unitOfMeasure;

    @Column(name = "barcode")
    private String barcode;

    @Column(name = "usage_count")
    private int usageCount;

    @Column(name = "is_favorite")
    private boolean isFavorite;

    @Column(name = "is_disliked")
    private boolean isDisliked;

    @Column(name = "preference_score")
    private int preferenceScore;

    @Column(name = "calories")
    private Double calories;

    @Column(name = "carbohydrates")
    private Double carbohydrates;

    @Column(name = "protein")
    private Double protein;

    @Column(name = "sugar")
    private Double sugar;

    @Column(name = "fat")
    private Double fat;

    @Column(name = "saturatedFat")
    private Double saturatedFat;

    @Column(name = "fiber")
    private Double fiber;

    @Column(name = "salt")
    private Double salt;

    @Column(name = "cholesterol")
    private Double cholesterol;

    @Column(name = "servingSize")
    private String servingSize;

    @OneToMany(mappedBy = "product")
    private Set<InventoryItem> inventoryItems;
}
