package org.dawid.backend.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.dawid.backend.products.entity.Product;

import java.util.Date;
import java.util.List;

@Entity
@Data
@Table(name = "InventroyItem")
public class InventoryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product products;

    @Column(name = "quantity")
    private Long quantity;

    @Column(name = "unit")
    private String unit;

    @Column(name = "expiration_date")
    private Date expirationDate;

    @Column(name = "added_date")
    private Date addedDate;

    @ManyToOne
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory inventory;

}
