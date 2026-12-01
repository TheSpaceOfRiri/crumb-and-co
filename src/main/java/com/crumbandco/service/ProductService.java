package com.crumbandco.service;

import com.crumbandco.dto.ProductResponse;
import com.crumbandco.model.ProductCategory;
import com.crumbandco.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Returns products for the menu. An unknown category returns an empty
     * list so the frontend can show its empty state.
     */
    public List<ProductResponse> getProducts(String category, boolean featuredOnly) {
        if (featuredOnly) {
            return productRepository.findByFeaturedTrueOrderBySortOrderAsc()
                    .stream().map(ProductResponse::from).toList();
        }
        if (category == null || category.isBlank() || category.equalsIgnoreCase("all")) {
            return productRepository.findAllByOrderBySortOrderAsc()
                    .stream().map(ProductResponse::from).toList();
        }
        ProductCategory parsed = ProductCategory.fromString(category);
        if (parsed == null) {
            return List.of();
        }
        return productRepository.findByCategoryOrderBySortOrderAsc(parsed)
                .stream().map(ProductResponse::from).toList();
    }
}
