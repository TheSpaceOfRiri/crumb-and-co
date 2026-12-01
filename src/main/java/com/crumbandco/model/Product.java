package com.crumbandco.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProductCategory category;

    @Column(nullable = false, length = 300)
    private String description;

    /** Price in whole Bangladeshi taka (BDT). */
    @Column(nullable = false)
    private int priceTaka;

    @Column(nullable = false, length = 200)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Availability availability;

    @Column(nullable = false)
    private boolean featured;

    @Column(nullable = false)
    private int sortOrder;

    protected Product() {
        // Required by JPA.
    }

    public Product(String name, ProductCategory category, String description, int priceTaka,
                   String imageUrl, Availability availability, boolean featured, int sortOrder) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.priceTaka = priceTaka;
        this.imageUrl = imageUrl;
        this.availability = availability;
        this.featured = featured;
        this.sortOrder = sortOrder;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public int getPriceTaka() {
        return priceTaka;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Availability getAvailability() {
        return availability;
    }

    public boolean isFeatured() {
        return featured;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
