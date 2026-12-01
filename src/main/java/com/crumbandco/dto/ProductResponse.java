package com.crumbandco.dto;

import com.crumbandco.model.Product;

public record ProductResponse(
        Long id,
        String name,
        String category,
        String categoryLabel,
        String description,
        int priceTaka,
        String imageUrl,
        String availability,
        String availabilityLabel,
        boolean featured
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory().name(),
                product.getCategory().getDisplayName(),
                product.getDescription(),
                product.getPriceTaka(),
                product.getImageUrl(),
                product.getAvailability().name(),
                product.getAvailability().getDisplayName(),
                product.isFeatured()
        );
    }
}
